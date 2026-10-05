package com.qilabs.cardashforge.data.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.qilabs.cardashforge.domain.model.VehicleSnapshot
import com.qilabs.cardashforge.domain.repository.CanBusRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class McuCanBusRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : CanBusRepository {

    private val _vehicleState = MutableStateFlow(VehicleSnapshot())
    override fun observeVehicle(): Flow<VehicleSnapshot> = _vehicleState.asStateFlow()

    private val mcuReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            parseCanBusIntent(intent)
        }
    }

    init {
        registerMcuReceivers()
    }

    private fun registerMcuReceivers() {
        val filter = IntentFilter().apply {
            addAction("com.syu.ms.action.MCU_KEY")
            addAction("com.syu.canbus.ACTION_CANBUS_INFO")
            addAction("com.microntek.canbus")
            addAction("com.ts.can.CAN_INFO")
            addAction("android.car.intent.action.CAR_PROPERTY_CHANGE")
            addAction("com.qilabs.cardashforge.action.SIMULATE_CAN")
        }
        ContextCompat.registerReceiver(
            context,
            mcuReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    private fun parseCanBusIntent(intent: Intent) {
        val action = intent.action ?: return
        val current = _vehicleState.value

        when (action) {
            "com.syu.canbus.ACTION_CANBUS_INFO", "com.microntek.canbus" -> {
                val driverDoor = intent.getBooleanExtra("driver_door", current.driverDoorOpen)
                val passengerDoor = intent.getBooleanExtra("passenger_door", current.passengerDoorOpen)
                val rearLeftDoor = intent.getBooleanExtra("rear_left_door", current.rearLeftDoorOpen)
                val rearRightDoor = intent.getBooleanExtra("rear_right_door", current.rearRightDoorOpen)
                val trunk = intent.getBooleanExtra("trunk", current.trunkOpen)
                val gear = intent.getStringExtra("gear") ?: current.gear
                val temp = intent.getFloatExtra("target_temp", current.targetTempC ?: 22f)

                _vehicleState.value = current.copy(
                    driverDoorOpen = driverDoor,
                    passengerDoorOpen = passengerDoor,
                    rearLeftDoorOpen = rearLeftDoor,
                    rearRightDoorOpen = rearRightDoor,
                    trunkOpen = trunk,
                    gear = gear,
                    targetTempC = temp,
                    canBusConnected = true
                )
            }
            "com.qilabs.cardashforge.action.SIMULATE_CAN" -> {
                val doorToggle = intent.getBooleanExtra("toggle_door", false)
                val gear = intent.getStringExtra("gear") ?: current.gear
                val temp = intent.getFloatExtra("temp", current.targetTempC ?: 21.5f)
                _vehicleState.value = current.copy(
                    driverDoorOpen = if (doorToggle) !current.driverDoorOpen else current.driverDoorOpen,
                    gear = gear,
                    targetTempC = temp,
                    canBusConnected = true
                )
            }
        }
    }

    override suspend fun updateVehicleState(
        updater: (VehicleSnapshot) -> VehicleSnapshot
    ) {
        _vehicleState.value = updater(_vehicleState.value)
    }
}
