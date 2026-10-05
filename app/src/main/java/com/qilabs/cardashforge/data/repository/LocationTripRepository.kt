package com.qilabs.cardashforge.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.qilabs.cardashforge.data.trip.TripDao
import com.qilabs.cardashforge.data.trip.TripEntity
import com.qilabs.cardashforge.domain.model.TripSnapshot
import com.qilabs.cardashforge.domain.repository.TripRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import kotlin.math.max

class LocationTripRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tripDao: TripDao
) : TripRepository {

    private val _currentTripSnapshot = MutableStateFlow(TripSnapshot(gpsSpeedKph = 0, distanceKm = 0f, averageSpeedKph = 0))
    private var currentTripStartTime: Long = 0L
    private var currentTripDistanceMeters = 0f
    private var currentTripSpeedSum = 0f
    private var currentTripSamples = 0
    private var previousLocation: Location? = null

    override fun observeTrip(): Flow<TripSnapshot> = callbackFlow {
        val hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasLocationPermission) {
            trySend(TripSnapshot(gpsSpeedKph = 0, distanceKm = 0f, averageSpeedKph = 0))
            close()
            return@callbackFlow
        }

        val client = LocationServices.getFusedLocationProviderClient(context)

        fun emitSnapshot(location: Location) {
            val speedKph = max(0, (location.speed * 3.6f).toInt())
            previousLocation?.let { currentTripDistanceMeters += it.distanceTo(location) }
            previousLocation = location
            currentTripSamples++
            currentTripSpeedSum += speedKph
            _currentTripSnapshot.value = TripSnapshot(
                gpsSpeedKph = speedKph,
                distanceKm = currentTripDistanceMeters / 1000f,
                averageSpeedKph = if (currentTripSamples > 0) (currentTripSpeedSum / currentTripSamples).toInt() else 0
            )
            trySend(_currentTripSnapshot.value)
        }

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(::emitSnapshot)
            }
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .build()

        try {
            client.lastLocation.addOnSuccessListener { location ->
                if (location != null) emitSnapshot(location)
            }
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
        } catch (_: Exception) {}

        awaitClose {
            runCatching { client.removeLocationUpdates(callback) }
        }
    }

    override suspend fun startNewTrip() {
        withContext(Dispatchers.IO) {
            currentTripStartTime = System.currentTimeMillis()
            currentTripDistanceMeters = 0f
            currentTripSpeedSum = 0f
            currentTripSamples = 0
            previousLocation = null
            _currentTripSnapshot.value = TripSnapshot(gpsSpeedKph = 0, distanceKm = 0f, averageSpeedKph = 0)
        }
    }

    override suspend fun endCurrentTrip() {
        withContext(Dispatchers.IO) {
            if (currentTripStartTime > 0) {
                val endTime = System.currentTimeMillis()
                val trip = TripEntity(
                    startTime = currentTripStartTime,
                    endTime = endTime,
                    distanceKm = _currentTripSnapshot.value.distanceKm.toDouble(),
                    averageSpeedKph = _currentTripSnapshot.value.averageSpeedKph.toDouble()
                )
                tripDao.insertTrip(trip)
                currentTripStartTime = 0L // Reset for next trip
            }
        }
    }

    override fun observeTripHistory(): Flow<List<TripSnapshot>> {
        return tripDao.getAllTrips().map { tripEntities ->
            tripEntities.map { entity ->
                TripSnapshot(
                    gpsSpeedKph = 0, // Not stored in history
                    distanceKm = entity.distanceKm.toFloat(),
                    averageSpeedKph = entity.averageSpeedKph.toInt(),
                    startTime = entity.startTime,
                    endTime = entity.endTime
                )
            }
        }
    }
}
