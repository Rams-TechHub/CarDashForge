package com.qilabs.cardashforge.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qilabs.cardashforge.domain.model.VehicleSnapshot

@Composable
fun VehicleStatusGraphic(
    vehicle: VehicleSnapshot,
    modifier: Modifier = Modifier
) {
    val driverDoorAlpha by animateFloatAsState(if (vehicle.driverDoorOpen) 1f else 0.2f, label = "dDoor")
    val passDoorAlpha by animateFloatAsState(if (vehicle.passengerDoorOpen) 1f else 0.2f, label = "pDoor")
    val rearLeftDoorAlpha by animateFloatAsState(if (vehicle.rearLeftDoorOpen) 1f else 0.2f, label = "rlDoor")
    val rearRightDoorAlpha by animateFloatAsState(if (vehicle.rearRightDoorOpen) 1f else 0.2f, label = "rrDoor")

    GlassSurface(
        modifier = modifier,
        alpha = 0.85f,
        glowColor = if (vehicle.anyDoorOpen) Color(0x55FF9900) else Color(0x334DA3FF)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header with Gear Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "VEHICLE STATUS",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF9DEBFF),
                    fontWeight = FontWeight.Bold
                )
                GearBadge(gear = vehicle.gear)
            }

            // Top-down Vehicle Outline Canvas
            Box(
                modifier = Modifier
                    .size(width = 160.dp, height = 220.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Main Car Body Outline
                    val carPath = Path().apply {
                        moveTo(w * 0.35f, h * 0.05f) // Hood top left
                        cubicTo(w * 0.4f, h * 0.02f, w * 0.6f, h * 0.02f, w * 0.65f, h * 0.05f) // Hood nose
                        lineTo(w * 0.82f, h * 0.25f) // Front right fender
                        lineTo(w * 0.85f, h * 0.78f) // Right side body
                        cubicTo(w * 0.80f, h * 0.95f, w * 0.20f, h * 0.95f, w * 0.15f, h * 0.78f) // Rear bumper
                        lineTo(w * 0.18f, h * 0.25f) // Left side body
                        close()
                    }

                    drawPath(
                        path = carPath,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                        )
                    )
                    drawPath(
                        path = carPath,
                        color = Color(0xFF38BDF8).copy(alpha = 0.8f),
                        style = Stroke(width = 3f)
                    )

                    // Windshield
                    val windshield = Path().apply {
                        moveTo(w * 0.28f, h * 0.28f)
                        lineTo(w * 0.72f, h * 0.28f)
                        lineTo(w * 0.68f, h * 0.42f)
                        lineTo(w * 0.32f, h * 0.42f)
                        close()
                    }
                    drawPath(
                        path = windshield,
                        color = Color(0xFF7DD3FC).copy(alpha = 0.4f)
                    )

                    // Roof
                    drawRoundRect(
                        color = Color(0xFF334155),
                        topLeft = Offset(w * 0.28f, h * 0.42f),
                        size = Size(w * 0.44f, h * 0.26f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Door Open Highlights
                    val activeDoorColor = Color(0xFFFF9900)
                    val dimDoorColor = Color(0xFF38BDF8)

                    // Front Left Door (Driver)
                    drawRoundRect(
                        color = if (vehicle.driverDoorOpen) activeDoorColor else dimDoorColor.copy(alpha = driverDoorAlpha),
                        topLeft = Offset(w * 0.08f, h * 0.32f),
                        size = Size(w * 0.10f, h * 0.22f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    // Front Right Door (Passenger)
                    drawRoundRect(
                        color = if (vehicle.passengerDoorOpen) activeDoorColor else dimDoorColor.copy(alpha = passDoorAlpha),
                        topLeft = Offset(w * 0.82f, h * 0.32f),
                        size = Size(w * 0.10f, h * 0.22f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    // Rear Left Door
                    drawRoundRect(
                        color = if (vehicle.rearLeftDoorOpen) activeDoorColor else dimDoorColor.copy(alpha = rearLeftDoorAlpha),
                        topLeft = Offset(w * 0.08f, h * 0.56f),
                        size = Size(w * 0.10f, h * 0.20f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    // Rear Right Door
                    drawRoundRect(
                        color = if (vehicle.rearRightDoorOpen) activeDoorColor else dimDoorColor.copy(alpha = rearRightDoorAlpha),
                        topLeft = Offset(w * 0.82f, h * 0.56f),
                        size = Size(w * 0.10f, h * 0.20f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    // Trunk Highlight
                    if (vehicle.trunkOpen) {
                        drawCircle(
                            color = activeDoorColor,
                            radius = 16f,
                            center = Offset(w * 0.5f, h * 0.88f)
                        )
                    }
                }
            }

            // Door Status Summary Footer
            Text(
                text = if (vehicle.anyDoorOpen) "WARNING: DOOR OPEN" else "ALL DOORS CLOSED",
                style = MaterialTheme.typography.bodyMedium,
                color = if (vehicle.anyDoorOpen) Color(0xFFFF9900) else Color(0xFF4ADE80),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun GearBadge(gear: String) {
    val bgGradient = when (gear.uppercase()) {
        "R" -> Brush.radialGradient(listOf(Color(0xFFEF4444), Color(0xFF991B1B)))
        "D" -> Brush.radialGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
        "N" -> Brush.radialGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309)))
        else -> Brush.radialGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bgGradient),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = gear.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
