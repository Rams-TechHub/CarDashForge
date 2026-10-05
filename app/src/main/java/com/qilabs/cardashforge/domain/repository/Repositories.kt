package com.qilabs.cardashforge.domain.repository

import com.qilabs.cardashforge.domain.model.LauncherApp
import com.qilabs.cardashforge.domain.model.MediaSnapshot
import com.qilabs.cardashforge.domain.model.ObdSnapshot
import com.qilabs.cardashforge.domain.model.TripSnapshot
import com.qilabs.cardashforge.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow

interface AppsRepository {
    suspend fun loadApps(): List<LauncherApp>
}

interface TripRepository {
    fun observeTrip(): Flow<TripSnapshot>
    suspend fun startNewTrip()
    suspend fun endCurrentTrip()
    fun observeTripHistory(): Flow<List<TripSnapshot>>
}

interface ObdRepository {
    fun observeObd(): Flow<ObdSnapshot>
    suspend fun connect()
    suspend fun disconnect()
    suspend fun readDtcCodes(): List<com.qilabs.cardashforge.domain.model.DtcCode>
    suspend fun clearDtcCodes(): Boolean
}

interface MediaRepository {
    fun observeMedia(): Flow<MediaSnapshot>
    suspend fun play()
    suspend fun pause()
    suspend fun skipToNext()
    suspend fun skipToPrevious()
    suspend fun seekTo(positionMs: Long)
}

interface WeatherRepository {
    fun observeWeather(): Flow<WeatherSnapshot?>
    suspend fun refresh()
}

interface CanBusRepository {
    fun observeVehicle(): Flow<com.qilabs.cardashforge.domain.model.VehicleSnapshot>
    suspend fun updateVehicleState(updater: (com.qilabs.cardashforge.domain.model.VehicleSnapshot) -> com.qilabs.cardashforge.domain.model.VehicleSnapshot)
}
