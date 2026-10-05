package com.qilabs.cardashforge.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qilabs.cardashforge.domain.model.MediaSnapshot
import com.qilabs.cardashforge.domain.model.ObdSnapshot
import com.qilabs.cardashforge.domain.model.TripSnapshot
import com.qilabs.cardashforge.domain.model.WeatherSnapshot
import com.qilabs.cardashforge.domain.model.VehicleSnapshot
import com.qilabs.cardashforge.domain.repository.CanBusRepository
import com.qilabs.cardashforge.domain.repository.MediaRepository
import com.qilabs.cardashforge.domain.repository.ObdRepository
import com.qilabs.cardashforge.domain.repository.TripRepository
import com.qilabs.cardashforge.domain.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val obdRepository: ObdRepository,
    private val mediaRepository: MediaRepository,
    private val weatherRepository: WeatherRepository,
    private val canBusRepository: CanBusRepository
) : ViewModel() {

    val tripState: StateFlow<TripSnapshot> = tripRepository.observeTrip()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TripSnapshot(0, 0f, 0)
        )

    val obdState: StateFlow<ObdSnapshot> = obdRepository.observeObd()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ObdSnapshot(null, null, null, null, connected = false)
        )

    val mediaState: StateFlow<MediaSnapshot> = mediaRepository.observeMedia()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MediaSnapshot()
        )

    val weatherState: StateFlow<WeatherSnapshot?> = weatherRepository.observeWeather()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val vehicleState: StateFlow<VehicleSnapshot> = canBusRepository.observeVehicle()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VehicleSnapshot()
        )

    val tripHistory: StateFlow<List<TripSnapshot>> = tripRepository.observeTripHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch { obdRepository.connect() }
        viewModelScope.launch { weatherRepository.refresh() }
        viewModelScope.launch { tripRepository.startNewTrip() }
    }

    fun startNewTrip() = viewModelScope.launch { tripRepository.startNewTrip() }

    fun endCurrentTrip() = viewModelScope.launch { tripRepository.endCurrentTrip() }

    fun playPause() {
        viewModelScope.launch {
            if (mediaState.value.isPlaying) mediaRepository.pause() else mediaRepository.play()
        }
    }

    fun reconnectObd() = viewModelScope.launch { obdRepository.connect() }

    fun readDtcCodes() = viewModelScope.launch { obdRepository.readDtcCodes() }

    fun clearDtcCodes() = viewModelScope.launch { obdRepository.clearDtcCodes() }

    fun skipToNext() = viewModelScope.launch { mediaRepository.skipToNext() }
    fun skipToPrevious() = viewModelScope.launch { mediaRepository.skipToPrevious() }
}
