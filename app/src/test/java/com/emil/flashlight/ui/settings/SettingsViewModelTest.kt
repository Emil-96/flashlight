package com.emil.flashlight.ui.settings

import com.emil.flashlight.FakeFlashlightSettings
import com.emil.flashlight.StartBrightness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsViewModelTest {

    private fun createViewModel(settings: FakeFlashlightSettings = FakeFlashlightSettings()) =
        SettingsViewModel(settings, maximumBrightnessLevel = 45)

    @Test
    fun `initial state reflects the saved settings`() {
        val viewModel = createViewModel(
            FakeFlashlightSettings(
                opensControlsWhenLocked = false,
                startBrightness = StartBrightness.FIXED,
                fixedBrightnessLevel = 9,
                turnsOffAutomatically = true,
            ),
        )

        val state = viewModel.uiState.value
        assertTrue(state.opensControlsWhenUnlocked)
        assertFalse(state.opensControlsWhenLocked)
        assertEquals(StartBrightness.FIXED, state.startBrightness)
        assertEquals(9, state.fixedBrightnessLevel)
        assertTrue(state.turnsOffAutomatically)
    }

    @Test
    fun `changes are saved and shown`() {
        val settings = FakeFlashlightSettings()
        val viewModel = createViewModel(settings)

        viewModel.onOpensControlsWhenUnlockedChanged(false)
        viewModel.onOpensControlsWhenLockedChanged(false)
        viewModel.onStartBrightnessChanged(StartBrightness.FULL)
        viewModel.onTurnsOffAutomaticallyChanged(true)
        viewModel.onTurnsOnWhenAppOpensChanged(true)
        viewModel.onTurnsOffWhenAppLeavesChanged(true)

        assertEquals(
            FakeFlashlightSettings(
                opensControlsWhenUnlocked = false,
                opensControlsWhenLocked = false,
                startBrightness = StartBrightness.FULL,
                turnsOffAutomatically = true,
                turnsOnWhenAppOpens = true,
                turnsOffWhenAppLeaves = true,
            ).toString(),
            settings.toString(),
        )
        val state = viewModel.uiState.value
        assertFalse(state.opensControlsWhenUnlocked)
        assertFalse(state.opensControlsWhenLocked)
        assertEquals(StartBrightness.FULL, state.startBrightness)
        assertTrue(state.turnsOffAutomatically)
        assertTrue(state.turnsOnWhenAppOpens)
        assertTrue(state.turnsOffWhenAppLeaves)
    }

    @Test
    fun `fixed brightness defaults to half and is kept in range`() {
        val settings = FakeFlashlightSettings()
        val viewModel = createViewModel(settings)
        assertEquals(23, viewModel.uiState.value.fixedBrightnessLevel)

        viewModel.onFixedBrightnessLevelChanged(80)
        assertEquals(45, settings.fixedBrightnessLevel)

        viewModel.onFixedBrightnessLevelChanged(0)
        assertEquals(1, settings.fixedBrightnessLevel)
    }
}
