package com.qilabs.cardashforge.ui.screen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockScreensaverScreen(
    speedKph: Int = 0,
    distanceKm: Float = 0f,
    onDismiss: () -> Unit
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1_000L)
        }
    }

    val drift = rememberInfiniteTransition(label = "screensaverDrift")
    val driftX by drift.animateFloat(
        initialValue = -24f, targetValue = 24f,
        animationSpec = infiniteRepeatable(tween(47_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "driftX"
    )
    val driftY by drift.animateFloat(
        initialValue = -12f, targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(31_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "driftY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF010408))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.offset(driftX.dp, driftY.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 96.sp),
                color = Color.White.copy(alpha = 0.92f),
                fontWeight = FontWeight.Thin
            )
            Text(
                text = SimpleDateFormat("EEE, dd MMMM", Locale.getDefault()).format(now),
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFBBD3F5)
            )
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(
                color = Color(0x33FFFFFF),
                modifier = Modifier
                    .fillMaxWidth(0.28f)
                    .padding(vertical = 4.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(48.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$speedKph",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF9BEBFF),
                        fontWeight = FontWeight.Light
                    )
                    Text(
                        text = "km/h",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0x88AACCEE)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%.1f".format(distanceKm),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF9BEBFF),
                        fontWeight = FontWeight.Light
                    )
                    Text(
                        text = "km trip",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0x88AACCEE)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "tap to dismiss",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0x44FFFFFF)
            )
        }
    }
}
