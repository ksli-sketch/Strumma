/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService

/**
 * Starts [intent]'s activity from a Quick Settings tile and collapses the panel. Android 14 and higher only accept a
 * PendingIntent here (the Intent overload throws), so the Intent overload is used on Android 13 and lower only.
 */
fun TileService.startActivityAndCollapseCompat(intent: Intent) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        startActivityAndCollapse(
            PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
    } else {
        startActivityAndCollapseBeforeAndroid14(intent)
    }
}

@SuppressLint("StartActivityAndCollapseDeprecated")
@Suppress("DEPRECATION")
private fun TileService.startActivityAndCollapseBeforeAndroid14(intent: Intent) {
    startActivityAndCollapse(intent)
}
