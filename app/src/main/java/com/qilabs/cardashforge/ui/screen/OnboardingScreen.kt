package com.qilabs.cardashforge.ui.screen

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import com.qilabs.cardashforge.R
import com.qilabs.cardashforge.ui.components.CarGradientBackground
import com.qilabs.cardashforge.ui.components.GlassSurface
import com.qilabs.cardashforge.ui.permissions.hasAllRuntimePermissions
import com.qilabs.cardashforge.ui.permissions.requiredRuntimePermissions

@Composable
fun OnboardingScreen(onContinue: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    var allGranted by remember { mutableStateOf(hasAllRuntimePermissions(context)) }
    var showSettingsHint by remember { mutableStateOf(false) }
    val requiredPermissions = remember { requiredRuntimePermissions() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        allGranted = result.values.all { it } && hasAllRuntimePermissions(context)
        val deniedPermanently = requiredPermissions.any { permission ->
            val granted = result[permission] == true
            !granted && activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
        showSettingsHint = !allGranted && deniedPermanently
    }

    LaunchedEffect(allGranted) {
        if (allGranted) onContinue()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CarGradientBackground()
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .zIndex(1f),
                alpha = 0.8f
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.car_dash_forge_logo),
                        contentDescription = "CarDashForge Logo",
                        modifier = Modifier.size(120.dp)
                    )
                    Text("CarDashForge", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Premium launcher for head units. Grant permissions for live trip, OBD telemetry, and intelligent controls."
                    )
                    Button(
                        onClick = {
                            permissionLauncher.launch(requiredPermissions.toTypedArray())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Grant Permissions")
                    }
                    if (showSettingsHint) {
                        Button(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                        ) {
                            Text("Open App Settings")
                        }
                    }
                    Button(
                        onClick = onContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .padding(top = 8.dp)
                    ) {
                        Text("Continue")
                    }
                }
            }
        }
    }
}
