package com.emil.flashlight

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.emil.flashlight.torch.CameraTorch
import com.emil.flashlight.torch.Torch
import com.emil.flashlight.torch.formatAsPercentage

// Don't rename or move this class: Android identifies the tile by it, so users would lose their added tile
class TorchQSTileService : TileService() {

    private val torch: Torch by lazy { CameraTorch(this) }

    private var isTorchOn = false
    private var isTorchAvailable = true
    private var strengthLevel = 0

    private val listener = object : Torch.Listener {
        override fun onTorchModeChanged(isOn: Boolean) {
            isTorchOn = isOn
            isTorchAvailable = true
            // The level may have changed while the tile wasn't listening
            if (isOn) torch.currentStrengthLevel()?.let { strengthLevel = it }
            updateTile()
        }

        override fun onTorchUnavailable() {
            isTorchAvailable = false
            updateTile()
        }

        override fun onStrengthLevelChanged(strengthLevel: Int) {
            this@TorchQSTileService.strengthLevel = strengthLevel
            updateTile()
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        isTorchAvailable = torch.isPresent
        torch.registerListener(listener)
        updateTile()
    }

    override fun onStopListening() {
        torch.unregisterListener(listener)
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        val switched = if (isTorchOn) torch.turnOff() else torch.turnOn(strengthLevel)
        if (!switched) {
            isTorchAvailable = false
            updateTile()
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.state = when {
            !isTorchAvailable -> Tile.STATE_UNAVAILABLE
            isTorchOn -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        tile.subtitle = when {
            !isTorchAvailable -> null
            !isTorchOn -> getString(R.string.tile_off)
            torch.supportsStrengthLevel -> torch.formatAsPercentage(strengthLevel)
            else -> null
        }
        tile.updateTile()
    }
}
