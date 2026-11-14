package dev.carls.flashlight

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dev.carls.flashlight.torch.Torch
import dev.carls.flashlight.torch.formatAsPercentage

// Don't rename or move this class: Android identifies the tile by it, so users would lose their added tile
class TorchQSTileService : TileService() {

    private val torch: Torch by lazy { createTorch() }
    private val tileStatus: QuickSettingsTileStatus by lazy { SharedPreferencesQuickSettingsTileStatus(this) }
    private val brightnessLevelStorage: BrightnessLevelStorage by lazy {
        SharedPreferencesBrightnessLevelStorage(this)
    }
    private val settings: FlashlightSettings by lazy { SharedPreferencesFlashlightSettings(this) }

    private var isTorchOn = false
    private var isTorchAvailable = true
    private var strengthLevel = 0

    private val listener = object : Torch.Listener {
        override fun onTorchModeChanged(isOn: Boolean) {
            isTorchOn = isOn
            isTorchAvailable = true
            // The level may have changed while the tile wasn't listening
            if (isOn) torch.currentStrengthLevel()?.let(::rememberStrengthLevel)
            updateTile()
        }

        override fun onTorchUnavailable() {
            isTorchAvailable = false
            updateTile()
        }

        override fun onStrengthLevelChanged(strengthLevel: Int) {
            rememberStrengthLevel(strengthLevel)
            updateTile()
        }
    }

    override fun onTileAdded() {
        super.onTileAdded()
        tileStatus.setTileAdded(true)
    }

    override fun onTileRemoved() {
        tileStatus.setTileAdded(false)
        super.onTileRemoved()
    }

    override fun onStartListening() {
        super.onStartListening()
        // The tile can only listen while it's in the panel; this also covers tiles added before
        // the app recorded it
        tileStatus.setTileAdded(true)
        // The app may have changed the brightness while the tile wasn't listening
        brightnessLevelStorage.loadBrightnessLevel()?.let { strengthLevel = it }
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
        val switched = if (isTorchOn) {
            torch.turnOff()
        } else {
            torch.turnOn(settings.startBrightnessLevel(torch, lastBrightnessLevel = strengthLevel.takeIf { it > 0 }))
        }
        if (!switched) {
            isTorchAvailable = false
            updateTile()
        }
    }

    private fun rememberStrengthLevel(newStrengthLevel: Int) {
        strengthLevel = newStrengthLevel
        brightnessLevelStorage.saveBrightnessLevel(newStrengthLevel)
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
