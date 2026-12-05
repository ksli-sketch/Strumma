/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.ui.theme

import android.os.Build

/** Where the theme colour taken from the system wallpaper (Android 8 to 11) comes from. */
internal enum class WallpaperColorSource {
    /** The wallpaper image itself, reduced to a palette. */
    Image,

    /** The colours the system computes for the wallpaper (WallpaperManager.getWallpaperColors). */
    PlatformColors,
}

/**
 * From Android 8.1 (API 27) reading the wallpaper image needs storage access (READ_EXTERNAL_STORAGE), which the app
 * holds only when the user granted it for local music; from Android 13 it needs MANAGE_EXTERNAL_STORAGE, which the app
 * does not request. When the image cannot be read, the system's wallpaper colours are used, which need no permission
 * and exist from Android 8.1.
 */
internal fun wallpaperColorSource(
    sdkInt: Int,
    canReadWallpaperImage: Boolean,
): WallpaperColorSource =
    when {
        sdkInt < Build.VERSION_CODES.O_MR1 -> WallpaperColorSource.Image
        sdkInt < Build.VERSION_CODES.TIRAMISU && canReadWallpaperImage -> WallpaperColorSource.Image
        else -> WallpaperColorSource.PlatformColors
    }
