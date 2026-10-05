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

import android.view.KeyEvent
import androidx.lifecycle.lifecycleScope
import com.qilabs.cardashforge.domain.repository.MediaRepository
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val appSettingsViewModel: AppSettingsViewModel by viewModels()

    @Inject
    lateinit var mediaRepository: MediaRepository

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

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_MEDIA_NEXT, KeyEvent.KEYCODE_NAVIGATE_NEXT -> {
                lifecycleScope.launch { mediaRepository.skipToNext() }
                true
            }
            KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_NAVIGATE_PREVIOUS -> {
                lifecycleScope.launch { mediaRepository.skipToPrevious() }
                true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_HEADSETHOOK -> {
                lifecycleScope.launch {
                    mediaRepository.play()
                }
                true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY -> {
                lifecycleScope.launch { mediaRepository.play() }
                true
            }
            KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                lifecycleScope.launch { mediaRepository.pause() }
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
