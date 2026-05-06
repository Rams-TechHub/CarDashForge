package com.qilabs.cardashforge.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.qilabs.cardashforge.ui.permissions.hasAllRuntimePermissions
import com.qilabs.cardashforge.ui.screen.AppDrawerScreen
import com.qilabs.cardashforge.ui.screen.ForgeStoreScreen
import com.qilabs.cardashforge.ui.screen.HomeDashboardScreen
import com.qilabs.cardashforge.ui.screen.MusicPlayerScreen
import com.qilabs.cardashforge.ui.screen.ObdTripScreen
import com.qilabs.cardashforge.ui.screen.OnboardingScreen
import com.qilabs.cardashforge.ui.screen.SettingsScreen
import com.qilabs.cardashforge.ui.viewmodel.AppSettingsViewModel

object Destinations {
    const val Onboarding = "onboarding"
    const val Home = "home"
    const val Drawer = "drawer"
    const val Settings = "settings"
    const val Store = "store"
    const val Music = "music"
    const val Obd = "obd"
}

@Composable
fun CarDashNavHost(
    appSettingsViewModel: AppSettingsViewModel,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val startDestination = if (hasAllRuntimePermissions(context)) Destinations.Home else Destinations.Onboarding
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Destinations.Onboarding) {
            OnboardingScreen(
                onContinue = {
                    navController.navigate(Destinations.Home) {
                        popUpTo(Destinations.Onboarding) { inclusive = true }
                    }
                }
            )
        }
        composable(Destinations.Home) {
            HomeDashboardScreen(
                onOpenDrawer = { navController.navigate(Destinations.Drawer) },
                onOpenSettings = { navController.navigate(Destinations.Settings) },
                onOpenStore = { navController.navigate(Destinations.Store) },
                onOpenMusic = { navController.navigate(Destinations.Music) },
                onOpenObd = { navController.navigate(Destinations.Obd) },
                appSettingsViewModel = appSettingsViewModel
            )
        }
        composable(Destinations.Drawer) {
            AppDrawerScreen(onBack = { navController.popBackStack() })
        }
        composable(Destinations.Settings) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                appSettingsViewModel = appSettingsViewModel
            )
        }
        composable(Destinations.Store) {
            ForgeStoreScreen(onBack = { navController.popBackStack() })
        }
        composable(Destinations.Music) {
            MusicPlayerScreen(onBack = { navController.popBackStack() })
        }
        composable(Destinations.Obd) {
            ObdTripScreen(onBack = { navController.popBackStack() })
        }
    }
}
