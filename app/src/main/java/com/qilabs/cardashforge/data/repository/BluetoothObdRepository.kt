package com.qilabs.cardashforge.data.repository

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import com.github.eltonvs.obd.command.engine.RPMCommand
import com.github.eltonvs.obd.command.engine.SpeedCommand
import com.github.eltonvs.obd.command.temperature.EngineCoolantTemperatureCommand
import com.github.eltonvs.obd.command.fuel.FuelLevelCommand
import com.github.eltonvs.obd.connection.ObdDeviceConnection
import com.qilabs.cardashforge.domain.model.ObdSnapshot
import com.qilabs.cardashforge.domain.repository.ObdRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BluetoothObdRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : ObdRepository {

    private val state = MutableStateFlow(
        ObdSnapshot(
            speedKph = null,
            rpm = null,
            coolantTempC = null,
            fuelLevelPercent = null,
            connected = false
        )
    )

    private var bluetoothSocket: BluetoothSocket? = null
    private var obdDeviceConnection: ObdDeviceConnection? = null
    private var pollingJob: Job? = null

    override fun observeObd(): Flow<ObdSnapshot> = state.asStateFlow()

    @SuppressLint("MissingPermission")
    override suspend fun connect() {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter

        if (adapter == null || !adapter.isEnabled) {
            state.value = state.value.copy(connected = false)
            return
        }

        // For simplicity, we'll try to connect to the first paired device that looks like an OBD device.
        // In a real app, you'd have a UI to select a device.
        val pairedDevices: Set<BluetoothDevice>? = adapter.bondedDevices
        val obdDevice: BluetoothDevice? = pairedDevices?.firstOrNull { it.name.contains("OBD", ignoreCase = true) }

        if (obdDevice == null) {
            state.value = state.value.copy(connected = false)
            return
        }

        try {
            // Standard Serial Port Profile (SPP) UUID
            val uuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
            bluetoothSocket = obdDevice.createRfcommSocketToServiceRecord(uuid)
            bluetoothSocket?.connect()

            bluetoothSocket?.let {\n                obdDeviceConnection = ObdDeviceConnection(it.inputStream, it.outputStream)
                state.value = state.value.copy(connected = true)
                startPolling()
            }
        } catch (e: IOException) {
            e.printStackTrace()
            disconnect()
        }
    }

    override suspend fun disconnect() {
        pollingJob?.cancel()
        try {
            bluetoothSocket?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            bluetoothSocket = null
            obdDeviceConnection = null
            state.value = ObdSnapshot(
                speedKph = null,
                rpm = null,
                coolantTempC = null,
                fuelLevelPercent = null,
                connected = false
            )
        }
    }

    private fun startPolling() {
        pollingJob = CoroutineScope(Dispatchers.IO).launch {
            while (pollingJob?.isActive == true) {
                try {
                    val speed = obdDeviceConnection?.run(SpeedCommand())?.valueToDouble()
                    val rpm = obdDeviceConnection?.run(RPMCommand())?.valueToDouble()
                    val coolantTemp = obdDeviceConnection?.run(EngineCoolantTemperatureCommand())?.valueToDouble()
                    val fuelLevel = obdDeviceConnection?.run(FuelLevelCommand())?.valueToDouble()

                    state.value = state.value.copy(
                        speedKph = speed?.toInt(),
                        rpm = rpm?.toInt(),
                        coolantTempC = coolantTemp?.toInt(),
                        fuelLevelPercent = fuelLevel?.toInt()
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                    disconnect()
                }
                delay(1000L) // Poll every 1 second
            }
        }
    }
}
