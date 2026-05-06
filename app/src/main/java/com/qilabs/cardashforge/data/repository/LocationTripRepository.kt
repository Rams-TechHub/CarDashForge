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
import com.qilabs.cardashforge.domain.model.TripSnapshot
import com.qilabs.cardashforge.domain.repository.TripRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import kotlin.math.max

class LocationTripRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : TripRepository {

    @SuppressLint("MissingPermission")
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
        var previousLocation: Location? = null
        var distanceMeters = 0f
        var samples = 0
        var speedSum = 0f

        fun emitSnapshot(location: Location) {
            val speedKph = max(0, (location.speed * 3.6f).toInt())
            previousLocation?.let { distanceMeters += it.distanceTo(location) }
            previousLocation = location
            samples++
            speedSum += speedKph
            trySend(
                TripSnapshot(
                    gpsSpeedKph = speedKph,
                    distanceKm = distanceMeters / 1000f,
                    averageSpeedKph = if (samples > 0) (speedSum / samples).toInt() else 0
                )
            )
        }

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(::emitSnapshot)
            }
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .build()

        client.lastLocation.addOnSuccessListener { location ->
            if (location != null) emitSnapshot(location)
        }
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())

        awaitClose {
            client.removeLocationUpdates(callback)
        }
    }
}
