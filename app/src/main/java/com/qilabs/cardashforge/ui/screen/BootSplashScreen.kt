package com.qilabs.cardashforge.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qilabs.cardashforge.R
import kotlinx.coroutines.delay

@Composable
fun BootSplashScreen(
    onBootComplete: () -> Unit
) {
    val logoScale = remember { Animatable(0.3f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    var bootProgress by remember { mutableFloatStateOf(0f) }
    var statusText by remember { mutableStateOf("Initializing CAN Bus...") }

    // Pulsing Ambient Background Glow
    val infiniteTransition = rememberInfiniteTransition(label = "glowPulse")
    val ambientGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientAlpha"
    )

    val gaugeRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gaugeRot"
    )

    LaunchedEffect(Unit) {
        // Step 1: Animate Logo Scale and Fade In
        logoAlpha.animateTo(1f, animationSpec = tween(600))
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f)
        )
        titleAlpha.animateTo(1f, animationSpec = tween(500))

        // Step 2: Simulated Fast Boot Diagnostics Sequence
        delay(200L)
        bootProgress = 0.25f
        statusText = "Initializing CAN Bus & MCU Protocol..."

        delay(350L)
        bootProgress = 0.55f
        statusText = "Establishing ELM327 Telemetry Link..."

        delay(400L)
        bootProgress = 0.85f
        statusText = "Loading Cockpit Glass Engine..."

        delay(350L)
        bootProgress = 1.0f
        statusText = "Engine Systems Ready"

        delay(300L)
        onBootComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF030712)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Outer Ambient Radial Glow Ring
        Box(
            modifier = Modifier
                .size(320.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF38BDF8).copy(alpha = ambientGlowAlpha * 0.45f),
                            Color(0xFF818CF8).copy(alpha = ambientGlowAlpha * 0.20f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                // High-Tech Canvas Tachometer Arc Gauge Ring
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = gaugeRotation }
                ) {
                    val w = size.width
                    val stroke = 6f
                    val arcSize = Size(w - stroke, w - stroke)
                    val topLeft = Offset(stroke / 2, stroke / 2)

                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color(0xFF38BDF8),
                                Color(0xFF818CF8),
                                Color.Transparent,
                                Color(0xFF38BDF8)
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }

                // Logo
                Image(
                    painter = painterResource(id = R.drawable.car_dash_forge_logo),
                    contentDescription = "CarDashForge Logo",
                    modifier = Modifier
                        .size(130.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Title Reveal
            Text(
                text = "CarDashForge",
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
            )

            Text(
                text = "FORGE YOUR COCKPIT",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF38BDF8),
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Animated Boot Progress Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.42f)
                    .graphicsLayer { alpha = titleAlpha.value },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { bootProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF38BDF8),
                    trackColor = Color(0xFF1E293B)
                )

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}
