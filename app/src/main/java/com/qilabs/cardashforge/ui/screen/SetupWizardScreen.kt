package com.qilabs.cardashforge.ui.screen

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qilabs.cardashforge.R
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.permissions.hasAllRuntimePermissions
import com.qilabs.cardashforge.ui.permissions.requiredRuntimePermissions
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SetupWizardScreen(
    onSetupComplete: () -> Unit,
    appSettingsViewModel: AppSettingsViewModel
) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = 5

    Box(modifier = Modifier.fillMaxSize()) {
        CarGradientBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Progress Indicator Bar
            GlassSurface(modifier = Modifier.fillMaxWidth(), alpha = 0.85f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.car_dash_forge_logo),
                            contentDescription = null,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "CarDashForge Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Step Dots Indicator
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in 0 until totalSteps) {
                            Box(
                                modifier = Modifier
                                    .size(if (i == currentStep) 24.dp else 10.dp, 10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i == currentStep) Color(0xFF38BDF8)
                                        else if (i < currentStep) Color(0xFF10B981)
                                        else Color(0xFF334155)
                                    )
                            )
                        }
                    }
                }
            }

            // Step Content Area with Horizontal Slide Animation
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> -width } + fadeOut())
                        } else {
                            (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> width } + fadeOut())
                        }
                    },
                    label = "setupStep"
                ) { step ->
                    GlassSurface(
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.82f
                    ) {
                        when (step) {
                            0 -> StepWelcome(onNext = { currentStep = 1 })
                            1 -> StepPermissions(onNext = { currentStep = 2 })
                            2 -> StepDefaultLauncher(onNext = { currentStep = 3 })
                            3 -> StepPreferences(appSettingsViewModel, onNext = { currentStep = 4 })
                            4 -> StepFinish(onFinish = onSetupComplete)
                        }
                    }
                }
            }

            // Navigation Bottom Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    IconButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                } else {
                    Spacer(modifier = Modifier.width(52.dp))
                }

                if (currentStep < totalSteps - 1) {
                    Button(
                        onClick = { currentStep++ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
                    ) {
                        Text("Next", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color(0xFF0F172A))
                    }
                } else {
                    Button(
                        onClick = onSetupComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("Launch Cockpit 🚀", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepWelcome(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.car_dash_forge_logo),
            contentDescription = null,
            modifier = Modifier.size(110.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Welcome to CarDashForge",
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your connected automotive cockpit optimized for maximum smoothness, safety & aesthetics.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF94A3B8),
            modifier = Modifier.fillMaxWidth(0.7f)
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
        ) {
            Text("Begin Setup", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color(0xFF0F172A))
        }
    }
}

@Composable
private fun StepPermissions(onNext: () -> Unit) {
    val context = LocalContext.current
    var permissionsGranted by remember { mutableStateOf(hasAllRuntimePermissions(context)) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionsGranted = hasAllRuntimePermissions(context)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "SYSTEM PERMISSIONS",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF38BDF8),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Enable Core Driving Features",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Grant permissions to enable real-time GPS speed, OBD2 Bluetooth telemetry, and media player controls.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PermissionCard(
                icon = Icons.Rounded.LocationOn,
                title = "Location Access",
                subtitle = "GPS speed & distance tracking",
                granted = permissionsGranted,
                modifier = Modifier.weight(1f)
            )
            PermissionCard(
                icon = Icons.Rounded.Bluetooth,
                title = "Bluetooth Access",
                subtitle = "ELM327 OBD2 adapter link",
                granted = permissionsGranted,
                modifier = Modifier.weight(1f)
            )
            PermissionCard(
                icon = Icons.Rounded.Notifications,
                title = "Media Session",
                subtitle = "Now Playing metadata & controls",
                granted = permissionsGranted,
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = {
                if (permissionsGranted) {
                    onNext()
                } else {
                    launcher.launch(requiredRuntimePermissions().toTypedArray())
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (permissionsGranted) Color(0xFF10B981) else Color(0xFF38BDF8)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (permissionsGranted) "Permissions Granted — Continue" else "Grant Permissions",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF))))
            .border(
                width = 1.dp,
                color = if (granted) Color(0xFF10B981) else Color(0x33FFFFFF),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = if (granted) Color(0xFF10B981) else Color(0xFF38BDF8))
                if (granted) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF10B981))
                }
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
        }
    }
}

@Composable
private fun StepDefaultLauncher(onNext: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "DEFAULT LAUNCHER",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF38BDF8),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Set as Home Interface",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "To replace your stock OEM interface, select CarDashForge as your default Home Launcher.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(0x3338BDF8), Color(0x111E293B))))
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(48.dp))
                Column {
                    Text("Always Boot to CarDashForge", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Tap below to open Android Home Settings and choose CarDashForge.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                }
            }
        }

        Button(
            onClick = {
                runCatching {
                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                }
                onNext()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Set Default Launcher Settings", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StepPreferences(
    appSettingsViewModel: AppSettingsViewModel,
    onNext: () -> Unit
) {
    var isImperial by remember { mutableStateOf(false) }
    var apiKey by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "TELEMETRY & UNITS",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF38BDF8),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Cockpit Preferences",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Unit Selection Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF))))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SPEED & DISTANCE UNITS", style = MaterialTheme.typography.labelLarge, color = Color(0xFF38BDF8))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                isImperial = false
                                appSettingsViewModel.setUseImperialUnits(false)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isImperial) Color(0xFF38BDF8) else Color(0x22FFFFFF)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("KM/H (°C)")
                        }
                        Button(
                            onClick = {
                                isImperial = true
                                appSettingsViewModel.setUseImperialUnits(true)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isImperial) Color(0xFF38BDF8) else Color(0x22FFFFFF)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("MPH (°F)")
                        }
                    }
                }
            }

            // Weather Key Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF))))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LIVE WEATHER API KEY (OPTIONAL)", style = MaterialTheme.typography.labelLarge, color = Color(0xFF38BDF8))
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = {
                            apiKey = it
                            appSettingsViewModel.setWeatherApiKey(it)
                        },
                        label = { Text("OpenWeatherMap Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Preferences & Continue", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StepFinish(onFinish: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(72.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text("Setup Complete!", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text("CarDashForge is configured and ready for your connected drive.", style = MaterialTheme.typography.bodyLarge, color = Color(0xFF94A3B8))
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onFinish,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
        ) {
            Text("Launch Cockpit Dashboard 🚀", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
