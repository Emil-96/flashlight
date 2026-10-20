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
    /** False if the device doesn't let users choose a digital assistant. */
    val isAssistantRoleAvailable: Boolean,
    /** Whether the app is the digital assistant, so holding the power button toggles the torch. */
    val isAssistantRoleHeld: Boolean,
    val isPowerButtonCardDismissed: Boolean,
) {
    val supportsBrightnessControl: Boolean get() = maximumBrightnessLevel > 1

    val showsPowerButtonCard: Boolean
        get() = isAssistantRoleAvailable && !isAssistantRoleHeld && !isPowerButtonCardDismissed

    val areControlsEnabled: Boolean get() = isTorchPresent && isTorchAvailable
}
