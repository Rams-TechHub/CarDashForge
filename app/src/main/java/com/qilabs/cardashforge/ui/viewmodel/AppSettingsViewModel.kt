package com.qilabs.cardashforge.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qilabs.cardashforge.data.preferences.AppPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val preferencesRepository: AppPreferencesRepository
) : ViewModel() {
    val darkTheme: StateFlow<Boolean> = preferencesRepository.darkTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val clockScreensaver: StateFlow<Boolean> = preferencesRepository.clockScreensaver.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val splitRatio: StateFlow<Float> = preferencesRepository.splitRatio.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.5f
    )

    val homePage: StateFlow<Int> = preferencesRepository.homePage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val useImperialUnits: StateFlow<Boolean> = preferencesRepository.useImperialUnits.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val speedAlertKph: StateFlow<Int> = preferencesRepository.speedAlertKph.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val mediaApp: StateFlow<String> = preferencesRepository.mediaApp.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val navigationApp: StateFlow<String> = preferencesRepository.navigationApp.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val phoneApp: StateFlow<String> = preferencesRepository.phoneApp.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val weatherApiKey: StateFlow<String> = preferencesRepository.weatherApiKey.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val accentColorHex: StateFlow<String> = preferencesRepository.accentColorHex.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "#4DA3FF"
    )

    fun setDarkTheme(value: Boolean) = viewModelScope.launch { preferencesRepository.setDarkTheme(value) }
    fun setClockScreensaver(value: Boolean) = viewModelScope.launch {
        preferencesRepository.setClockScreensaver(value)
    }

    fun setSplitRatio(value: Float) = viewModelScope.launch { preferencesRepository.setSplitRatio(value) }
    fun setHomePage(value: Int) = viewModelScope.launch { preferencesRepository.setHomePage(value) }
    fun setUseImperialUnits(value: Boolean) = viewModelScope.launch { preferencesRepository.setUseImperialUnits(value) }
    fun setSpeedAlertKph(value: Int) = viewModelScope.launch { preferencesRepository.setSpeedAlertKph(value) }
    fun setMediaApp(value: String) = viewModelScope.launch { preferencesRepository.setMediaApp(value) }
    fun setNavigationApp(value: String) = viewModelScope.launch { preferencesRepository.setNavigationApp(value) }
    fun setPhoneApp(value: String) = viewModelScope.launch { preferencesRepository.setPhoneApp(value) }
    fun setWeatherApiKey(value: String) = viewModelScope.launch { preferencesRepository.setWeatherApiKey(value) }
    fun setAccentColorHex(value: String) = viewModelScope.launch { preferencesRepository.setAccentColorHex(value) }
}
