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

    private val torchOffState = FlashlightUiState(
        isTorchPresent = true,
        isTorchAvailable = true,
        isTorchOn = false,
        brightnessLevel = 30,
        maximumBrightnessLevel = 45,
        isQuickSettingsTileAdded = false,
    )

    private fun showScreen(
        uiState: FlashlightUiState,
        onTorchToggled: (isOn: Boolean) -> Unit = {},
    ) {
        composeTestRule.setContent {
            FlashlightTheme {
                FlashlightScreen(
                    uiState = uiState,
                    onTorchToggled = onTorchToggled,
                    onBrightnessChanged = {},
                    onAddTileClicked = {},
                    onPrivacyPolicyClicked = {},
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
}
