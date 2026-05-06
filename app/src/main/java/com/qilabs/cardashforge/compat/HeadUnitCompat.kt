package com.qilabs.cardashforge.compat

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

enum class HeadUnitVendor {
    Fyt,
    Mtk,
    Rockchip,
    Generic
}

data class HeadUnitProfile(
    val vendor: HeadUnitVendor,
    val keepScreenOnRecommended: Boolean
)

object HeadUnitCompat {
    fun profile(): HeadUnitProfile {
        val brand = Build.BRAND.orEmpty().lowercase()
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()
        val hardware = Build.HARDWARE.orEmpty().lowercase()
        val display = Build.DISPLAY.orEmpty().lowercase()
        val fingerprint = Build.FINGERPRINT.orEmpty().lowercase()
        val joined = "$brand $manufacturer $hardware $display $fingerprint"

        val vendor = when {
            joined.contains("fyt") -> HeadUnitVendor.Fyt
            joined.contains("mtk") || joined.contains("mediatek") -> HeadUnitVendor.Mtk
            joined.contains("rk") || joined.contains("rockchip") -> HeadUnitVendor.Rockchip
            else -> HeadUnitVendor.Generic
        }
        return HeadUnitProfile(vendor = vendor, keepScreenOnRecommended = true)
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        val packageManager = context.packageManager
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        if (launchIntent != null) {
            return runCatching {
                context.startActivity(launchIntent)
                true
            }.getOrDefault(false)
        }

        // Fallback path for strict OEM launchers that hide launch intents.
        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
            setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(leanbackIntent)
            true
        }.getOrDefault(false)
    }

    fun openPlayStore(context: Context, packageName: String): Boolean {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {
            context.startActivity(marketIntent)
            true
        } catch (_: ActivityNotFoundException) {
            runCatching {
                context.startActivity(webIntent)
                true
            }.getOrDefault(false)
        }
    }
}
