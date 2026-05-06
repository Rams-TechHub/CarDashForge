package com.qilabs.cardashforge.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.palette.graphics.Palette
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.qilabs.cardashforge.ui.viewmodel.HomeViewModel

@Composable
fun MusicPlayerScreen(
    onBack: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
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

    Box(Modifier.fillMaxSize()) {
        CarGradientBackground(ambientColor = ambientColor)
        GlassSurface(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            alpha = 0.78f,
            glowColor = ambientColor?.copy(alpha = 0.4f) ?: Color(0x334DA3FF)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerIconButton(icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = onBack)
                    Text("Now Playing", style = MaterialTheme.typography.titleLarge)
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFF9DEBFF))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0x334DA3FF), Color(0x2239B9FF), Color(0x1140D9CC))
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
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(110.dp))
                    }
                }

                Text(media.title ?: "No Media", style = MaterialTheme.typography.headlineLarge)
                Text("${media.artist ?: "Unknown"} • ${media.album ?: "Unknown"}", style = MaterialTheme.typography.bodyLarge)
                
                val progress = if (media.durationMs > 0) media.positionMs.toFloat() / media.durationMs else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = ambientColor ?: Color(0xFF8BE9FF),
                    trackColor = Color(0x33FFFFFF)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerIconButton(icon = Icons.Rounded.SkipPrevious, onClick = viewModel::skipToPrevious)
                    PlayerIconButton(
                        icon = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        onClick = viewModel::playPause,
                        large = true
                    )
                    PlayerIconButton(icon = Icons.Rounded.SkipNext, onClick = viewModel::skipToNext)
                }
            }
        }
    }
}

@Composable
private fun PlayerIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    large: Boolean = false
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isFocused) 1.15f else 1f, label = "btnScale")
    
    Box(
        modifier = Modifier
            .size(if (large) 86.dp else 72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clip(RoundedCornerShape(20.dp))
            .background(if (isFocused) Color.White.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(if (large) 44.dp else 34.dp),
            tint = if (isFocused) Color(0xFF9DEBFF) else Color.White
        )
    }
}
