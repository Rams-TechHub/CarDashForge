package com.qilabs.cardashforge.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val category: AppCategory
)

enum class AppCategory {
    MEDIA, NAVIGATION, PHONE, OTHER
}

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val packageManager = context.packageManager

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        
        packageManager.queryIntentActivities(intent, 0).map { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            val label = resolveInfo.loadLabel(packageManager).toString()
            val icon = resolveInfo.loadIcon(packageManager)
            val category = determineCategory(packageName)
            
            AppInfo(packageName, label, icon, category)
        }.sortedBy { it.label }
    }

    fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        intent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(it)
        }
    }

    private fun determineCategory(packageName: String): AppCategory {
        return when {
            packageName.contains("music", ignoreCase = true) || 
            packageName.contains("spotify", ignoreCase = true) ||
            packageName.contains("youtube", ignoreCase = true) ||
            packageName.contains("player", ignoreCase = true) -> AppCategory.MEDIA
            
            packageName.contains("map", ignoreCase = true) || 
            packageName.contains("navigation", ignoreCase = true) ||
            packageName.contains("waze", ignoreCase = true) -> AppCategory.NAVIGATION
            
            packageName.contains("phone", ignoreCase = true) || 
            packageName.contains("dialer", ignoreCase = true) ||
            packageName.contains("contact", ignoreCase = true) -> AppCategory.PHONE
            
            else -> AppCategory.OTHER
        }
    }
}
