package com.qilabs.cardashforge.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qilabs.cardashforge.compat.HeadUnitCompat
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel

private data class AppStoreEntry(
    val title: String,
    val category: String,
    val description: String,
    val packageName: String
)

private data class ThemePreset(
    val name: String,
    val tag: String,
    val accentHex: String,
    val previewColor: Color,
    val description: String
)

@Composable
fun ForgeStoreScreen(
    onBack: () -> Unit,
    appSettingsViewModel: AppSettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val currentAccentHex by appSettingsViewModel.accentColorHex.collectAsStateWithLifecycle()

    val carApps = listOf(
        AppStoreEntry("Google Maps", "Navigation", "Real-time traffic and GPS navigation", "com.google.android.apps.maps"),
        AppStoreEntry("Waze Navigation", "Navigation", "Community alerts, speed traps & hazard warnings", "com.waze"),
        AppStoreEntry("Spotify Music", "Audio", "Stream millions of songs and podcasts", "com.spotify.music"),
        AppStoreEntry("Poweramp Music Player", "Audio", "Powerful offline hi-res audio player for Android", "com.maxmpz.audioplayer"),
        AppStoreEntry("Torque Pro OBD2", "Telemetry", "Engine diagnostics & real-time gauge dashboard", "org.prowl.torque"),
        AppStoreEntry("ABRP (A Better Routeplanner)", "EV Navigation", "Plan EV roadtrips with charger stop predictions", "com.iternio.abrp")
    )

    val themes = listOf(
        ThemePreset("Electric Cyan", "Default", "#4DA3FF", Color(0xFF4DA3FF), "Modern glassmorphism with cyan electric glow"),
        ThemePreset("Neon Purple", "Popular", "#A855F7", Color(0xFFA855F7), "Vibrant night drive aesthetic with purple ambient gradient"),
        ThemePreset("Amber Racing", "Sport", "#FF9900", Color(0xFFFF9900), "High-contrast telemetry orange inspired by motorsport dashboards"),
        ThemePreset("Emerald Green", "Minimal", "#10B981", Color(0xFF10B981), "Clean driving ergonomics with calm green highlights"),
        ThemePreset("Crimson Red", "Performance", "#EF4444", Color(0xFFEF4444), "Bold aggressive performance styling")
    )

    Box(modifier = Modifier.fillMaxSize()) {
        CarGradientBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Bar
            GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.85f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(52.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = Color(0xFF9DEBFF))
                        Column {
                            Text("Forge Store", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Themes, Car Apps & Dashboard Presets", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBBD3F5))
                        }
                    }

                    // Store Tabs
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StoreTabButton("Car Apps", Icons.Rounded.PhoneAndroid, selectedTab == 0) { selectedTab = 0 }
                        StoreTabButton("Themes", Icons.Rounded.Palette, selectedTab == 1) { selectedTab = 1 }
                        StoreTabButton("Widgets", Icons.Rounded.Widgets, selectedTab == 2) { selectedTab = 2 }
                    }
                }
            }

            // Tab Content Body
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                alpha = 0.82f
            ) {
                when (selectedTab) {
                    0 -> AppsTabContent(carApps) { pkg ->
                        val opened = HeadUnitCompat.openPlayStore(context, pkg)
                        if (!opened) {
                            Toast.makeText(context, "Play Store unavailable on this head unit", Toast.LENGTH_SHORT).show()
                        }
                    }
                    1 -> ThemesTabContent(themes, currentAccentHex) { hex ->
                        appSettingsViewModel.setAccentColorHex(hex)
                        Toast.makeText(context, "Theme accent updated!", Toast.LENGTH_SHORT).show()
                    }
                    2 -> WidgetsTabContent()
                }
            }
        }
    }
}

@Composable
private fun StoreTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Brush.linearGradient(listOf(Color(0x664DA3FF), Color(0x3336D6C4)))
             else Brush.linearGradient(listOf(Color(0x11FFFFFF), Color(0x08FFFFFF)))
    val contentColor = if (selected) Color(0xFF9DEBFF) else Color(0xFF88AABB)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = contentColor, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun AppsTabContent(
    apps: List<AppStoreEntry>,
    onGetApp: (String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(apps) { app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF))))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(app.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            app.category.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF9DEBFF)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(app.description, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCCDDF5))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = { onGetApp(app.packageName) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x444DA3FF))
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Get")
                }
            }
        }
    }
}

@Composable
private fun ThemesTabContent(
    themes: List<ThemePreset>,
    currentHex: String,
    onSelectTheme: (String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(themes) { theme ->
            val isApplied = currentHex.equals(theme.accentHex, ignoreCase = true)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isApplied) Brush.linearGradient(listOf(Color(0x444DA3FF), Color(0x2236D6C4)))
                        else Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
                    )
                    .border(
                        width = if (isApplied) 2.dp else 0.dp,
                        color = if (isApplied) Color(0xFF9DEBFF) else Color.Transparent,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(theme.previewColor)
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(theme.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                theme.tag.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF9DEBFF)
                            )
                        }
                        Text(theme.description, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCCDDF5))
                    }
                }
                Button(
                    onClick = { onSelectTheme(theme.accentHex) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isApplied) Color(0xFF4ADE80) else Color(0x444DA3FF)
                    )
                ) {
                    if (isApplied) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Applied")
                    } else {
                        Text("Apply")
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetsTabContent() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Widget & Dashboard Presets", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Text(
            "Custom widgets (Performance Gauges, G-Force Meter, Music Visualizers) are structured for Phase 3 modular expansion.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCCDDF5)
        )
    }
}
