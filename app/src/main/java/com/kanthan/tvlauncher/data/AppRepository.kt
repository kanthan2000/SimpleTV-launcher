package com.kanthan.tvlauncher.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import com.kanthan.tvlauncher.domain.AppInfo
import com.kanthan.tvlauncher.domain.LauncherApps

class AppRepository(context: Context) {
    private val packageManager = context.applicationContext.packageManager

    @Suppress("DEPRECATION")
    fun findSupportedApps(): LauncherApps {
        val applications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            packageManager.getInstalledApplications(0)
        }

        fun findApp(matches: (String) -> Boolean): AppInfo? = applications
            .asSequence()
            .mapNotNull { application ->
                val label = packageManager.getApplicationLabel(application).toString()
                if (!matches(label)) return@mapNotNull null
                val launchIntent = packageManager.getLaunchIntentForPackage(application.packageName)
                    ?: return@mapNotNull null
                // A launch intent confirms this installed package can actually be opened.
                runCatching {
                    val drawable = packageManager.getApplicationIcon(application)
                    AppInfo(label, application.packageName, drawable.toBitmap())
                }.getOrNull()
            }
            .firstOrNull()

        return LauncherApps(
            youtube = findApp { it.contains("youtube", ignoreCase = true) },
            hotstar = findApp {
                it.contains("jiohotstar", ignoreCase = true) || it.contains("hotstar", ignoreCase = true)
            }
        )
    }

    private fun Drawable.toBitmap(): Bitmap {
        val width = intrinsicWidth.coerceAtLeast(1)
        val height = intrinsicHeight.coerceAtLeast(1)
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = Canvas(bitmap)
            setBounds(0, 0, canvas.width, canvas.height)
            draw(canvas)
        }
    }
}
