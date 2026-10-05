package com.qilabs.cardashforge.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.viewmodel.HomeViewModel

@Composable
fun ObdTripScreen(onBack: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val trip by viewModel.tripState.collectAsStateWithLifecycle()
    val obd by viewModel.obdState.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        CarGradientBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GlassSurface(alpha = 0.8f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(72.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text("OBD2 & Trip Dashboard", style = MaterialTheme.typography.titleLarge)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (obd.connected) Icons.Rounded.Speed else Icons.Rounded.BluetoothDisabled,
                            contentDescription = null,
                            tint = if (obd.connected) Color(0xFF4ADE80) else Color(0xFFFF6B6B),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (obd.connected) "Connected" else "Disconnected",
                            color = if (obd.connected) Color(0xFF4ADE80) else Color(0xFFFF6B6B)
                        )
                    }
                }
            }

            if (!obd.connected) {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    alpha = 0.85f,
                    glowColor = Color(0x33FF6B6B)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.BluetoothDisabled,
                            contentDescription = null,
                            tint = Color(0xFFFF8888),
                            modifier = Modifier.size(40.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "OBD2 Adapter Not Found",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFCCCC)
                            )
                            Text(
                                "Pair an ELM327 Bluetooth adapter and ensure Bluetooth is enabled.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFBBAABB)
                            )
                        }
                    }
                }
            }

            if (obd.engineOverheat || obd.fuelLow) {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    alpha = 0.9f,
                    glowColor = Color(0x55FF4444)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF6666),
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            if (obd.engineOverheat) {
                                Text(
                                    "ENGINE OVERHEATING — ${obd.coolantTempC}°C",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFFFF8888)
                                )
                            }
                            if (obd.fuelLow) {
                                Text(
                                    "FUEL LOW — ${obd.fuelLevelPercent}%",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFFFFAA55)
                                )
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(
                    label = "Speed",
                    value = "${obd.speedKph ?: trip.gpsSpeedKph} km/h",
                    icon = Icons.Rounded.Speed,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "RPM",
                    value = "${obd.rpm ?: "--"}",
                    icon = Icons.Rounded.Speed,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(
                    label = "Coolant",
                    value = "${obd.coolantTempC ?: "--"} °C",
                    icon = Icons.Rounded.Thermostat,
                    alertColor = if (obd.engineOverheat) Color(0xFFFF6666) else null,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Fuel",
                    value = "${obd.fuelLevelPercent ?: "--"} %",
                    icon = Icons.Rounded.LocalGasStation,
                    alertColor = if (obd.fuelLow) Color(0xFFFFAA55) else null,
                    modifier = Modifier.weight(1f)
                )
            }
            GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.8f) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Trip Session", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        androidx.compose.material3.Button(
                            onClick = { viewModel.startNewTrip() },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0x444DA3FF))
                        ) {
                            Text("Reset Trip")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Distance: %.1f km".format(trip.distanceKm), color = Color(0xFFD7E9FF))
                        Text("Avg Speed: ${trip.averageSpeedKph} km/h", color = Color(0xFFD7E9FF))
                        Text("GPS Speed: ${trip.gpsSpeedKph} km/h", color = Color(0xFF9DEBFF))
                    }
                }
            }

            // Diagnostic Trouble Codes (DTC) Scanner Panel
            GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.8f) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("DTC Check Engine Diagnostics", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            androidx.compose.material3.Button(
                                onClick = { viewModel.readDtcCodes() },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0x444DA3FF))
                            ) {
                                Text("Scan Codes")
                            }
                            androidx.compose.material3.Button(
                                onClick = { viewModel.clearDtcCodes() },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0x44EF4444))
                            ) {
                                Text("Clear MIL")
                            }
                        }
                    }

                    if (obd.dtcCodes.isEmpty()) {
                        Text("No active Check Engine DTC codes detected.", color = Color(0xFF4ADE80), style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            obd.dtcCodes.forEach { dtc ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = dtc.code,
                                        color = Color(0xFFFF6B6B),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                    Text(dtc.description, color = Color(0xFFD7E9FF), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier,
    alertColor: Color? = null
) {
    GlassSurface(
        modifier = modifier,
        alpha = 0.8f,
        glowColor = alertColor?.copy(alpha = 0.5f) ?: Color(0x334DA3FF)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                tint = alertColor ?: Color(0xFF9DEBFF)
            )
            Column {
                Text(label, style = MaterialTheme.typography.bodyMedium)
                Text(
                    value,
                    style = MaterialTheme.typography.titleLarge,
                    color = alertColor ?: Color.Unspecified
                )
            }
        }
    }
}
