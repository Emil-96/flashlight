package com.emil.flashlight.ui

data class FlashlightUiState(
    val isTorchPresent: Boolean,
    val isTorchAvailable: Boolean,
    val isTorchOn: Boolean,
    /** Brightness the torch is on at, or will be turned on at. */
    val brightnessLevel: Int,
    /** 1 when the brightness can't be adjusted. */
    val maximumBrightnessLevel: Int,
    val isQuickSettingsTileAdded: Boolean,
) {
    val supportsBrightnessControl: Boolean get() = maximumBrightnessLevel > 1

    val areControlsEnabled: Boolean get() = isTorchPresent && isTorchAvailable
}
