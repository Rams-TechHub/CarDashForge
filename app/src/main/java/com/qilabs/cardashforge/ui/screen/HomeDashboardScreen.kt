package com.qilabs.cardashforge.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.qilabs.cardashforge.R
import com.qilabs.cardashforge.compat.HeadUnitCompat
import com.qilabs.cardashforge.domain.model.MediaSnapshot
import com.qilabs.cardashforge.domain.model.ObdSnapshot
import com.qilabs.cardashforge.domain.model.VehicleSnapshot
import com.qilabs.cardashforge.domain.model.WeatherSnapshot
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.util.toDisplaySpeed
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel
import com.qilabs.cardashforge.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenObd: () -> Unit,
    appSettingsViewModel: AppSettingsViewModel,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val trip by viewModel.tripState.collectAsStateWithLifecycle()
    val obd by viewModel.obdState.collectAsStateWithLifecycle()
    val vehicle by viewModel.vehicleState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val weather by viewModel.weatherState.collectAsStateWithLifecycle()
    val navigationApp by appSettingsViewModel.navigationApp.collectAsStateWithLifecycle()
    val clockScreensaverEnabled by appSettingsViewModel.clockScreensaver.collectAsStateWithLifecycle()
    val useImperial by appSettingsViewModel.useImperialUnits.collectAsStateWithLifecycle()

    var selectedDock by remember { mutableStateOf("Home") }
    var showScreensaver by remember { mutableStateOf(false) }
    var lastInteractionMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(clockScreensaverEnabled) {
        if (!clockScreensaverEnabled) {
            showScreensaver = false
            return@LaunchedEffect
        }
        while (true) {
            delay(5_000L)
            if (System.currentTimeMillis() - lastInteractionMs >= 60_000L) {
                showScreensaver = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CarGradientBackground(speedKph = obd.speedKph ?: trip.gpsSpeedKph)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status & Header Bar
            TopHeaderBar(
                obdConnected = obd.connected,
                canConnected = vehicle.canBusConnected,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3-Column Main Dashboard Grid (32% | 38% | 30%)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Column 1 (Left 32%): Clock/Weather Card + Media Player Card
                Column(
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ClockWeatherCard(weather = weather, modifier = Modifier.weight(0.38f))
                    MediaPlayerCard(
                        media = media,
                        onPlayPause = viewModel::playPause,
                        onSkipNext = viewModel::skipToNext,
                        onSkipPrevious = viewModel::skipToPrevious,
                        onOpenMusic = onOpenMusic,
                        modifier = Modifier.weight(0.62f)
                    )
                }

                // Column 2 (Center 38%): Map & Navigation Card
                NavigationMapCard(
                    navigationApp = navigationApp,
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                )

                // Column 3 (Right 30%): Vehicle Telemetry & Diagnostics Card
                TelemetryCard(
                    speedKph = obd.speedKph ?: trip.gpsSpeedKph,
                    rpm = obd.rpm ?: 0,
                    coolantTempC = obd.coolantTempC ?: 88,
                    fuelLevel = obd.fuelLevelPercent ?: 75,
                    gear = vehicle.gear,
                    useImperial = useImperial,
                    onOpenObd = onOpenObd,
                    modifier = Modifier
                        .weight(0.30f)
                        .fillMaxHeight()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Dock Bar
            BottomDockBar(
                selectedDock = selectedDock,
                obdConnected = obd.connected,
                onSelect = { selectedDock = it },
                onOpenDrawer = onOpenDrawer,
                onOpenStore = onOpenStore,
                onOpenMusic = onOpenMusic,
                onOpenSettings = onOpenSettings,
                onOpenObd = onOpenObd
            )
        }

        // Screensaver Overlay
        if (showScreensaver) {
            ClockScreensaverScreen(
                speedKph = obd.speedKph ?: trip.gpsSpeedKph,
                distanceKm = trip.distanceKm,
                onDismiss = {
                    showScreensaver = false
                    lastInteractionMs = System.currentTimeMillis()
                }
            )
        }
    }
}

@Composable
private fun TopHeaderBar(
    obdConnected: Boolean,
    canConnected: Boolean,
    onOpenSettings: () -> Unit
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)

    GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.88f) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.car_dash_forge_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = "CarDashForge",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "• Driver Profile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF38BDF8)
                )
            }

            // Status Badges (Companion, CAN, OBD, GPS, Time)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatusBadge(label = "CAN", active = canConnected)
                StatusBadge(label = "OBD", active = obdConnected)
                StatusBadge(label = "GPS", active = true)
                Text(
                    text = time,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(label: String, active: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Color(0x2210B981) else Color(0x22EF4444))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFF10B981) else Color(0xFFEF4444))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color(0xFF10B981) else Color(0xFFEF4444),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ClockWeatherCard(weather: WeatherSnapshot?, modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    val date = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(now)

    GlassSurface(modifier = modifier.fillMaxWidth(), alpha = 0.85f) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(time, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp), fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(date, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                        Text("${weather?.tempC ?: 22}°C", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(weather?.cityName ?: "Location", style = MaterialTheme.typography.bodySmall, color = Color(0xFF38BDF8))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sunrise 06:46", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                Text("Sunset 18:33", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            }
        }
    }
}

