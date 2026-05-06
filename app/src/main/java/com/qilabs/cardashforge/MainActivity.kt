package com.qilabs.cardashforge

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qilabs.cardashforge.compat.HeadUnitCompat
import com.qilabs.cardashforge.ui.navigation.CarDashNavHost
import com.qilabs.cardashforge.ui.theme.CarDashForgeTheme
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val appSettingsViewModel: AppSettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        val profile = HeadUnitCompat.profile()
        if (profile.keepScreenOnRecommended) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        enableEdgeToEdge()
        setContent {
            val darkTheme = appSettingsViewModel.darkTheme.collectAsStateWithLifecycle().value
            CarDashForgeTheme(darkTheme = darkTheme) {
                CarDashNavHost(appSettingsViewModel = appSettingsViewModel)
            }
        }
    }
}
