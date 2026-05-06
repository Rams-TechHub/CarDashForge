package com.qilabs.cardashforge.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.rounded.Pause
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
import coil3.compose.rememberAsyncImagePainter
import com.qilabs.cardashforge.R

import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.components.DashboardWidget
import com.qilabs.cardashforge.ui.components.MediaWidget
import com.qilabs.cardashforge.ui.components.ClimateWidget
import com.qilabs.cardashforge.ui.components.PhoneWidget
import com.qilabs.cardashforge.ui.components.WeatherWidget
import com.qilabs.cardashforge.compat.HeadUnitCompat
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil3.ImageLoader
import coil3.toBitmap
import coil3.request.allowHardware
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.qilabs.cardashforge.domain.model.MediaSnapshot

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
    val mediaApp by appSettingsViewModel.mediaApp.collectAsStateWithLifecycle()
    val navigationApp by appSettingsViewModel.navigationApp.collectAsStateWithLifecycle()
    val phoneApp by appSettingsViewModel.phoneApp.collectAsStateWithLifecycle()
    val persistedSplit by appSettingsViewModel.splitRatio.collectAsStateWithLifecycle()
    val persistedPage by appSettingsViewModel.homePage.collectAsStateWithLifecycle()
    var leftPanelWeight by remember(persistedSplit) { mutableFloatStateOf(persistedSplit) }
    val animatedWeight by animateFloatAsState(targetValue = leftPanelWeight, label = "split")
    var selectedDock by remember { mutableStateOf("Home") }
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = persistedPage, pageCount = { 3 })
    
    val context = LocalContext.current
    var ambientColor by remember { mutableStateOf<Color?>(null) }
    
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
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                    // Left Panel: Navigation Map
                    GlassSurface(
                        modifier = Modifier
                            .weight(animatedWeight)
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = (1f - (pageOffset * 0.12f)).coerceIn(0.82f, 1f)
                                scaleX = 1f - (pageOffset * 0.04f)
                                scaleY = 1f - (pageOffset * 0.04f)
                            }
                            .clickable {
                                if (navigationApp.isNotEmpty()) {
                                    HeadUnitCompat.launchApp(context, navigationApp)
                                }
                            },
                        alpha = 0.78f,
                        glowColor = ambientColor?.copy(alpha = 0.4f) ?: Color(0x334DA3FF)
                    ) {
                        // Navigation Map
                        AsyncImage(
                            model = R.drawable.navigation_map_placeholder,
                            contentDescription = "Navigation Map",
                            modifier = Modifier.fillMaxSize()
                        )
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
                                    }
                                }
                            }
                    )
                    // Right Panel: Vehicle Visualization and Widgets
                    Column(
                        modifier = Modifier
                            .weight(1f - animatedWeight)
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = (1f - (pageOffset * 0.12f)).coerceIn(0.82f, 1f)
                                scaleX = 1f - (pageOffset * 0.04f)
                                scaleY = 1f - (pageOffset * 0.04f)
                            },
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Vehicle Visualization (Placeholder for now)
                        GlassSurface(modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = 8.dp)) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                // Car Image
                                AsyncImage(
                                    model = R.drawable.car_model_3_side_view, // Assuming we add this drawable
                                    contentDescription = "Car Model",
                                    modifier = Modifier.fillMaxSize(0.8f)
                                )
                                // Telemetry Overlays (Placeholders)
                                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("84%", color = Color.Green, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                                        Text("${obd.fuelLevelPercent ?: "--"}%", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${obd.speedKph ?: trip.gpsSpeedKph} km/h", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                                        Text("Range: ${trip.distanceKm.toInt()} km", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                                    }
                                }
                            }
                        }
                        // 2x2 Widget Grid
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                                MediaWidget(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(end = 8.dp, bottom = 8.dp)
                                        .clickable {
                                            if (mediaApp.isNotEmpty()) {
                                                HeadUnitCompat.launchApp(context, mediaApp)
                                            } else {
                                                onOpenMusic()
                                            }
                                        },
                                    media = media,
                                    onPlayPause = viewModel::playPause,
                                    onSkipNext = viewModel::skipToNext,
                                    onSkipPrevious = viewModel::skipToPrevious
                                )
                                ClimateWidget(modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 8.dp, top = 8.dp))
                            }
                            Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                                PhoneWidget(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(start = 8.dp, bottom = 8.dp)
                                        .clickable {
                                            if (phoneApp.isNotEmpty()) {
                                                HeadUnitCompat.launchApp(context, phoneApp)
                                            }
                                        }
                                )
                                WeatherWidget(modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 8.dp, top = 8.dp))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            BottomDock(
                selected = selectedDock,
                onSelect = { selectedDock = it },
                onOpenDrawer = onOpenDrawer,
                onOpenStore = onOpenStore,
                onOpenMusic = onOpenMusic,
                onOpenObd = onOpenObd,
                onOpenSettings = onOpenSettings
            )
        }
    }
}

