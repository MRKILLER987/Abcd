package com.jarvis.abcd

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/**
 * Ye tile Notification bar ke Quick Settings mein dikhega.
 * Pehli baar edit karke isko drag karna padega wahan - Android ka rule hai.
 * Uske baad ek tap se overlay ON/OFF.
 */
class QuickToggleTileService : TileService() {

    private var isOn = false

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.state = if (isOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        qsTile?.updateTile()
    }

    override fun onClick() {
        super.onClick()
        isOn = !isOn

        if (isOn) {
            startService(Intent(this, OverlayService::class.java))
        } else {
            stopService(Intent(this, OverlayService::class.java))
        }

        qsTile?.state = if (isOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        qsTile?.updateTile()
    }
}
