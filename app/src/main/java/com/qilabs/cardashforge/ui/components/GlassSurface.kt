package com.qilabs.cardashforge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    alpha: Float = 0.86f,
    glowColor: Color = Color(0x334DA3FF),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderAlpha by animateFloatAsState(
        targetValue = if (alpha >= 0.8f) 0.75f else 0.55f,
        label = "glassBorderAlpha"
    )
    Box(
        modifier = modifier
            .shadow(18.dp, shape, ambientColor = glowColor, spotColor = glowColor)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFF161E31).copy(alpha = alpha),
                        Color(0xFF222D4A).copy(alpha = alpha * 0.95f),
                        Color.White.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                color = Color(0xFFBEE3FF).copy(alpha = borderAlpha),
                shape = shape
            )
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x44FFFFFF), Color.Transparent),
                        radius = 380f
                    )
                )
        )
        content()
    }
}

@Composable
fun CarGradientBackground(
    speedKph: Int = 0,
    ambientColor: Color? = null
) {
    val speedFactor = (speedKph.coerceIn(0, 180) / 180f)
    val baseAmbientAlpha = 0.35f + speedFactor * 0.55f
    val finalAmbientColor = ambientColor ?: Color(0xFF4DE0FF)
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF050B1A),
                        Color(0xFF1A1E53),
                        Color(0xFF2A1762),
                        Color(0xFF0FB7D9).copy(alpha = 0.8f)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            finalAmbientColor.copy(alpha = baseAmbientAlpha),
                            Color.Transparent
                        ),
                        radius = 1200f
                    )
                )
        )
    }
}
