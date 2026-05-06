package com.qilabs.cardashforge.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import com.qilabs.cardashforge.domain.model.AppCategory
import com.qilabs.cardashforge.domain.model.LauncherApp
import com.qilabs.cardashforge.domain.repository.AppsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AndroidAppsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : AppsRepository {
    override suspend fun loadApps(): List<LauncherApp> {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .asSequence()
            .filter { it.activityInfo.packageName != context.packageName }
            .map {
                val label = it.loadLabel(packageManager).toString()
                val pkg = it.activityInfo.packageName
                val category = mapCategory(it.activityInfo.applicationInfo)
                LauncherApp(label = label, packageName = pkg, category = category)
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun mapCategory(info: ApplicationInfo): AppCategory {
        return when (info.category) {
            ApplicationInfo.CATEGORY_MAPS -> AppCategory.Navigation
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO -> AppCategory.Media
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.Tools
            else -> AppCategory.Other
        }
    }
}
