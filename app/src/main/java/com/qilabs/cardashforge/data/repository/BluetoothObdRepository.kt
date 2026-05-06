package com.qilabs.cardashforge.data.repository

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import com.qilabs.cardashforge.domain.model.ObdSnapshot
import com.qilabs.cardashforge.domain.repository.ObdRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    override fun observeObd(): Flow<ObdSnapshot> = state.asStateFlow()

    @SuppressLint("MissingPermission")
    override suspend fun connect() {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter
        if (adapter == null || !adapter.isEnabled) {
            state.value = state.value.copy(connected = false)
            return
        }
        // TODO: Add true ELM327 SPP connection + PID polling loop.
        state.value = ObdSnapshot(
            speedKph = 42,
            rpm = 1800,
            coolantTempC = 84,
            fuelLevelPercent = 65,
            connected = true
        )
    }

    override suspend fun disconnect() {
        state.value = state.value.copy(connected = false)
    }
}
