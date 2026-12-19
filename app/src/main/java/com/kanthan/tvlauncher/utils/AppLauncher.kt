package com.kanthan.tvlauncher.utils

import android.content.ActivityNotFoundException
import android.content.Context

object AppLauncher {
    fun launch(context: Context, packageName: String): Boolean {
        val packageManager = context.packageManager
        val launchIntent = runCatching {
            @Suppress("DEPRECATION")
            packageManager.getLaunchIntentForPackage(packageName)
        }.getOrNull() ?: return false

        return try {
            context.startActivity(launchIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
