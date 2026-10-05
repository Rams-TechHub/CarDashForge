package com.qilabs.cardashforge.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.qilabs.cardashforge.R
import com.qilabs.cardashforge.domain.model.MediaSnapshot

@Composable
fun DashboardWidget(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    GlassSurface(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                content()
            }
        }
    }
}

@Composable
fun MediaWidget(
    modifier: Modifier = Modifier,
    media: MediaSnapshot,
    onPlayPause: () -> Unit = {},
    onSkipNext: () -> Unit = {},
    onSkipPrevious: () -> Unit = {}
) {
    DashboardWidget(modifier = modifier, title = "Media", icon = Icons.Rounded.MusicNote) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (media.albumArtUri != null) {
                AsyncImage(
                    model = media.albumArtUri,
                    contentDescription = "Album Art",
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Album Art",
                    tint = Color(0xFF9DEBFF),
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                media.title ?: "No Media",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                media.artist ?: "Unknown Artist",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onSkipPrevious) {
                    Icon(painterResource(id = R.drawable.ic_skip_previous), contentDescription = "Previous", tint = Color.White)
                }
                IconButton(onClick = onPlayPause) {
                    Icon(
                        painterResource(id = if (media.isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(onClick = onSkipNext) {
                    Icon(painterResource(id = R.drawable.ic_skip_next), contentDescription = "Next", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun ClimateWidget(modifier: Modifier = Modifier) {
    DashboardWidget(modifier = modifier, title = "Climate", icon = Icons.Rounded.Thermostat) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("22.0°C", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(painterResource(id = R.drawable.ic_fan), contentDescription = "Fan", tint = Color.White)
                Text("Sync", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun PhoneWidget(modifier: Modifier = Modifier) {
    DashboardWidget(modifier = modifier, title = "Phone", icon = Icons.Rounded.Call) {
        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
            Text("Recent calls", style = MaterialTheme.typography.bodyLarge)
            Text("Contacts", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun WeatherWidget(modifier: Modifier = Modifier) {
    DashboardWidget(modifier = modifier, title = "Weather", icon = Icons.Rounded.Cloud) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("18°C", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Partly Cloudy", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
                Text("45%", style = MaterialTheme.typography.bodySmall)
                Text("42%", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
