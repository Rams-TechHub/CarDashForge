package com.qilabs.cardashforge.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AppShortcut
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val useImperial by appSettingsViewModel.useImperialUnits.collectAsStateWithLifecycle()
    val speedAlert by appSettingsViewModel.speedAlertKph.collectAsStateWithLifecycle()
    val mediaApp by appSettingsViewModel.mediaApp.collectAsStateWithLifecycle()
    val navigationApp by appSettingsViewModel.navigationApp.collectAsStateWithLifecycle()
    val phoneApp by appSettingsViewModel.phoneApp.collectAsStateWithLifecycle()
    val weatherApiKey by appSettingsViewModel.weatherApiKey.collectAsStateWithLifecycle()

    val appDrawerViewModel: AppDrawerViewModel = hiltViewModel()
    val apps by appDrawerViewModel.apps.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        CarGradientBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Bar
            GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.88f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color(0xFF38BDF8))
                        Text("SYSTEM SETTINGS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Dual-Pane Body
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Navigation Category Tab List
                GlassSurface(
                    modifier = Modifier
                        .weight(0.30f)
                        .fillMaxHeight(),
                    alpha = 0.85f
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        CategoryTabButton("Display & Themes", Icons.Rounded.Palette, selectedTab == 0) { selectedTab = 0 }
                        CategoryTabButton("Units & Alerts", Icons.Rounded.Speed, selectedTab == 1) { selectedTab = 1 }
                        CategoryTabButton("Widget Shortcuts", Icons.Rounded.AppShortcut, selectedTab == 2) { selectedTab = 2 }
                        CategoryTabButton("OBD2 & Telemetry", Icons.Rounded.Bluetooth, selectedTab == 3) { selectedTab = 3 }
                        CategoryTabButton("Weather API Key", Icons.Rounded.Cloud, selectedTab == 4) { selectedTab = 4 }
                        CategoryTabButton("System Info", Icons.Rounded.Info, selectedTab == 5) { selectedTab = 5 }
                    }
                }

                // Right Settings Controls Panel
                GlassSurface(
                    modifier = Modifier
                        .weight(0.70f)
                        .fillMaxHeight(),
                    alpha = 0.85f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (selectedTab) {
                            0 -> {
                                SectionTitle("Display & Appearance")
                                SettingToggleCard(
                                    title = "Dark Cockpit Theme",
                                    subtitle = "OLED contrast mode with dark glass surfaces",
                                    checked = darkTheme,
                                    onCheckedChange = appSettingsViewModel::setDarkTheme
                                )
                                SettingToggleCard(
                                    title = "Clock Screensaver on Idle",
                                    subtitle = "Subtle anti-burn-in clock animation after 1 min idle",
                                    checked = clockScreensaver,
                                    onCheckedChange = appSettingsViewModel::setClockScreensaver
                                )
                            }
                            1 -> {
                                SectionTitle("Units & Driving Alerts")
                                SettingToggleCard(
                                    title = "Use Imperial Units (MPH, °F)",
                                    subtitle = "Switch speed and distance from KM/H to MPH",
                                    checked = useImperial,
                                    onCheckedChange = appSettingsViewModel::setUseImperialUnits
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF0F172A))
                                        .padding(16.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("SPEED LIMIT WARNING", style = MaterialTheme.typography.labelLarge, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (speedAlert == 0) "Alert: Disabled" else "Warning Threshold: $speedAlert km/h",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Slider(
                                            value = speedAlert.toFloat(),
                                            onValueChange = { appSettingsViewModel.setSpeedAlertKph(it.roundToInt()) },
                                            valueRange = 0f..200f,
                                            steps = 19,
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color(0xFF38BDF8),
                                                activeTrackColor = Color(0xFF38BDF8),
                                                inactiveTrackColor = Color(0xFF334155)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                            2 -> {
                                SectionTitle("Widget Quick-App Assignments")
                                AppPickerCard(
                                    label = "Media Widget Preferred App",
                                    selectedPackage = mediaApp,
                                    apps = apps.filter { it.category == AppCategory.Media || it.category == AppCategory.Other },
                                    onSelect = appSettingsViewModel::setMediaApp
                                )
                                AppPickerCard(
                                    label = "Navigation Preferred App",
                                    selectedPackage = navigationApp,
                                    apps = apps.filter { it.category == AppCategory.Navigation || it.category == AppCategory.Other },
                                    onSelect = appSettingsViewModel::setNavigationApp
                                )
                                AppPickerCard(
                                    label = "Phone Preferred App",
                                    selectedPackage = phoneApp,
                                    apps = apps.filter { it.category == AppCategory.Other },
                                    onSelect = appSettingsViewModel::setPhoneApp
                                )
                            }
                            3 -> {
                                SectionTitle("OBD2 & CAN Bus Configuration")
                                InfoCard("Connection Mode", "Auto-detect ELM327 Bluetooth / Wi-Fi TCP (192.168.0.10:35000)")
                                InfoCard("Supported Adapters", "ELM327 v1.5 / v2.1 Bluetooth & Wi-Fi OBD dongles")
                                InfoCard("CAN Bus Driver", "FYT / Microntek / Topway MCU Intent Receiver Active")
                            }
                            4 -> {
                                SectionTitle("Weather API Key")
                                var apiKeyInput by remember(weatherApiKey) { mutableStateOf(weatherApiKey) }
                                OutlinedTextField(
                                    value = apiKeyInput,
                                    onValueChange = {
                                        apiKeyInput = it
                                        appSettingsViewModel.setWeatherApiKey(it)
                                    },
                                    label = { Text("OpenWeatherMap API Key") },
                                    placeholder = { Text("Paste your API key here") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF38BDF8),
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedLabelColor = Color(0xFF38BDF8)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Text(
                                    text = if (weatherApiKey.isBlank()) "No key entered — using fallback location weather"
                                           else "API key configured for live weather polling",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (weatherApiKey.isBlank()) Color(0xFFF59E0B) else Color(0xFF10B981)
                                )
                            }
                            5 -> {
                                SectionTitle("System Information")
                                InfoCard("App Name", "CarDashForge Pro")
                                InfoCard("Version", "1.0.0 (Release Candidate)")
                                InfoCard("Architecture", "Kotlin 100% + Jetpack Compose + MVVM + Hilt")
                                InfoCard("Platform", "Android Automotive / Custom Head Units")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Brush.linearGradient(listOf(Color(0x5538BDF8), Color(0x220284C7)))
             else Brush.linearGradient(listOf(Color(0x11FFFFFF), Color(0x08FFFFFF)))
    val textColor = if (selected) Color.White else Color(0xFF94A3B8)
    val iconColor = if (selected) Color(0xFF38BDF8) else Color(0xFF64748B)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = textColor, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = Color(0xFF38BDF8),
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF38BDF8),
                    uncheckedThumbColor = Color(0xFF64748B),
                    uncheckedTrackColor = Color(0xFF1E293B)
                )
            )
        }
    }
}

@Composable
private fun AppPickerCard(
    label: String,
    selectedPackage: String,
    apps: List<LauncherApp>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedApp = apps.find { it.packageName == selectedPackage }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Box {
                Button(
                    onClick = { expanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x4438BDF8))
                ) {
                    Text(selectedApp?.label ?: "Select App", color = Color(0xFF38BDF8))
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF1E293B))
                ) {
                    apps.forEach { app ->
                        DropdownMenuItem(
                            text = { Text(app.label, color = Color.White) },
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
}

@Composable
private fun InfoCard(title: String, detail: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color(0xFF94A3B8))
            Text(detail, style = MaterialTheme.typography.titleMedium, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
        }
    }
}
