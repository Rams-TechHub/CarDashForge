package com.qilabs.cardashforge.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qilabs.cardashforge.domain.model.VehicleSnapshot

@Composable
fun ClimateBar(
    vehicle: VehicleSnapshot,
    onTempChange: (Float) -> Unit,
    onAcToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTemp = vehicle.targetTempC ?: 22.0f
    val acColor by animateColorAsState(
        if (vehicle.acOn) Color(0xFF38BDF8) else Color(0xFF64748B),
        label = "acColor"
    )

    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        alpha = 0.88f,
        glowColor = if (vehicle.acOn) Color(0x3338BDF8) else Color(0x22000000)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Temperature Control Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Thermostat,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "CLIMATE",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF9DEBFF),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Decrement Temp
                CircleTempButton(icon = Icons.Rounded.Remove) {
                    onTempChange((currentTemp - 0.5f).coerceAtLeast(16f))
                }

                Text(
                    text = "%.1f°C".format(currentTemp),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Increment Temp
                CircleTempButton(icon = Icons.Rounded.Add) {
                    onTempChange((currentTemp + 0.5f).coerceAtMost(32f))
                }
            }

            // Fan Speed Gauge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = null,
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "FAN ${vehicle.fanSpeed}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFCBD5E1),
                    fontWeight = FontWeight.SemiBold
                )
            }

            // A/C Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (vehicle.acOn) Brush.linearGradient(listOf(Color(0x5538BDF8), Color(0x220284C7)))
                        else Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
                    )
                    .clickable(onClick = onAcToggle)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AcUnit,
                    contentDescription = null,
                    tint = acColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (vehicle.acOn) "A/C ON" else "A/C OFF",
                    style = MaterialTheme.typography.labelLarge,
                    color = acColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CircleTempButton(
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0x33FFFFFF), Color(0x11FFFFFF))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}
