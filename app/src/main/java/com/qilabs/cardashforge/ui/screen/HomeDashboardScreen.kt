package com.qilabs.cardashforge.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.qilabs.cardashforge.R

import com.qilabs.cardashforge.compat.HeadUnitCompat
import com.qilabs.cardashforge.domain.model.MediaSnapshot
import com.qilabs.cardashforge.domain.model.ObdSnapshot
import com.qilabs.cardashforge.domain.model.WeatherSnapshot
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.util.toDisplaySpeed
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel
import com.qilabs.cardashforge.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil3.ImageLoader
import coil3.toBitmap
import coil3.request.allowHardware
import coil3.request.ImageRequest
import coil3.request.SuccessResult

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
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val weather by viewModel.weatherState.collectAsStateWithLifecycle()
    val navigationApp by appSettingsViewModel.navigationApp.collectAsStateWithLifecycle()
    val mediaApp by appSettingsViewModel.mediaApp.collectAsStateWithLifecycle()
    val persistedSplit by appSettingsViewModel.splitRatio.collectAsStateWithLifecycle()
    val persistedPage by appSettingsViewModel.homePage.collectAsStateWithLifecycle()
    val clockScreensaverEnabled by appSettingsViewModel.clockScreensaver.collectAsStateWithLifecycle()
    val useImperial by appSettingsViewModel.useImperialUnits.collectAsStateWithLifecycle()
    val speedAlert by appSettingsViewModel.speedAlertKph.collectAsStateWithLifecycle()

    var leftPanelWeight by remember(persistedSplit) { mutableFloatStateOf(persistedSplit) }
    val animatedWeight by animateFloatAsState(targetValue = leftPanelWeight, label = "split")
    var selectedDock by remember { mutableStateOf("Home") }
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = persistedPage, pageCount = { 3 })

    val context = LocalContext.current
    var ambientColor by remember { mutableStateOf<Color?>(null) }

    // Screensaver state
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

    LaunchedEffect(media.albumArtUri) {
        if (!media.albumArtUri.isNullOrBlank()) {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(media.albumArtUri)
                .allowHardware(false)
                .build()
            val result = loader.execute(request)
            if (result is SuccessResult) {
                val bitmap = result.image.toBitmap()
                Palette.from(bitmap).generate { palette ->
                    ambientColor = palette?.vibrantSwatch?.rgb?.let { Color(it) }
                        ?: palette?.dominantSwatch?.rgb?.let { Color(it) }
                }
            }
        } else {
            ambientColor = null
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        appSettingsViewModel.setHomePage(pagerState.currentPage)
        lastInteractionMs = System.currentTimeMillis()
        showScreensaver = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        lastInteractionMs = System.currentTimeMillis()
                        showScreensaver = false
                    }
                )
            }
    ) {
        CarGradientBackground(
            speedKph = obd.speedKph ?: trip.gpsSpeedKph,
            ambientColor = ambientColor
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            TopStatusBar(
                speedKph = obd.speedKph ?: trip.gpsSpeedKph,
                useImperial = useImperial,
                speedAlertKph = speedAlert,
                onOpenSettings = onOpenSettings
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).let {
                    kotlin.math.abs(it)
                }
                Row(modifier = Modifier.fillMaxSize()) {
                    GlassSurface(
                        modifier = Modifier
                            .weight(animatedWeight)
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = (1f - (pageOffset * 0.12f)).coerceIn(0.82f, 1f)
                                scaleX = 1f - (pageOffset * 0.04f)
                                scaleY = 1f - (pageOffset * 0.04f)
                            }
                            .then(
                                if (page == 1 && navigationApp.isNotEmpty())
                                    Modifier.clickable { HeadUnitCompat.launchApp(context, navigationApp) }
                                else if (page == 0 && mediaApp.isNotEmpty())
                                    Modifier.clickable { HeadUnitCompat.launchApp(context, mediaApp) }
                                else Modifier
                            ),
                        alpha = 0.78f,
                        glowColor = ambientColor?.copy(alpha = 0.4f) ?: Color(0x334DA3FF)
                    ) {
                        when (page) {
                            0 -> MusicWidget(
                                media = media,
                                onPlayPause = viewModel::playPause,
                                onSkipNext = viewModel::skipToNext,
                                onSkipPrevious = viewModel::skipToPrevious
                            )
                            1 -> NavigationWidget()
                            else -> AppsQuickPanel(onOpenDrawer)
                        }
                    }
                    Spacer(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .size(8.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            .pointerInput(Unit) {
                                detectDragGestures { _, dragAmount ->
                                    scope.launch {
                                        leftPanelWeight =
                                            (leftPanelWeight + (dragAmount.x / 1000f)).coerceIn(0.4f, 0.6f)
                                        appSettingsViewModel.setSplitRatio(leftPanelWeight)
                                        lastInteractionMs = System.currentTimeMillis()
                                    }
                                }
                            }
                    )
                    GlassSurface(
                        modifier = Modifier
                            .weight(1f - animatedWeight)
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = (1f - (pageOffset * 0.12f)).coerceIn(0.82f, 1f)
                                scaleX = 1f - (pageOffset * 0.04f)
                                scaleY = 1f - (pageOffset * 0.04f)
                            },
                        alpha = 0.78f
                    ) {
                        TripAndObdPanel(
                            speed = trip.gpsSpeedKph,
                            avgSpeed = trip.averageSpeedKph,
                            distance = trip.distanceKm,
                            rpm = obd.rpm,
                            coolantTemp = obd.coolantTempC,
                            obd = obd,
                            weather = weather,
                            useImperial = useImperial,
                            onOpenObd = onOpenObd
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            BottomDock(
                selectedDock = selectedDock,
                onSelect = {
                    selectedDock = it
                    lastInteractionMs = System.currentTimeMillis()
                    showScreensaver = false
                },
                onOpenDrawer = onOpenDrawer,
                onOpenStore = onOpenStore,
                onOpenMusic = onOpenMusic
            )
        }

        // Screensaver overlay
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
private fun TopStatusBar(
    speedKph: Int,
    useImperial: Boolean,
    speedAlertKph: Int,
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
    val date = SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(now)
    val pulse = rememberInfiniteTransition(label = "speedGlow")
    val glow by pulse.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1300)),
        label = "speedAlpha"
    )
    val isOverSpeed = speedAlertKph > 0 && speedKph > speedAlertKph
    val speedColor by animateColorAsState(
        targetValue = if (isOverSpeed) Color(0xFFFF6B6B).copy(alpha = glow)
                      else Color(0xFF9BEBFF).copy(alpha = glow),
        label = "speedColor"
    )
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        alpha = 0.8f,
        glowColor = if (isOverSpeed) Color(0x55FF4444) else Color(0x334DA3FF)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(
                    painter = painterResource(id = R.drawable.car_dash_forge_logo),
                    contentDescription = "CarDashForge",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(44.dp)
                )
                Column {
                    Text(time, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text(date, style = MaterialTheme.typography.bodyLarge, color = Color(0xFFD8E8FF))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = speedKph.toDisplaySpeed(useImperial),
                    style = MaterialTheme.typography.headlineLarge,
                    color = speedColor,
                    fontWeight = FontWeight.ExtraBold
                )
                if (isOverSpeed) {
                    Text(
                        text = "SPEED LIMIT",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFF8888)
                    )
                }
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(72.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings")
            }
        }
    }
}

