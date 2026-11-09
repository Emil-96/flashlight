package com.emil.flashlight.ui

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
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
    private val torchSwitchLabel = targetContext.getString(R.string.title)
    private val settingsCardTitle = targetContext.getString(R.string.settings_card_title)

    private val torchOffState = FlashlightUiState(
        isTorchPresent = true,
        isTorchAvailable = true,
        isTorchOn = false,
        brightnessLevel = 30,
        maximumBrightnessLevel = 45,
        isSettingsCardDismissed = false,
    )

    private fun showScreen(
        uiState: FlashlightUiState,
        onTorchToggled: (isOn: Boolean) -> Unit = {},
        onSettingsCardDismissed: () -> Unit = {},
        onSettingsClicked: () -> Unit = {},
        showsSettingsButton: Boolean = true,
    ) {
        composeTestRule.setContent {
            FlashlightTheme {
                FlashlightScreen(
                    uiState = uiState,
                    showsSettingsButton = showsSettingsButton,
                    onTorchToggled = onTorchToggled,
                    onBrightnessChanged = { _, _ -> },
                    onSettingsCardDismissed = onSettingsCardDismissed,
                    onSettingsClicked = onSettingsClicked,
                )
            }
        }
    }

    @Test
    fun tappingTheSwitchTurnsTheTorchOn() {
        val toggleRequests = mutableListOf<Boolean>()
        showScreen(torchOffState, onTorchToggled = { toggleRequests += it })

        composeTestRule.onNodeWithContentDescription(torchSwitchLabel).assertIsOff().performClick()

        assertEquals(listOf(true), toggleRequests)
    }

    @Test
    fun tappingTheSwitchTurnsTheTorchOff() {
        val toggleRequests = mutableListOf<Boolean>()
        showScreen(torchOffState.copy(isTorchOn = true), onTorchToggled = { toggleRequests += it })

        composeTestRule.onNodeWithContentDescription(torchSwitchLabel).assertIsOn().performClick()

        assertEquals(listOf(false), toggleRequests)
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

        composeTestRule.onNodeWithContentDescription(torchSwitchLabel).assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription(brightnessLabel).assertIsNotEnabled()
    }

    @Test
    fun settingsCardIsShownUntilDismissed() {
        showScreen(torchOffState)

        composeTestRule.onNodeWithText(settingsCardTitle).assertExists()
    }

    @Test
    fun settingsCardIsHiddenOnceDismissed() {
        showScreen(torchOffState.copy(isSettingsCardDismissed = true))

        composeTestRule.onNodeWithText(settingsCardTitle).assertDoesNotExist()
    }

    @Test
    fun settingsCardIsHiddenWhileLocked() {
        showScreen(torchOffState, showsSettingsButton = false)

        composeTestRule.onNodeWithText(settingsCardTitle).assertDoesNotExist()
    }

    @Test
    fun settingsCardButtonsCallBack() {
        var settingsClicks = 0
        var dismissClicks = 0
        showScreen(
            torchOffState,
            onSettingsClicked = { settingsClicks++ },
            onSettingsCardDismissed = { dismissClicks++ },
        )

        composeTestRule.onNodeWithText(targetContext.getString(R.string.settings_card_open)).performClick()
        composeTestRule.onNodeWithText(targetContext.getString(R.string.settings_card_dismiss)).performClick()

        assertEquals(1, settingsClicks)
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
