package com.qilabs.cardashforge.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Slider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel
import com.qilabs.cardashforge.ui.viewmodel.AppDrawerViewModel
import com.qilabs.cardashforge.domain.model.LauncherApp
import com.qilabs.cardashforge.domain.model.AppCategory

@Composable
fun SettingsScreen(onBack: () -> Unit, appSettingsViewModel: AppSettingsViewModel) {
    val clockScreensaver by appSettingsViewModel.clockScreensaver.collectAsStateWithLifecycle()
    val darkTheme by appSettingsViewModel.darkTheme.collectAsStateWithLifecycle()
    val splitRatio by appSettingsViewModel.splitRatio.collectAsStateWithLifecycle()
    val mediaApp by appSettingsViewModel.mediaApp.collectAsStateWithLifecycle()
    val navigationApp by appSettingsViewModel.navigationApp.collectAsStateWithLifecycle()
    val phoneApp by appSettingsViewModel.phoneApp.collectAsStateWithLifecycle()
    
    val appDrawerViewModel: AppDrawerViewModel = hiltViewModel()
    val apps by appDrawerViewModel.apps.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        CarGradientBackground()
        GlassSurface(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            alpha = 0.8f
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Settings", style = MaterialTheme.typography.titleLarge)
                Icon(Icons.Rounded.Tune, contentDescription = null)
            }
            SettingRow("Enable dark theme", darkTheme, appSettingsViewModel::setDarkTheme)
            SettingRow(
                "Clock screensaver on idle",
                clockScreensaver,
                appSettingsViewModel::setClockScreensaver
            )
            Text(
                text = "Split Screen Ratio",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Slider(
                value = splitRatio,
                onValueChange = appSettingsViewModel::setSplitRatio,
                valueRange = 0.4f..0.6f,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
            )
            Text(
                text = "Theme presets, icon packs, and layout grids are ready for next premium iteration.",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Current Ratio: ${"%.2f".format(splitRatio)}",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Widget App Assignments", style = MaterialTheme.typography.titleMedium)
            
            AppPickerRow("Media Widget", mediaApp, apps.filter { it.category == AppCategory.Media || it.category == AppCategory.Other }) {
                appSettingsViewModel.setMediaApp(it)
            }
            AppPickerRow("Navigation Widget", navigationApp, apps.filter { it.category == AppCategory.Navigation || it.category == AppCategory.Other }) {
                appSettingsViewModel.setNavigationApp(it)
            }
            AppPickerRow("Phone Widget", phoneApp, apps.filter { it.category == AppCategory.Other }) {
                appSettingsViewModel.setPhoneApp(it)
            }
        }
    }
}

@Composable
fun AppPickerRow(label: String, selectedPackage: String, apps: List<LauncherApp>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedApp = apps.find { it.packageName == selectedPackage }
    
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Box {
            Button(onClick = { expanded = true }) {
                Text(selectedApp?.label ?: "Select App")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                apps.forEach { app ->
                    DropdownMenuItem(
                        text = { Text(app.label) },
                        onClick = {
                            onSelect(app.packageName)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
