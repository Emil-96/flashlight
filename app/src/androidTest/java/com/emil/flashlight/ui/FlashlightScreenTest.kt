package com.emil.flashlight.ui

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.emil.flashlight.R
import com.emil.flashlight.ui.theme.FlashlightTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlashlightScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val brightnessLabel = targetContext.getString(R.string.brightness)
    private val addTileCardTitle = targetContext.getString(R.string.msg_title)
    private val powerButtonCardTitle = targetContext.getString(R.string.power_button_title)

    private val torchOffState = FlashlightUiState(
        isTorchPresent = true,
        isTorchAvailable = true,
        isTorchOn = false,
        brightnessLevel = 30,
        maximumBrightnessLevel = 45,
        isQuickSettingsTileAdded = false,
        isAssistantRoleAvailable = true,
        isAssistantRoleHeld = false,
        isPowerButtonCardDismissed = false,
    )

    private fun showScreen(
        uiState: FlashlightUiState,
        onTorchToggled: (isOn: Boolean) -> Unit = {},
        onPowerButtonSetupClicked: () -> Unit = {},
        onPowerButtonCardDismissed: () -> Unit = {},
        onSettingsClicked: () -> Unit = {},
        showsSettingsButton: Boolean = true,
    ) {
        composeTestRule.setContent {
            FlashlightTheme {
                FlashlightScreen(
                    uiState = uiState,
                    showsSettingsButton = showsSettingsButton,
                    onTorchToggled = onTorchToggled,
                    onBrightnessChanged = {},
                    onAddTileClicked = {},
                    onPowerButtonSetupClicked = onPowerButtonSetupClicked,
                    onPowerButtonCardDismissed = onPowerButtonCardDismissed,
                    onSettingsClicked = onSettingsClicked,
                )
            }
        }
    }

    @Test
    fun tappingTheSwitchRowTurnsTheTorchOn() {
        val toggleRequests = mutableListOf<Boolean>()
        showScreen(torchOffState, onTorchToggled = { toggleRequests += it })

        composeTestRule.onNode(isToggleable()).assertIsOff().performClick()

        assertEquals(listOf(true), toggleRequests)
    }

    @Test
    fun brightnessSliderIsShownWhenBrightnessCanBeAdjusted() {
        showScreen(torchOffState)

        composeTestRule.onNodeWithContentDescription(brightnessLabel).assertExists()
    }

    @Test
    fun brightnessSliderIsHiddenWhenBrightnessCannotBeAdjusted() {
        showScreen(torchOffState.copy(maximumBrightnessLevel = 1, brightnessLevel = 1))

        composeTestRule.onNodeWithContentDescription(brightnessLabel).assertDoesNotExist()
    }

    @Test
    fun controlsAreDisabledWhenTheTorchIsUnavailable() {
        showScreen(torchOffState.copy(isTorchAvailable = false))

        composeTestRule.onNode(isToggleable()).assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription(brightnessLabel).assertIsNotEnabled()
    }

    @Test
    fun addTileCardIsShownWhileTheTileIsNotAdded() {
        showScreen(torchOffState.copy(isQuickSettingsTileAdded = false))

        composeTestRule.onNodeWithText(addTileCardTitle).assertExists()
    }

    @Test
    fun addTileCardIsHiddenOnceTheTileIsAdded() {
        showScreen(torchOffState.copy(isQuickSettingsTileAdded = true))

        composeTestRule.onNodeWithText(addTileCardTitle).assertDoesNotExist()
    }

    @Test
    fun powerButtonCardIsShownWhileTheAppIsNotTheAssistant() {
        showScreen(torchOffState)

        composeTestRule.onNodeWithText(powerButtonCardTitle).assertExists()
    }

    @Test
    fun powerButtonCardIsHiddenOnceTheAppIsTheAssistant() {
        showScreen(torchOffState.copy(isAssistantRoleHeld = true))

        composeTestRule.onNodeWithText(powerButtonCardTitle).assertDoesNotExist()
    }

    @Test
    fun powerButtonCardIsHiddenOnceDismissed() {
        showScreen(torchOffState.copy(isPowerButtonCardDismissed = true))

        composeTestRule.onNodeWithText(powerButtonCardTitle).assertDoesNotExist()
    }

    @Test
    fun powerButtonCardButtonsCallBack() {
        var setupClicks = 0
        var dismissClicks = 0
        showScreen(
            torchOffState,
            onPowerButtonSetupClicked = { setupClicks++ },
            onPowerButtonCardDismissed = { dismissClicks++ },
        )

        composeTestRule.onNodeWithText(targetContext.getString(R.string.power_button_open_settings)).performClick()
        composeTestRule.onNodeWithText(targetContext.getString(R.string.power_button_dismiss)).performClick()

        assertEquals(1, setupClicks)
        assertEquals(1, dismissClicks)
    }

    @Test
    fun settingsButtonCallsBack() {
        var settingsClicks = 0
        showScreen(torchOffState, onSettingsClicked = { settingsClicks++ })

        composeTestRule.onNodeWithContentDescription(targetContext.getString(R.string.settings)).performClick()

        assertEquals(1, settingsClicks)
    }

    @Test
    fun settingsButtonIsHiddenWhileLocked() {
        showScreen(torchOffState, showsSettingsButton = false)

        composeTestRule.onNodeWithContentDescription(targetContext.getString(R.string.settings)).assertDoesNotExist()
    }
}
