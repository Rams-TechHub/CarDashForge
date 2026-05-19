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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.qilabs.cardashforge.domain.model.AppCategory
import com.qilabs.cardashforge.domain.model.LauncherApp
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.viewmodel.AppDrawerViewModel
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(onBack: () -> Unit, appSettingsViewModel: AppSettingsViewModel) {
    val clockScreensaver by appSettingsViewModel.clockScreensaver.collectAsStateWithLifecycle()
    val darkTheme by appSettingsViewModel.darkTheme.collectAsStateWithLifecycle()
    val splitRatio by appSettingsViewModel.splitRatio.collectAsStateWithLifecycle()
    val useImperial by appSettingsViewModel.useImperialUnits.collectAsStateWithLifecycle()
    val speedAlert by appSettingsViewModel.speedAlertKph.collectAsStateWithLifecycle()
    val mediaApp by appSettingsViewModel.mediaApp.collectAsStateWithLifecycle()
    val navigationApp by appSettingsViewModel.navigationApp.collectAsStateWithLifecycle()
    val phoneApp by appSettingsViewModel.phoneApp.collectAsStateWithLifecycle()

    val appDrawerViewModel: AppDrawerViewModel = hiltViewModel()
    val apps by appDrawerViewModel.apps.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        CarGradientBackground()
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left panel — Display & Interface
            GlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                alpha = 0.8f
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Text("Settings", style = MaterialTheme.typography.titleLarge)
                        Icon(Icons.Rounded.Tune, contentDescription = null)
                    }

                    SectionHeader("Display")
                    SettingRow("Dark theme", darkTheme, appSettingsViewModel::setDarkTheme)
                    SettingRow("Clock screensaver on idle", clockScreensaver, appSettingsViewModel::setClockScreensaver)

                    SectionHeader("Units")
                    SettingRow(
                        label = "Use imperial units (mph, °F)",
                        checked = useImperial,
                        onCheckedChange = appSettingsViewModel::setUseImperialUnits
                    )

                    SectionHeader("Layout")
                    Text(
                        text = "Split ratio: ${"%.0f".format(splitRatio * 100)}% / ${"%.0f".format((1f - splitRatio) * 100)}%",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Slider(
                        value = splitRatio,
                        onValueChange = appSettingsViewModel::setSplitRatio,
                        valueRange = 0.4f..0.6f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                    )
                }
            }

            // Right panel — Vehicle, Alerts & Widget Assignments
            GlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                alpha = 0.8f
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SectionHeader("Speed Alert")
                    Text(
                        text = if (speedAlert == 0) "Speed alert: disabled"
                               else "Alert at: $speedAlert km/h",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Slider(
                        value = speedAlert.toFloat(),
                        onValueChange = { appSettingsViewModel.setSpeedAlertKph(it.roundToInt()) },
                        valueRange = 0f..200f,
                        steps = 19,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                    )
                    Text(
                        text = if (speedAlert == 0) "Move slider to enable speed warning"
                               else "Warning activates above $speedAlert km/h",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFAAC4E4)
                    )

                    SectionHeader("Widget App Assignments")
                    AppPickerRow(
                        label = "Media Widget",
                        selectedPackage = mediaApp,
                        apps = apps.filter { it.category == AppCategory.Media || it.category == AppCategory.Other },
                        onSelect = appSettingsViewModel::setMediaApp
                    )
                    AppPickerRow(
                        label = "Navigation Widget",
                        selectedPackage = navigationApp,
                        apps = apps.filter { it.category == AppCategory.Navigation || it.category == AppCategory.Other },
                        onSelect = appSettingsViewModel::setNavigationApp
                    )
                    AppPickerRow(
                        label = "Phone Widget",
                        selectedPackage = phoneApp,
                        apps = apps.filter { it.category == AppCategory.Other },
                        onSelect = appSettingsViewModel::setPhoneApp
                    )

                    SectionHeader("OBD2")
                    InfoRow("Connection", "Auto-detect paired devices")
                    InfoRow("Supported", "ELM327 Bluetooth adapters")
                    InfoRow("Protocol", "ISO 15765-4 CAN (auto)")

                    SectionHeader("About")
                    InfoRow("App", "CarDashForge")
                    InfoRow("Version", "1.0")
                    InfoRow("Theme", "Theme & icon packs coming in Phase 3")
                }
            }
        }
    }
}

@Composable
private fun AppPickerRow(
    label: String,
    selectedPackage: String,
    apps: List<LauncherApp>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedApp = apps.find { it.packageName == selectedPackage }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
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
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = Color(0xFF7AAACF),
        modifier = Modifier.padding(top = 16.dp, bottom = 2.dp)
    )
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD7E9FF))
        Text(value, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF9DEBFF))
    }
}
