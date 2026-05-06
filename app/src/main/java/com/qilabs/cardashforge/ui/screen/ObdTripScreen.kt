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
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
                    Text(if (obd.connected) "Connected" else "Disconnected", color = Color(0xFF9DEBFF))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Speed", "${obd.speedKph ?: trip.gpsSpeedKph} km/h", Icons.Rounded.Speed, Modifier.weight(1f))
                MetricCard("RPM", "${obd.rpm ?: "--"}", Icons.Rounded.Speed, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Coolant", "${obd.coolantTempC ?: "--"} C", Icons.Rounded.Thermostat, Modifier.weight(1f))
                MetricCard("Fuel", "${obd.fuelLevelPercent ?: "--"} %", Icons.Rounded.LocalGasStation, Modifier.weight(1f))
            }
            GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.8f) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Trip Session", style = MaterialTheme.typography.titleMedium)
                    Text("Distance: %.1f km".format(trip.distanceKm))
                    Text("Average Speed: ${trip.averageSpeedKph} km/h")
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    GlassSurface(modifier = modifier, alpha = 0.8f) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF9DEBFF))
            Column {
                Text(label, style = MaterialTheme.typography.bodyMedium)
                Text(value, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
