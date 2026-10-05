package com.qilabs.cardashforge.data.repository

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import com.qilabs.cardashforge.domain.model.DtcCode
import com.qilabs.cardashforge.domain.model.ObdSnapshot
import com.qilabs.cardashforge.domain.repository.ObdRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BluetoothObdRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : ObdRepository {

    companion object {
        private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        private val OBD_KEYWORDS = listOf("obd", "elm", "vgate", "veepeak", "konnwei", "obdlink", "scan")
        private const val WIFI_OBD_IP = "192.168.0.10"
        private const val WIFI_OBD_PORT = 35000
        private const val OVERHEAT_C = 105
        private const val FUEL_LOW_PCT = 10
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _state = MutableStateFlow(
        ObdSnapshot(null, null, null, null, connected = false)
    )
    override fun observeObd(): Flow<ObdSnapshot> = _state.asStateFlow()

    private var connectionJob: Job? = null
    private var activeWriter: OutputStream? = null
    private var activeReader: BufferedReader? = null

    @SuppressLint("MissingPermission")
    override suspend fun connect() {
        connectionJob?.cancel()
        connectionJob = scope.launch {
            var backoffMs = 2_000L
            while (true) {
                try {
                    // First attempt Bluetooth SPP
                    val btAddress = findBluetoothDeviceAddress()
                    if (btAddress != null) {
                        runBtObdSession(btAddress)
                    } else {
                        // Fallback to Wi-Fi TCP OBD Socket (192.168.0.10:35000)
                        runWifiObdSession()
                    }
                    backoffMs = 2_000L
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    _state.value = _state.value.copy(connected = false)
                    activeWriter = null
                    activeReader = null
                    delay(backoffMs)
                    backoffMs = (backoffMs * 2).coerceAtMost(30_000L)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun findBluetoothDeviceAddress(): String? {
        val adapter = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
        if (adapter == null || !adapter.isEnabled) return null
        return adapter.bondedDevices
            ?.firstOrNull { d -> OBD_KEYWORDS.any { kw -> d.name?.lowercase()?.contains(kw) == true } }
            ?.address
    }

    @SuppressLint("MissingPermission")
    private suspend fun runBtObdSession(address: String) = withContext(Dispatchers.IO) {
        val adapter = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
            ?: throw IOException("No Bluetooth adapter")
        val socket: BluetoothSocket = adapter.getRemoteDevice(address)
            .createRfcommSocketToServiceRecord(SPP_UUID)
        try {
            adapter.cancelDiscovery()
            socket.connect()
            val reader = BufferedReader(InputStreamReader(socket.inputStream))
            val writer = socket.outputStream
            activeWriter = writer
            activeReader = reader
            initElm327(writer, reader)
            pollLoop(writer, reader)
        } finally {
            activeWriter = null
            activeReader = null
            runCatching { socket.close() }
        }
    }

    private suspend fun runWifiObdSession() = withContext(Dispatchers.IO) {
        val socket = Socket()
        try {
            socket.connect(InetSocketAddress(WIFI_OBD_IP, WIFI_OBD_PORT), 3000)
            val reader = BufferedReader(InputStreamReader(socket.inputStream))
            val writer = socket.outputStream
            activeWriter = writer
            activeReader = reader
            initElm327(writer, reader)
            pollLoop(writer, reader)
        } finally {
            activeWriter = null
            activeReader = null
            runCatching { socket.close() }
        }
    }

    private suspend fun pollLoop(writer: OutputStream, reader: BufferedReader) {
        while (true) {
            val speed = queryOneByte(writer, reader, "010D")
            val rpmPair = queryTwoBytes(writer, reader, "010C")
            val coolantRaw = queryOneByte(writer, reader, "0105")
            val fuelRaw = queryOneByte(writer, reader, "012F")

            val rpm = rpmPair?.let { (a, b) -> (a * 256 + b) / 4 }
            val coolant = coolantRaw?.let { it - 40 }
            val fuel = fuelRaw?.let { it * 100 / 255 }

            _state.value = _state.value.copy(
                speedKph = speed,
                rpm = rpm,
                coolantTempC = coolant,
                fuelLevelPercent = fuel,
                connected = true,
                engineOverheat = coolant != null && coolant > OVERHEAT_C,
                fuelLow = fuel != null && fuel < FUEL_LOW_PCT
            )
            delay(1_000L)
        }
    }

    override suspend fun readDtcCodes(): List<DtcCode> = withContext(Dispatchers.IO) {
        val writer = activeWriter
        val reader = activeReader
        if (writer == null || reader == null) return@withContext emptyList()

        writer.write("03\r".toByteArray())
        writer.flush()
        val response = readUntilPrompt(reader, timeoutMs = 2_000L)
        val codes = DtcParser.parseResponse(response)
        _state.value = _state.value.copy(dtcCodes = codes)
        return@withContext codes
    }

    override suspend fun clearDtcCodes(): Boolean = withContext(Dispatchers.IO) {
        val writer = activeWriter
        val reader = activeReader
        if (writer == null || reader == null) return@withContext false

        writer.write("04\r".toByteArray())
        writer.flush()
        val response = readUntilPrompt(reader, timeoutMs = 2_000L)
        val success = response.uppercase().contains("44") || response.uppercase().contains("OK")
        if (success) {
            _state.value = _state.value.copy(dtcCodes = emptyList())
        }
        return@withContext success
    }

    private fun initElm327(writer: OutputStream, reader: BufferedReader) {
        val cmds = listOf("ATZ\r", "ATE0\r", "ATL0\r", "ATH0\r", "ATSP0\r")
        for ((i, cmd) in cmds.withIndex()) {
            writer.write(cmd.toByteArray())
            writer.flush()
            readUntilPrompt(reader, timeoutMs = if (i == 0) 2_000L else 600L)
        }
    }

    private fun queryOneByte(writer: OutputStream, reader: BufferedReader, pid: String): Int? {
        writer.write("$pid\r".toByteArray())
        writer.flush()
        val response = readUntilPrompt(reader)
        val pidCode = pid.substring(2, 4).uppercase()
        val marker = "41 $pidCode"
        val line = response.lines()
            .firstOrNull { it.trim().uppercase().contains(marker) } ?: return null
        return line.trim().uppercase()
            .substringAfter(marker).trim()
            .split("\\s+".toRegex())
            .firstOrNull()
            ?.toIntOrNull(16)
    }

    private fun queryTwoBytes(writer: OutputStream, reader: BufferedReader, pid: String): Pair<Int, Int>? {
        writer.write("$pid\r".toByteArray())
        writer.flush()
        val response = readUntilPrompt(reader)
        val pidCode = pid.substring(2, 4).uppercase()
        val marker = "41 $pidCode"
        val line = response.lines()
            .firstOrNull { it.trim().uppercase().contains(marker) } ?: return null
        val parts = line.trim().uppercase().substringAfter(marker).trim()
            .split("\\s+".toRegex())
        val a = parts.getOrNull(0)?.toIntOrNull(16) ?: return null
        val b = parts.getOrNull(1)?.toIntOrNull(16) ?: return null
        return Pair(a, b)
    }

    private fun readUntilPrompt(reader: BufferedReader, timeoutMs: Long = 1_000L): String {
        val sb = StringBuilder()
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (reader.ready()) {
                val c = reader.read()
                if (c == -1 || c.toChar() == '>') break
                sb.append(c.toChar())
            } else {
                Thread.sleep(10)
            }
        }
        return sb.toString()
    }

    override suspend fun disconnect() {
        connectionJob?.cancel()
        connectionJob = null
        activeWriter = null
        activeReader = null
        _state.value = _state.value.copy(connected = false)
    }
}
