/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.akumaki.strumma.aod

import android.content.Intent
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dev.akumaki.strumma.MainActivity
import dev.akumaki.strumma.R
import dev.akumaki.strumma.utils.startActivityAndCollapseCompat

class AodModeTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val launchIntent =
            Intent(this, MainActivity::class.java).apply {
                action = ACTION_AOD_MODE
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }

        startActivityAndCollapseCompat(launchIntent)
    }

    private fun updateTile() {
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            label = getString(R.string.aod_mode)
            icon = Icon.createWithResource(this@AodModeTileService, R.drawable.bedtime)
            updateTile()
        }
    }
}
