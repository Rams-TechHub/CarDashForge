package com.qilabs.cardashforge.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.qilabs.cardashforge.compat.HeadUnitCompat
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface

private data class StoreItem(val title: String, val subtitle: String, val packageName: String)

@Composable
fun ForgeStoreScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val featured = listOf(
        StoreItem("Google Maps", "Navigation - Featured", "com.google.android.apps.maps"),
        StoreItem("Spotify", "Music - Trending", "com.spotify.music"),
        StoreItem("Waze", "Navigation - Community", "com.waze")
    )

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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null)
                    Text("Forge Store", style = MaterialTheme.typography.titleLarge)
                }
            }

            Text(
                "Featured, Trending, and Categories (Basic Version)",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn {
                items(featured) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(0x26369DCD), Color(0x1A3A2B67))))
                            .clickable {
                                val opened = HeadUnitCompat.openPlayStore(context, item.packageName)
                                if (!opened) {
                                    Toast.makeText(
                                        context,
                                        "No app store available on this head unit",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            .padding(vertical = 14.dp, horizontal = 12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(item.title, style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD3E5FF))
                    }
                }
            }
        }
    }
}
