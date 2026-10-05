package com.qilabs.cardashforge.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "car_dash_prefs")

@Singleton
class AppPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val darkTheme: Flow<Boolean> = context.dataStore.data.map { it[Keys.DarkTheme] ?: true }
    val clockScreensaver: Flow<Boolean> = context.dataStore.data.map { it[Keys.ClockScreensaver] ?: true }
    val splitRatio: Flow<Float> = context.dataStore.data.map { it[Keys.SplitRatio] ?: 0.5f }
    val homePage: Flow<Int> = context.dataStore.data.map { it[Keys.HomePage] ?: 0 }
    val useImperialUnits: Flow<Boolean> = context.dataStore.data.map { it[Keys.UseImperialUnits] ?: false }
    val speedAlertKph: Flow<Int> = context.dataStore.data.map { it[Keys.SpeedAlertKph] ?: 0 }
    val mediaApp: Flow<String> = context.dataStore.data.map { it[Keys.MediaApp] ?: "" }
    val navigationApp: Flow<String> = context.dataStore.data.map { it[Keys.NavigationApp] ?: "" }
    val phoneApp: Flow<String> = context.dataStore.data.map { it[Keys.PhoneApp] ?: "" }
    val weatherApiKey: Flow<String> = context.dataStore.data.map { it[Keys.WeatherApiKey] ?: "" }
    val accentColorHex: Flow<String> = context.dataStore.data.map { it[Keys.AccentColorHex] ?: "#4DA3FF" }

    suspend fun setDarkTheme(value: Boolean) = context.dataStore.edit { it[Keys.DarkTheme] = value }
    suspend fun setClockScreensaver(value: Boolean) =
        context.dataStore.edit { it[Keys.ClockScreensaver] = value }

    suspend fun setSplitRatio(value: Float) = context.dataStore.edit {
        it[Keys.SplitRatio] = value.coerceIn(0.4f, 0.6f)
    }

    suspend fun setHomePage(value: Int) = context.dataStore.edit {
        it[Keys.HomePage] = value.coerceIn(0, 2)
    }

    suspend fun setUseImperialUnits(value: Boolean) =
        context.dataStore.edit { it[Keys.UseImperialUnits] = value }

    suspend fun setSpeedAlertKph(value: Int) =
        context.dataStore.edit { it[Keys.SpeedAlertKph] = value.coerceIn(0, 300) }

    suspend fun setMediaApp(value: String) = context.dataStore.edit { it[Keys.MediaApp] = value }
    suspend fun setNavigationApp(value: String) = context.dataStore.edit { it[Keys.NavigationApp] = value }
    suspend fun setPhoneApp(value: String) = context.dataStore.edit { it[Keys.PhoneApp] = value }
    suspend fun setWeatherApiKey(value: String) = context.dataStore.edit { it[Keys.WeatherApiKey] = value }
    suspend fun setAccentColorHex(value: String) = context.dataStore.edit { it[Keys.AccentColorHex] = value }

    private object Keys {
        val DarkTheme: Preferences.Key<Boolean> = booleanPreferencesKey("dark_theme")
        val ClockScreensaver: Preferences.Key<Boolean> = booleanPreferencesKey("clock_screensaver")
        val SplitRatio: Preferences.Key<Float> = floatPreferencesKey("split_ratio")
        val HomePage: Preferences.Key<Int> = intPreferencesKey("home_page")
        val UseImperialUnits: Preferences.Key<Boolean> = booleanPreferencesKey("use_imperial_units")
        val SpeedAlertKph: Preferences.Key<Int> = intPreferencesKey("speed_alert_kph")
        val ObdDeviceName: Preferences.Key<String> = stringPreferencesKey("obd_device_name")
        val MediaApp: Preferences.Key<String> = stringPreferencesKey("media_app")
        val NavigationApp: Preferences.Key<String> = stringPreferencesKey("navigation_app")
        val PhoneApp: Preferences.Key<String> = stringPreferencesKey("phone_app")
        val WeatherApiKey: Preferences.Key<String> = stringPreferencesKey("weather_api_key")
        val AccentColorHex: Preferences.Key<String> = stringPreferencesKey("accent_color_hex")
    }
}
