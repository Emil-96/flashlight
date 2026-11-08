package com.emil.flashlight.ui

import com.emil.flashlight.FakeAssistantRoleStatus
import com.emil.flashlight.FakeBrightnessLevelStorage
import com.emil.flashlight.FakeFlashlightSettings
import com.emil.flashlight.FakePowerButtonCardStatus
import com.emil.flashlight.FakeQuickSettingsTileStatus
import com.emil.flashlight.StartBrightness
import com.emil.flashlight.torch.FakeTorch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FlashlightViewModelTest {

    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        torch: FakeTorch = FakeTorch(),
        tileStatus: FakeQuickSettingsTileStatus = FakeQuickSettingsTileStatus(),
        brightnessLevelStorage: FakeBrightnessLevelStorage = FakeBrightnessLevelStorage(),
        assistantRoleStatus: FakeAssistantRoleStatus = FakeAssistantRoleStatus(),
        powerButtonCardStatus: FakePowerButtonCardStatus = FakePowerButtonCardStatus(),
        settings: FakeFlashlightSettings = FakeFlashlightSettings(),
    ) = FlashlightViewModel(torch, tileStatus, brightnessLevelStorage, assistantRoleStatus, powerButtonCardStatus, settings)

    /** The view model only listens to the torch while its state is collected, like on screen. */
    private fun TestScope.collectUiState(viewModel: FlashlightViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    @Test
    fun `initial state reflects the torch`() {
        val viewModel = createViewModel(torch = FakeTorch(strengthLevelReportedByCamera = 30))

        val state = viewModel.uiState.value
        assertTrue(state.isTorchPresent)
        assertTrue(state.areControlsEnabled)
        assertFalse(state.isTorchOn)
        assertEquals(30, state.brightnessLevel)
        assertEquals(45, state.maximumBrightnessLevel)
    }

    @Test
    fun `controls are disabled without a flash`() {
        val viewModel = createViewModel(torch = FakeTorch(isPresent = false))

        assertFalse(viewModel.uiState.value.areControlsEnabled)
    }

    @Test
    fun `toggling on uses the last known brightness level`() = runTest {
        val torch = FakeTorch()
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)

        torch.reportStrengthLevelChanged(12)
        viewModel.onTorchToggled(isOn = true)

        assertEquals(listOf(12), torch.turnOnRequests)
        assertTrue(viewModel.uiState.value.isTorchOn)
    }

    @Test
    fun `toggling off turns the torch off`() = runTest {
        val torch = FakeTorch()
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)
        torch.reportTorchModeChanged(isOn = true)

        viewModel.onTorchToggled(isOn = false)

        assertEquals(1, torch.turnOffRequestCount)
        assertFalse(viewModel.uiState.value.isTorchOn)
    }

    @Test
    fun `brightness level 0 turns the torch off`() = runTest {
        val torch = FakeTorch()
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)

        viewModel.onBrightnessChanged(0)

        assertEquals(1, torch.turnOffRequestCount)
        assertTrue(torch.turnOnRequests.isEmpty())
    }

    @Test
    fun `other brightness levels turn the torch on at that level`() = runTest {
        val torch = FakeTorch()
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)

        viewModel.onBrightnessChanged(7)

        assertEquals(listOf(7), torch.turnOnRequests)
        assertTrue(viewModel.uiState.value.isTorchOn)
        assertEquals(7, viewModel.uiState.value.brightnessLevel)
    }

    @Test
    fun `failed switching leaves the state unchanged`() = runTest {
        val torch = FakeTorch(isSwitchingSuccessful = false)
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)
        val stateBefore = viewModel.uiState.value

        viewModel.onTorchToggled(isOn = true)

        assertEquals(stateBefore, viewModel.uiState.value)
    }

    @Test
    fun `unavailable torch disables the controls until it changes again`() = runTest {
        val torch = FakeTorch()
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)

        torch.reportTorchUnavailable()
        assertFalse(viewModel.uiState.value.areControlsEnabled)

        torch.reportTorchModeChanged(isOn = false)
        assertTrue(viewModel.uiState.value.areControlsEnabled)
    }

    @Test
    fun `brightness changed outside the app is shown`() = runTest {
        val torch = FakeTorch()
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)

        torch.reportStrengthLevelChanged(40)

        assertEquals(40, viewModel.uiState.value.brightnessLevel)
    }

    @Test
    fun `turning on outside the app reads the current brightness level`() = runTest {
        val torch = FakeTorch(strengthLevelReportedByCamera = 30)
        val viewModel = createViewModel(torch = torch)
        collectUiState(viewModel)

        torch.strengthLevelReportedByCamera = 18
        torch.reportTorchModeChanged(isOn = true)

        assertEquals(18, viewModel.uiState.value.brightnessLevel)
    }

    @Test
    fun `initial state reflects whether the tile is added`() {
        val viewModel = createViewModel(tileStatus = FakeQuickSettingsTileStatus(isTileAdded = true))

        assertTrue(viewModel.uiState.value.isQuickSettingsTileAdded)
    }

    @Test
    fun `adding or removing the tile is shown`() = runTest {
        val tileStatus = FakeQuickSettingsTileStatus(isTileAdded = false)
        val viewModel = createViewModel(tileStatus = tileStatus)
        collectUiState(viewModel)

        tileStatus.setTileAdded(true)
        assertTrue(viewModel.uiState.value.isQuickSettingsTileAdded)

        tileStatus.setTileAdded(false)
        assertFalse(viewModel.uiState.value.isQuickSettingsTileAdded)
    }

    @Test
    fun `tile added through the system dialog is recorded`() = runTest {
        val tileStatus = FakeQuickSettingsTileStatus(isTileAdded = false)
        val viewModel = createViewModel(tileStatus = tileStatus)
        collectUiState(viewModel)

        viewModel.onQuickSettingsTileAdded()

        assertTrue(tileStatus.isTileAdded())
        assertTrue(viewModel.uiState.value.isQuickSettingsTileAdded)
    }

    @Test
    fun `power button card is shown while the app isn't the assistant`() {
        val viewModel = createViewModel(assistantRoleStatus = FakeAssistantRoleStatus(isHeld = false))

        assertTrue(viewModel.uiState.value.showsPowerButtonCard)
    }

    @Test
    fun `power button card is hidden while the app is the assistant`() {
        val viewModel = createViewModel(assistantRoleStatus = FakeAssistantRoleStatus(isHeld = true))

        assertFalse(viewModel.uiState.value.showsPowerButtonCard)
    }

    @Test
    fun `power button card is hidden when the device has no assistant setting`() {
        val viewModel = createViewModel(assistantRoleStatus = FakeAssistantRoleStatus(isRoleAvailable = false))

        assertFalse(viewModel.uiState.value.showsPowerButtonCard)
    }

    @Test
    fun `assistant changed in the settings is shown when the screen resumes`() = runTest {
        val assistantRoleStatus = FakeAssistantRoleStatus(isHeld = false)
        val viewModel = createViewModel(assistantRoleStatus = assistantRoleStatus)
        collectUiState(viewModel)

        assistantRoleStatus.isHeld = true
        viewModel.onScreenResumed()
        assertFalse(viewModel.uiState.value.showsPowerButtonCard)

        assistantRoleStatus.isHeld = false
        viewModel.onScreenResumed()
        assertTrue(viewModel.uiState.value.showsPowerButtonCard)
    }

    @Test
    fun `dismissed power button card is hidden and stays hidden after a restart`() = runTest {
        val powerButtonCardStatus = FakePowerButtonCardStatus()
        val viewModel = createViewModel(powerButtonCardStatus = powerButtonCardStatus)
        collectUiState(viewModel)

        viewModel.onPowerButtonCardDismissed()

        assertFalse(viewModel.uiState.value.showsPowerButtonCard)
        assertFalse(createViewModel(powerButtonCardStatus = powerButtonCardStatus).uiState.value.showsPowerButtonCard)
    }

    @Test
    fun `saved brightness level is used after a restart`() {
        val viewModel = createViewModel(
            torch = FakeTorch(strengthLevelReportedByCamera = 45),
            brightnessLevelStorage = FakeBrightnessLevelStorage(savedBrightnessLevel = 12),
        )

        assertEquals(12, viewModel.uiState.value.brightnessLevel)
    }

    @Test
    fun `turning on after a restart uses the saved brightness level`() = runTest {
        val torch = FakeTorch(strengthLevelReportedByCamera = 45)
        val viewModel = createViewModel(
            torch = torch,
            brightnessLevelStorage = FakeBrightnessLevelStorage(savedBrightnessLevel = 12),
        )
        collectUiState(viewModel)

        viewModel.onTorchToggled(isOn = true)

        assertEquals(listOf(12), torch.turnOnRequests)
    }

    @Test
    fun `brightness changes are saved`() = runTest {
        val torch = FakeTorch()
        val brightnessLevelStorage = FakeBrightnessLevelStorage()
        val viewModel = createViewModel(torch = torch, brightnessLevelStorage = brightnessLevelStorage)
        collectUiState(viewModel)

        viewModel.onBrightnessChanged(7)
        assertEquals(7, brightnessLevelStorage.savedBrightnessLevel)

        torch.reportStrengthLevelChanged(33)
        assertEquals(33, brightnessLevelStorage.savedBrightnessLevel)
    }

    @Test
    fun `brightness saved by the tile is used when the app returns`() = runTest {
        val brightnessLevelStorage = FakeBrightnessLevelStorage(savedBrightnessLevel = 20)
        val viewModel = createViewModel(brightnessLevelStorage = brightnessLevelStorage)
        val collection = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        collection.cancel()
        advanceTimeBy(6_000)

        brightnessLevelStorage.savedBrightnessLevel = 9
        collectUiState(viewModel)

        assertEquals(9, viewModel.uiState.value.brightnessLevel)
    }

    @Test
    fun `full start brightness is shown and used while the torch is off`() = runTest {
        val torch = FakeTorch()
        val viewModel = createViewModel(
            torch = torch,
            brightnessLevelStorage = FakeBrightnessLevelStorage(savedBrightnessLevel = 12),
            settings = FakeFlashlightSettings(startBrightness = StartBrightness.FULL),
        )
        collectUiState(viewModel)
        assertEquals(45, viewModel.uiState.value.brightnessLevel)

        viewModel.onTorchToggled(isOn = true)

        assertEquals(listOf(45), torch.turnOnRequests)
    }

    @Test
    fun `turning off returns the slider to the start brightness but keeps the last level saved`() = runTest {
        val torch = FakeTorch()
        val brightnessLevelStorage = FakeBrightnessLevelStorage()
        val viewModel = createViewModel(
            torch = torch,
            brightnessLevelStorage = brightnessLevelStorage,
            settings = FakeFlashlightSettings(startBrightness = StartBrightness.FIXED, fixedBrightnessLevel = 20),
        )
        collectUiState(viewModel)

        viewModel.onBrightnessChanged(7)
        assertEquals(7, viewModel.uiState.value.brightnessLevel)
        viewModel.onTorchToggled(isOn = false)

        assertEquals(20, viewModel.uiState.value.brightnessLevel)
        assertEquals(7, brightnessLevelStorage.savedBrightnessLevel)
    }

    @Test
    fun `changed start brightness is shown when the screen resumes`() = runTest {
        val settings = FakeFlashlightSettings()
        val viewModel = createViewModel(
            brightnessLevelStorage = FakeBrightnessLevelStorage(savedBrightnessLevel = 12),
            settings = settings,
        )
        collectUiState(viewModel)

        settings.startBrightness = StartBrightness.FULL
        viewModel.onScreenResumed()

        assertEquals(45, viewModel.uiState.value.brightnessLevel)
    }
}