@Composable
private fun BottomDock(
    selectedDock: String,
    onSelect: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenMusic: () -> Unit
) {
    GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.82f) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            DockIcon(Icons.Rounded.Home, "Home", selectedDock == "Home") { onSelect("Home") }
            DockIcon(Icons.Rounded.Apps, "Apps", selectedDock == "Apps") {
                onSelect("Apps")
                onOpenDrawer()
            }
            DockIcon(Icons.Rounded.LibraryMusic, "Music", selectedDock == "Music") {
                onSelect("Music")
                onOpenMusic()
            }
            DockIcon(Icons.Rounded.Directions, "Navigation", selectedDock == "Navigation") {
                onSelect("Navigation")
            }
            DockIcon(Icons.Rounded.Storefront, "Store", selectedDock == "Store") {
                onSelect("Store")
                onOpenStore()
            }
        }
    }
}

@Composable
private fun DockIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isFocused) 1.12f else 1f, label = "dockScale")
    val tint by animateColorAsState(
        targetValue = if (selected || isFocused) Color(0xFF9DEBFF) else Color(0xFFD6E7FF),
        label = "dockTint"
    )
    val cardBrush = if (selected || isFocused) {
        Brush.linearGradient(listOf(Color(0x334DA3FF), Color(0x44D6DDE8), Color(0x114DA3FF)))
    } else {
        Brush.linearGradient(listOf(Color(0x11FFFFFF), Color(0x08D6DDE8)))
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .shadow(
                    if (isFocused) 20.dp else 10.dp,
                    RoundedCornerShape(18.dp),
                    ambientColor = Color(0x334DA3FF)
                )
                .clip(RoundedCornerShape(18.dp))
                .background(cardBrush)
        ) {
            Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(32.dp), tint = tint)
            }
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = tint)
    }
}

