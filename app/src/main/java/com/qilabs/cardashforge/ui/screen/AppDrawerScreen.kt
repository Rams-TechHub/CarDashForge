package com.qilabs.cardashforge.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.focusable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.rounded.SearchOff
import com.qilabs.cardashforge.compat.HeadUnitCompat
import com.qilabs.cardashforge.domain.model.AppCategory
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.viewmodel.AppDrawerViewModel

@Composable
fun AppDrawerScreen(onBack: () -> Unit, viewModel: AppDrawerViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }
    val grouped = filtered.groupBy { it.category }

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
                Text("App Drawer", style = MaterialTheme.typography.titleLarge)
            }
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChanged,
                label = { Text("Search apps") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
            )
            if (filtered.isEmpty() && query.isNotBlank()) {
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    alpha = 0.7f
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = Color(0xFF7799BB),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "No apps found for \"$query\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFD7E9FF)
                        )
                        Text(
                            "Try a different search term",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9AAECC)
                        )
                    }
                }
            }
            LazyColumn(modifier = Modifier.padding(top = 14.dp).fillMaxHeight()) {
                AppCategory.entries.forEach { category ->
                    val categoryApps = grouped[category].orEmpty()
                    if (categoryApps.isNotEmpty()) {
                        item {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFBFE5FF),
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                categoryApps.forEach { app ->
                                    var isFocused by remember { mutableStateOf(false) }
                                    val scale by animateFloatAsState(if (isFocused) 1.1f else 1f, label = "appScale")
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .graphicsLayer {
                                                scaleX = scale
                                                scaleY = scale
                                            }
                                            .onFocusChanged { isFocused = it.isFocused }
                                            .focusable()
                                            .shadow(
                                                if (isFocused) 12.dp else 0.dp,
                                                RoundedCornerShape(18.dp),
                                                ambientColor = Color(0x334DA3FF)
                                            )
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    if (isFocused) listOf(Color(0x664DA3FF), Color(0x443EA8D8))
                                                    else listOf(Color(0x332C3F66), Color(0x223EA8D8))
                                                )
                                            )
                                            .clickable {
                                                val launched = HeadUnitCompat.launchApp(context, app.packageName)
                                                if (!launched) {
                                                    Toast.makeText(
                                                        context,
                                                        "Unable to launch ${app.label}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                            .padding(vertical = 14.dp, horizontal = 16.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Apps,
                                            contentDescription = null,
                                            tint = if (isFocused) Color.White else Color(0xFF9DEBFF),
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
