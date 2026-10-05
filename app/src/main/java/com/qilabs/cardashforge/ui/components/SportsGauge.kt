package com.qilabs.cardashforge.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SportsRpmGauge(
    rpm: Int?,
    speedKph: Int,
    coolantTempC: Int?,
    modifier: Modifier = Modifier
) {
    val currentRpm = (rpm ?: 0).coerceIn(0, 8000)
    val animatedRpm by animateFloatAsState(
        targetValue = currentRpm.toFloat(),
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "rpmGauge"
    )

    val isRedline = currentRpm > 6000
    val activeGlowColor = if (isRedline) Color(0xFFEF4444) else Color(0xFF38BDF8)

    GlassSurface(
        modifier = modifier,
        alpha = 0.85f,
        glowColor = activeGlowColor.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color(0xFF38BDF8))
                    Text(
                        text = "SPORTS TACHOMETER",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF9DEBFF),
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isRedline) {
                    Text(
                        text = "REDLINE",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val strokeWidth = 22f
                    val arcSize = Size(w - strokeWidth, h - strokeWidth)
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                    // Track Arc (135° to 405° = 270° total sweep)
                    val startAngle = 135f
                    val sweepAngle = 270f

                    // Background Track
                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // RPM Progress Arc
                    val rpmRatio = (animatedRpm / 8000f).coerceIn(0f, 1f)
                    val currentSweep = sweepAngle * rpmRatio

                    val arcBrush = Brush.sweepGradient(
                        listOf(
                            Color(0xFF38BDF8),
                            Color(0xFF818CF8),
                            Color(0xFFF59E0B),
                            Color(0xFFEF4444)
                        )
                    )

                    drawArc(
                        brush = arcBrush,
                        startAngle = startAngle,
                        sweepAngle = currentSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Needle Position Calculation
                    val needleAngleRad = Math.toRadians((startAngle + currentSweep).toDouble())
                    val radius = (w - strokeWidth) / 2
                    val center = Offset(w / 2, h / 2)
                    val needleEnd = Offset(
                        x = (center.x + (radius - 28) * cos(needleAngleRad)).toFloat(),
                        y = (center.y + (radius - 28) * sin(needleAngleRad)).toFloat()
                    )

                    drawLine(
                        color = if (isRedline) Color(0xFFEF4444) else Color.White,
                        start = center,
                        end = needleEnd,
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 12f,
                        center = center
                    )
                }

                // Center Digital Readout
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$speedKph",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 38.sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "KM/H",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF9DEBFF)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${rpm ?: 0} RPM",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isRedline) Color(0xFFEF4444) else Color(0xFFCBD5E1),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Bottom Coolant Temp Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "COOLANT TEMP",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF64748B)
                )
                Text(
                    text = "${coolantTempC ?: "--"} °C",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (coolantTempC != null && coolantTempC > 105) Color(0xFFEF4444) else Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
