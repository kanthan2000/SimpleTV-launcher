package com.kanthan.tvlauncher.domain

import android.graphics.Bitmap

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Bitmap
)

data class LauncherApps(
    val youtube: AppInfo?,
    val hotstar: AppInfo?
)
