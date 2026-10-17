package com.emil.flashlight

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class TorchQSTileService : TileService() {

    private val torch by lazy { Torch(this) }

    private var flash = false
    private var available = true
    private var strengthLevel = 0

    private val listener = object : Torch.Listener {
        override fun onTorchModeChanged(enabled: Boolean) {
            flash = enabled
            available = true
            // The level may have changed while the tile wasn't listening
            if (enabled) torch.currentStrengthLevel()?.let { strengthLevel = it }
            updateTile()
        }

        override fun onTorchUnavailable() {
            available = false
            updateTile()
        }

        override fun onStrengthLevelChanged(level: Int) {
            strengthLevel = level
            updateTile()
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        available = torch.isPresent
        torch.registerListener(listener)
        updateTile()
    }

    override fun onStopListening() {
        torch.unregisterListener(listener)
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        val switched = if (flash) torch.turnOff() else torch.turnOn(strengthLevel)
        if (!switched) {
            available = false
            updateTile()
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.state = when {
            !available -> Tile.STATE_UNAVAILABLE
            flash -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        tile.subtitle = when {
            !available -> null
            !flash -> getString(R.string.tile_off)
            torch.supportsStrengthLevel -> torch.formatPercent(strengthLevel)
            else -> null
        }
        tile.updateTile()
    }
}
