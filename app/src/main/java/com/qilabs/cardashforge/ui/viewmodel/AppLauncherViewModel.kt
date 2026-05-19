package com.qilabs.cardashforge.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qilabs.cardashforge.data.repository.AppInfo
import com.qilabs.cardashforge.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppLauncherViewModel @Inject constructor(
    private val appRepository: AppRepository
) : ViewModel() {

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _apps.value = appRepository.getInstalledApps()
        }
    }

    fun launchApp(packageName: String) {
        appRepository.launchApp(packageName)
    }
}
