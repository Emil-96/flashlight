package dev.carls.flashlight

data class FakeFlashlightSettings(
    override var opensControlsWhenUnlocked: Boolean = true,
    override var opensControlsWhenLocked: Boolean = true,
    override var startBrightness: StartBrightness = StartBrightness.LAST_USED,
    override var fixedBrightnessLevel: Int? = null,
    override var turnsOffAutomatically: Boolean = false,
    override var turnsOnWhenAppOpens: Boolean = false,
    override var turnsOffWhenAppLeaves: Boolean = false,
) : FlashlightSettings