@Composable
fun TopStatusBar(
    speedKph: Int,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Home, contentDescription = "Home", tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("AURA EV", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Battery percentage
            Text("84%", style = MaterialTheme.typography.titleMedium, color = Color.Green)
            Spacer(modifier = Modifier.width(16.dp))
            // Speed and Range
            Column(horizontalAlignment = Alignment.End) {
                Text("$speedKph km/h", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text("380 km Range", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            // Time and Date
            Column(horizontalAlignment = Alignment.End) {
                val currentTime = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()) }
                Text(currentTime, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("Nov 15", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }
    }
}

@Composable
fun BottomDock(
    selected: String,
    onSelect: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenObd: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xAA000000))
            .padding(vertical = 8.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DockItem(icon = Icons.Rounded.Apps, label = "Menu", isSelected = selected == "Menu") { onOpenDrawer(); onSelect("Menu") }
        DockItem(icon = Icons.Rounded.Directions, label = "Navigation", isSelected = selected == "Navigation") { /* TODO: Implement Navigation */ onSelect("Navigation") }
        DockItem(icon = Icons.Rounded.LibraryMusic, label = "Media", isSelected = selected == "Media") { onOpenMusic(); onSelect("Media") }
        // Central Voice Assistant Button
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { /* TODO: Implement Voice Assistant */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(id = R.drawable.ic_mic), contentDescription = "Voice Assistant", tint = Color.White, modifier = Modifier.size(36.dp))
        }
        DockItem(icon = Icons.Rounded.Call, label = "Phone", isSelected = selected == "Phone") { /* TODO: Implement Phone */ onSelect("Phone") }
        DockItem(icon = painterResource(id = R.drawable.ic_car), label = "Vehicles Status", isSelected = selected == "Vehicles Status") { onOpenObd(); onSelect("Vehicles Status") }
        DockItem(icon = Icons.Rounded.Storefront, label = "Store", isSelected = selected == "Store") { onOpenStore(); onSelect("Store") }
    }
}

@Composable
fun DockItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        val tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.7f)
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(32.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

// Removed unused widgets from previous implementation
/*
@Composable
fun MusicWidget(
    media: MediaSnapshot,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit
) { /* ... */ }

@Composable
fun NavigationWidget() { /* ... */ }

@Composable
fun AppsQuickPanel(onOpenDrawer: () -> Unit) { /* ... */ }

@Composable
fun TripAndObdPanel(
    speed: Int,
    avgSpeed: Int,
    distance: Float,
    rpm: Int?,
    coolantTemp: Int?,
    onOpenObd: () -> Unit
) { /* ... */ }

@Composable
private fun StatRow(label: String, value: String, icon: ImageVector) { /* ... */ }

@Composable
private fun CircleAction(
    icon: ImageVector,
    highlighted: Boolean = false,
    onClick: () -> Unit = {}
) { /* ... */ }
*/
