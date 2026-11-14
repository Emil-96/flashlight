package dev.carls.flashlight.ui.settings

import dev.carls.flashlight.FakeAssistantRoleStatus
import dev.carls.flashlight.FakeFlashlightSettings
import dev.carls.flashlight.FakeQuickSettingsTileStatus
import dev.carls.flashlight.StartBrightness
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        settings: FakeFlashlightSettings = FakeFlashlightSettings(),
        tileStatus: FakeQuickSettingsTileStatus = FakeQuickSettingsTileStatus(),
        assistantRoleStatus: FakeAssistantRoleStatus = FakeAssistantRoleStatus(),
    ) = SettingsViewModel(settings, maximumBrightnessLevel = 45, tileStatus, assistantRoleStatus)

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

    @Test
    fun `initial state reflects whether the tile is added`() {
        val viewModel = createViewModel(tileStatus = FakeQuickSettingsTileStatus(isTileAdded = true))

        assertTrue(viewModel.uiState.value.isQuickSettingsTileAdded)
    }

    @Test
    fun `adding or removing the tile is shown`() {
        val tileStatus = FakeQuickSettingsTileStatus(isTileAdded = false)
        val viewModel = createViewModel(tileStatus = tileStatus)

        tileStatus.setTileAdded(true)
        assertTrue(viewModel.uiState.value.isQuickSettingsTileAdded)

        tileStatus.setTileAdded(false)
        assertFalse(viewModel.uiState.value.isQuickSettingsTileAdded)
    }

    @Test
    fun `tile added through the system dialog is recorded`() {
        val tileStatus = FakeQuickSettingsTileStatus(isTileAdded = false)
        val viewModel = createViewModel(tileStatus = tileStatus)

        viewModel.onQuickSettingsTileAdded()

        assertTrue(tileStatus.isTileAdded())
        assertTrue(viewModel.uiState.value.isQuickSettingsTileAdded)
    }

    @Test
    fun `power button setup is shown while the app isn't the assistant`() {
        val viewModel = createViewModel(assistantRoleStatus = FakeAssistantRoleStatus(isHeld = false))

        assertTrue(viewModel.uiState.value.showsPowerButtonSetup)
    }

    @Test
    fun `power button setup is hidden while the app is the assistant`() {
        val viewModel = createViewModel(assistantRoleStatus = FakeAssistantRoleStatus(isHeld = true))

        assertFalse(viewModel.uiState.value.showsPowerButtonSetup)
    }

    @Test
    fun `power button setup is hidden when the device has no assistant setting`() {
        val viewModel = createViewModel(assistantRoleStatus = FakeAssistantRoleStatus(isRoleAvailable = false))

        assertFalse(viewModel.uiState.value.showsPowerButtonSetup)
    }

    @Test
    fun `assistant changed in the system settings is shown when the screen resumes`() {
        val assistantRoleStatus = FakeAssistantRoleStatus(isHeld = false)
        val viewModel = createViewModel(assistantRoleStatus = assistantRoleStatus)

        assistantRoleStatus.isHeld = true
        viewModel.onScreenResumed()
        assertFalse(viewModel.uiState.value.showsPowerButtonSetup)

        assistantRoleStatus.isHeld = false
        viewModel.onScreenResumed()
        assertTrue(viewModel.uiState.value.showsPowerButtonSetup)
    }
}
