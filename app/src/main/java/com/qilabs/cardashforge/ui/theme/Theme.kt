package com.qilabs.cardashforge.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val CarDashDarkScheme = darkColorScheme(
    primary = Color(0xFF4DA3FF),
    secondary = Color(0xFF89C2FF),
    tertiary = Color(0xFF36D6C4),
    background = Color(0xFF0A0F1B),
    surface = Color(0xCC1A2233),
    onBackground = Color(0xFFEAF2FF),
    onSurface = Color(0xFFF4F8FF)
)

@Composable
fun CarDashForgeTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme || isSystemInDarkTheme()) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        else -> CarDashDarkScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CarTypography,
        shapes = CarShapes,
        content = content
    )
}
