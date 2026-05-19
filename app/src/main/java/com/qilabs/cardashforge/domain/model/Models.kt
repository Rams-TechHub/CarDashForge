package com.qilabs.cardashforge.domain.model

import androidx.compose.ui.graphics.Color

data class LauncherApp(
    val label: String,
    val packageName: String,
    val category: AppCategory
)

enum class AppCategory {
    Navigation,
    Media,
    Tools,
    Other
}

data class ObdSnapshot(
    val speedKph: Int?,
    val rpm: Int?,
    val coolantTempC: Int?,
    val fuelLevelPercent: Int?,
    val connected: Boolean,
    val engineOverheat: Boolean = false,
    val fuelLow: Boolean = false
)

data class WeatherSnapshot(
    val tempC: Int,
    val conditionText: String,
    val iconUrl: String,
    val cityName: String
)

data class TripSnapshot(
    val gpsSpeedKph: Int,
    val distanceKm: Float,
    val averageSpeedKph: Int,
    val startTime: Long = 0L,
    val endTime: Long = 0L
)

data class ThemeConfig(
    val darkTheme: Boolean = true,
    val accentColor: Color = Color(0xFF4DA3FF)
)

data class MediaSnapshot(
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val albumArtUri: String? = null,
    val durationMs: Long = 0,
    val positionMs: Long = 0,
    val isPlaying: Boolean = false,
    val packageName: String? = null
)
