package dev.carls.flashlight

class FakeBrightnessLevelStorage(var savedBrightnessLevel: Int? = null) : BrightnessLevelStorage {

    override fun loadBrightnessLevel(): Int? = savedBrightnessLevel

    override fun saveBrightnessLevel(brightnessLevel: Int) {
        if (brightnessLevel > 0) savedBrightnessLevel = brightnessLevel
    }
}