@Composable
private fun MediaPlayerCard(
    media: MediaSnapshot,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onOpenMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(modifier = modifier.fillMaxWidth(), alpha = 0.85f) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                    Text("MEDIA PLAYER", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                }
                Text("HD AUDIO", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(Color(0x3338BDF8), Color(0x22818CF8)))),
                    contentAlignment = Alignment.Center
                ) {
                    if (!media.albumArtUri.isNullOrBlank()) {
                        AsyncImage(model = media.albumArtUri, contentDescription = null, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(32.dp))
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = media.title ?: "No Playing Media",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = media.artist ?: "Select music app",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Progress Bar
            val progress = if (media.durationMs > 0) media.positionMs.toFloat() / media.durationMs else 0.35f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = Color(0xFF38BDF8),
                trackColor = Color(0xFF1E293B)
            )

            // Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onSkipPrevious, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = Color.White)
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF38BDF8))
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = onSkipNext, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                }
                IconButton(onClick = onOpenMusic, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Favorite, contentDescription = "Fav", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun NavigationMapCard(navigationApp: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    GlassSurface(modifier = modifier.fillMaxWidth(), alpha = 0.85f) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Search Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                Text("Where to go? Search, favorites, recent...", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
            }

            // Map Simulation Canvas / OpenStreetMap Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0284C7).copy(alpha = 0.2f))
                        )
                    )
                    .clickable {
                        if (navigationApp.isNotEmpty()) {
                            HeadUnitCompat.launchApp(context, navigationApp)
                        } else {
                            HeadUnitCompat.launchApp(context, "com.google.android.apps.maps")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(42.dp))
                    Text("GPS NAVIGATION", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Posizione GPS: 40.46180, 17.26603", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                    Text("Tap to launch map app", style = MaterialTheme.typography.labelSmall, color = Color(0xFF38BDF8))
                }
            }

            // Quick App Launch Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NavQuickButton("Google Maps", "com.google.android.apps.maps")
                NavQuickButton("Waze", "com.waze")
                NavQuickButton("OsmAnd", "net.osmand")
            }
        }
    }
}

@Composable
private fun NavQuickButton(name: String, packageName: String) {
    val context = LocalContext.current
    val installed = remember(packageName) { context.packageManager.getLaunchIntentForPackage(packageName) != null }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (installed) Color(0x3338BDF8) else Color(0x11FFFFFF))
            .clickable {
                if (installed) HeadUnitCompat.launchApp(context, packageName)
                else HeadUnitCompat.openPlayStore(context, packageName)
            }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(Icons.Rounded.Map, contentDescription = null, tint = if (installed) Color(0xFF38BDF8) else Color(0xFF64748B), modifier = Modifier.size(14.dp))
        Text(name, style = MaterialTheme.typography.labelSmall, color = if (installed) Color.White else Color(0xFF64748B))
    }
}

@Composable
private fun TelemetryCard(
    speedKph: Int,
    rpm: Int,
    coolantTempC: Int,
    fuelLevel: Int,
    gear: String,
    useImperial: Boolean,
    onOpenObd: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(modifier = modifier.fillMaxWidth(), alpha = 0.85f) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("VEHICLE TELEMETRY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF38BDF8))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(gear, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                }
            }

            // Speed Bar
            TelemetryBarRow("Speed", speedKph.toDisplaySpeed(useImperial), (speedKph / 200f).coerceIn(0f, 1f), Color(0xFF38BDF8))

            // RPM Bar
            TelemetryBarRow("Engine RPM", "$rpm rpm", (rpm / 6000f).coerceIn(0f, 1f), Color(0xFF818CF8))

            // Water Temp Bar
            TelemetryBarRow("Water Temp", "$coolantTempC °C", (coolantTempC / 120f).coerceIn(0f, 1f), if (coolantTempC > 100) Color(0xFFEF4444) else Color(0xFF10B981))

            // Fuel Level Bar
            TelemetryBarRow("Fuel Level", "$fuelLevel %", (fuelLevel / 100f).coerceIn(0f, 1f), Color(0xFFF59E0B))

            // Range Estimate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Range Estimate", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                Text("372 km", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x3338BDF8))
                    .clickable(onClick = onOpenObd)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Full OBD Diagnostics →", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
            }
        }
    }
}

@Composable
private fun TelemetryBarRow(label: String, value: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
            Text(value, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = color,
            trackColor = Color(0xFF1E293B)
        )
    }
}

@Composable
private fun BottomDockBar(
    selectedDock: String,
    obdConnected: Boolean,
    onSelect: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenObd: () -> Unit
) {
    GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.88f) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (obdConnected) "● OBD Connected" else "○ OBD Searching",
                style = MaterialTheme.typography.labelSmall,
                color = if (obdConnected) Color(0xFF10B981) else Color(0xFF64748B)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                DockIconButton(Icons.Rounded.Home, "Home", selectedDock == "Home") { onSelect("Home") }
                DockIconButton(Icons.Rounded.Phone, "Phone", selectedDock == "Phone") { onSelect("Phone") }
                DockIconButton(Icons.Rounded.Speed, "Telemetry", selectedDock == "Telemetry") {
                    onSelect("Telemetry")
                    onOpenObd()
                }
                DockIconButton(Icons.Rounded.Directions, "Music", selectedDock == "Music") {
                    onSelect("Music")
                    onOpenMusic()
                }
                DockIconButton(Icons.Rounded.Apps, "Apps", selectedDock == "Apps") {
                    onSelect("Apps")
                    onOpenDrawer()
                }
                DockIconButton(Icons.Rounded.Storefront, "Store", selectedDock == "Store") {
                    onSelect("Store")
                    onOpenStore()
                }
            }

            IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color(0xFF94A3B8))
            }
        }
    }
}

@Composable
private fun DockIconButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val contentColor by animateColorAsState(
        if (selected || isFocused) Color(0xFF38BDF8) else Color(0xFF64748B),
        label = "dockColor"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(24.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = contentColor, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