@Composable
private fun MusicWidget(
    media: MediaSnapshot,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit
) {
    val progressPulse = rememberInfiniteTransition(label = "musicProgress")
    val glow by progressPulse.animateFloat(
        initialValue = 0.68f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1600)),
        label = "musicGlow"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxHeight()) {
        Text("Now Playing", style = MaterialTheme.typography.titleLarge, color = Color(0xFFEAF5FF))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0x334DA3FF), Color(0x2236D6C4), Color(0x119DEBFF))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!media.albumArtUri.isNullOrBlank()) {
                    AsyncImage(
                        model = media.albumArtUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color(0xFFBFEAFF),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Column {
                Text(media.title ?: "No Media", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(media.artist ?: "Unknown Artist", style = MaterialTheme.typography.bodyLarge, color = Color(0xFFDCEBFF))
                Text(media.album ?: "Unknown Album", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBFD5F8))
            }
        }
        val progress = if (media.durationMs > 0) media.positionMs.toFloat() / media.durationMs else 0f
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = Color(0xFF8BE9FF).copy(alpha = glow),
            trackColor = Color(0x33FFFFFF)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            CircleAction(icon = Icons.Rounded.SkipPrevious, onClick = onSkipPrevious)
            CircleAction(
                icon = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                highlighted = true,
                onClick = onPlayPause
            )
            CircleAction(icon = Icons.Rounded.SkipNext, onClick = onSkipNext)
            Spacer(modifier = Modifier.width(6.dp))
            val positionStr = formatTime(media.positionMs)
            val durationStr = formatTime(media.durationMs)
            Text("$positionStr / $durationStr", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD4E7FF))
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
private fun NavigationWidget() {
    val context = LocalContext.current
    val navApps = remember {
        listOf(
            Triple("Maps", "com.google.android.apps.maps", Icons.Rounded.Map),
            Triple("Waze", "com.waze", Icons.Rounded.Directions),
            Triple("OsmAnd", "net.osmand", Icons.Rounded.MyLocation)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Navigation", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            navApps.forEach { (name, pkg, icon) ->
                val installed = remember(pkg) {
                    context.packageManager.getLaunchIntentForPackage(pkg) != null
                }
                NavAppButton(
                    label = name,
                    icon = icon,
                    installed = installed,
                    onClick = {
                        if (installed) {
                            HeadUnitCompat.launchApp(context, pkg)
                        } else {
                            HeadUnitCompat.openPlayStore(context, pkg)
                        }
                    }
                )
            }
        }
        Text(
            text = "Tap installed apps to launch · Tap others to install",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFBBD3F5)
        )
    }
}

@Composable
private fun NavAppButton(
    label: String,
    icon: ImageVector,
    installed: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isFocused) 1.08f else 1f, label = "navScale")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .shadow(if (isFocused) 16.dp else 6.dp, RoundedCornerShape(16.dp), ambientColor = Color(0x334DA3FF))
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (installed) Brush.linearGradient(listOf(Color(0x554DA3FF), Color(0x3336D6C4)))
                else Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (installed) Color(0xFF9DEBFF) else Color(0xFF668899),
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (installed) Color.White else Color(0xFF668899)
        )
        Text(
            text = if (installed) "installed" else "get",
            style = MaterialTheme.typography.labelLarge,
            color = if (installed) Color(0xFF4ADE80) else Color(0xFFFF8844)
        )
    }
}

@Composable
private fun AppsQuickPanel(onOpenDrawer: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Quick Apps", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Text("Swipe pages for Music / Navigation / Apps", color = Color(0xFFCCE1FF))
        DockIcon(Icons.Rounded.Apps, "Open Drawer", selected = true, onClick = onOpenDrawer)
    }
}

