package dev.carls.flashlight

import dev.carls.flashlight.torch.FakeTorch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashlightSettingsTest {

    private val torch = FakeTorch(maximumStrengthLevel = 45)

    @Test
    fun `last used brightness uses the last level`() {
        val settings = FakeFlashlightSettings(startBrightness = StartBrightness.LAST_USED)

        assertEquals(12, settings.startBrightnessLevel(torch, lastBrightnessLevel = 12))
    }

    @Test
    fun `last used brightness falls back to full without a last level`() {
        val settings = FakeFlashlightSettings(startBrightness = StartBrightness.LAST_USED)

        assertEquals(45, settings.startBrightnessLevel(torch, lastBrightnessLevel = null))
    }

    @Test
    fun `full brightness ignores the last level`() {
        val settings = FakeFlashlightSettings(startBrightness = StartBrightness.FULL)

        assertEquals(45, settings.startBrightnessLevel(torch, lastBrightnessLevel = 12))
    }

    @Test
    fun `fixed brightness uses the chosen level, defaulting to half`() {
        val settings = FakeFlashlightSettings(startBrightness = StartBrightness.FIXED)
        assertEquals(23, settings.startBrightnessLevel(torch, lastBrightnessLevel = 12))

        settings.fixedBrightnessLevel = 5
        assertEquals(5, settings.startBrightnessLevel(torch, lastBrightnessLevel = 12))

        settings.fixedBrightnessLevel = 99
        assertEquals(45, settings.startBrightnessLevel(torch, lastBrightnessLevel = 12))
    }

    @Test
    fun `the lock state picks the matching open setting`() {
        val settings = FakeFlashlightSettings(opensControlsWhenUnlocked = false, opensControlsWhenLocked = true)

        assertTrue(settings.opensControls(isLocked = true))
        assertFalse(settings.opensControls(isLocked = false))
    }
}
