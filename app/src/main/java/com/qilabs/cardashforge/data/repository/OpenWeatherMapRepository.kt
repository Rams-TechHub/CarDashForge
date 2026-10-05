package com.qilabs.cardashforge.data.repository

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.qilabs.cardashforge.data.preferences.AppPreferencesRepository
import com.qilabs.cardashforge.domain.model.WeatherSnapshot
import com.qilabs.cardashforge.domain.repository.WeatherRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class OpenWeatherMapRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: AppPreferencesRepository
) : WeatherRepository {

    private var currentApiKey: String = ""

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _weather = MutableStateFlow<WeatherSnapshot?>(
        WeatherSnapshot(22, "Partly Cloudy", "", "Car Location")
    )
    override fun observeWeather(): Flow<WeatherSnapshot?> = _weather.asStateFlow()

    init {
        scope.launch {
            preferencesRepository.weatherApiKey.collectLatest { key ->
                currentApiKey = key
                fetchAndUpdate()
            }
        }
        scope.launch {
            while (true) {
                delay(15 * 60 * 1_000L)
                fetchAndUpdate()
            }
        }
    }

    override suspend fun refresh() {
        fetchAndUpdate()
    }

    private suspend fun fetchAndUpdate() {
        if (currentApiKey.isBlank()) return
        try {
            val location = getLastLocation() ?: return
            val snapshot = withContext(Dispatchers.IO) {
                val url = URL(
                    "https://api.openweathermap.org/data/2.5/weather" +
                        "?lat=${location.latitude}&lon=${location.longitude}" +
                        "&appid=$currentApiKey&units=metric"
                )
                val conn = url.openConnection() as HttpURLConnection
                try {
                    conn.connectTimeout = 10_000
                    conn.readTimeout = 10_000
                    if (conn.responseCode != 200) return@withContext null
                    val json = JSONObject(conn.inputStream.bufferedReader().readText())
                    val temp = json.getJSONObject("main").getDouble("temp").toInt()
                    val city = json.optString("name", "")
                    val weatherArr = json.optJSONArray("weather")
                    val weatherObj = weatherArr?.optJSONObject(0)
                    val description = weatherObj?.optString("description", "")
                        ?.replaceFirstChar { it.uppercase() } ?: ""
                    val icon = weatherObj?.optString("icon", "") ?: ""
                    WeatherSnapshot(
                        tempC = temp,
                        conditionText = description,
                        iconUrl = if (icon.isNotBlank()) "https://openweathermap.org/img/wn/${icon}@2x.png" else "",
                        cityName = city
                    )
                } finally {
                    conn.disconnect()
                }
            }
            if (snapshot != null) _weather.value = snapshot
        } catch (_: Exception) {}
    }

    @SuppressLint("MissingPermission")
    private suspend fun getLastLocation(): android.location.Location? =
        suspendCancellableCoroutine { cont ->
            LocationServices.getFusedLocationProviderClient(context).lastLocation
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
        }
}