@Composable
private fun TripAndObdPanel(
    speed: Int,
    avgSpeed: Int,
    distance: Float,
    rpm: Int?,
    coolantTemp: Int?,
    obd: ObdSnapshot,
    weather: WeatherSnapshot?,
    useImperial: Boolean,
    onOpenObd: () -> Unit
) {
    var gpsSignalLost by remember { mutableStateOf(false) }
    LaunchedEffect(speed, distance) {
        if (speed == 0 && distance == 0f) {
            delay(10_000L)
            gpsSignalLost = true
        } else {
            gpsSignalLost = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxHeight()) {
        Text("Trip Computer", style = MaterialTheme.typography.titleLarge, color = Color.White)

        if (gpsSignalLost) {
            GpsSignalLostBanner()
        }

        StatRow("GPS Speed", speed.toDisplaySpeed(useImperial), Icons.Rounded.Speed)
        StatRow("Avg Speed", avgSpeed.toDisplaySpeed(useImperial), Icons.AutoMirrored.Rounded.TrendingFlat)
        StatRow("Distance", "%.1f km".format(distance), Icons.Rounded.Directions)
        HorizontalDivider(color = Color(0x33D8E8FF), modifier = Modifier.padding(vertical = 4.dp))
        Text("OBD Live Data", style = MaterialTheme.typography.titleMedium, color = Color(0xFFE6F2FF))
        StatRow("RPM", "${rpm ?: "--"}", Icons.Rounded.GraphicEq)
        StatRow("Coolant", "${coolantTemp ?: "--"} °C", Icons.Rounded.MyLocation)

        // OBD alert banner
        if (obd.engineOverheat || obd.fuelLow) {
            ObdAlertBanner(obd)
        }

        // Weather widget
        WeatherWidget(weather)

        DockIcon(Icons.Rounded.Speed, "Full OBD", selected = true, onClick = onOpenObd)
    }
}

@Composable
private fun ObdAlertBanner(obd: ObdSnapshot) {
    val pulse = rememberInfiniteTransition(label = "alertPulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.75f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700)),
        label = "alertAlpha"
    )
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        alpha = 0.9f,
        glowColor = Color(0x55FF4444)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Warning,
                contentDescription = null,
                tint = Color(0xFFFF5555).copy(alpha = alpha),
                modifier = Modifier.size(22.dp)
            )
            Column {
                if (obd.engineOverheat) {
                    Text(
                        "ENGINE HOT — ${obd.coolantTempC}°C",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFFF8888).copy(alpha = alpha),
                        fontWeight = FontWeight.Bold
                    )
                }
                if (obd.fuelLow) {
                    Text(
                        "FUEL LOW — ${obd.fuelLevelPercent}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFFFAA55).copy(alpha = alpha),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun GpsSignalLostBanner() {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        alpha = 0.85f,
        glowColor = Color(0x33FFAA33)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.LocationOff,
                contentDescription = null,
                tint = Color(0xFFFFBB55),
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "GPS Signal Lost",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFFFCC88),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Enable location or move to open sky",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFBBAA88)
                )
            }
        }
    }
}

@Composable
private fun WeatherWidget(weather: WeatherSnapshot?) {
    GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.7f) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (weather != null && weather.iconUrl.isNotBlank()) {
                AsyncImage(
                    model = weather.iconUrl,
                    contentDescription = weather.conditionText,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                Icon(
                    Icons.Rounded.WbCloudy,
                    contentDescription = null,
                    tint = Color(0xFF7799BB),
                    modifier = Modifier.size(28.dp)
                )
            }
            Column {
                if (weather != null) {
                    Text(
                        text = "${weather.tempC}°C  ${weather.cityName}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                    Text(
                        text = weather.conditionText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFBBD3F5)
                    )
                } else {
                    Text(
                        text = "Weather unavailable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF7799BB)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = Color(0xFF9DEBFF), modifier = Modifier.size(18.dp))
            Text(label, color = Color(0xFFD7E9FF), style = MaterialTheme.typography.bodyLarge)
        }
        Text(value, color = Color.White, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CircleAction(
    icon: ImageVector,
    highlighted: Boolean = false,
    onClick: () -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isFocused) 1.18f else 1f, label = "actionScale")
    val background = if (highlighted || isFocused) {
        Brush.radialGradient(listOf(Color(0x664DA3FF), Color(0x334DA3FF), Color.Transparent))
    } else {
        Brush.radialGradient(listOf(Color(0x22FFFFFF), Color.Transparent))
    }
    Box(
        modifier = Modifier
            .size(if (highlighted) 54.dp else 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}
