package com.emil.flashlight.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.emil.flashlight.R
import com.emil.flashlight.StartBrightness
import com.emil.flashlight.ui.theme.FlashlightTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val unlockedLabel = targetContext.getString(R.string.settings_open_when_unlocked)
    private val lockedLabel = targetContext.getString(R.string.settings_open_when_locked)

    private val defaultState = SettingsUiState(
        opensControlsWhenUnlocked = true,
        opensControlsWhenLocked = true,
        startBrightness = StartBrightness.LAST_USED,
        fixedBrightnessLevel = 23,
        maximumBrightnessLevel = 45,
        turnsOffAutomatically = false,
        turnsOnWhenAppOpens = false,
        turnsOffWhenAppLeaves = false,
    )

    private fun showScreen(
        uiState: SettingsUiState,
        onOpensControlsWhenUnlockedChanged: (Boolean) -> Unit = {},
        onOpensControlsWhenLockedChanged: (Boolean) -> Unit = {},
        onTurnsOffAutomaticallyChanged: (Boolean) -> Unit = {},
        onPrivacyPolicyClicked: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            FlashlightTheme {
                SettingsScreen(
                    uiState = uiState,
                    onBackClicked = {},
                    onStartBrightnessChanged = {},
                    onFixedBrightnessLevelChanged = {},
                    onTurnsOffAutomaticallyChanged = onTurnsOffAutomaticallyChanged,
                    onTurnsOnWhenAppOpensChanged = {},
                    onTurnsOffWhenAppLeavesChanged = {},
                    onOpensControlsWhenUnlockedChanged = onOpensControlsWhenUnlockedChanged,
                    onOpensControlsWhenLockedChanged = onOpensControlsWhenLockedChanged,
                    onPrivacyPolicyClicked = onPrivacyPolicyClicked,
                )
            }
        }
    }

    @Test
    fun switchesReflectTheState() {
        showScreen(defaultState.copy(opensControlsWhenLocked = false))

        composeTestRule.onNodeWithText(unlockedLabel).assertIsOn()
        composeTestRule.onNodeWithText(lockedLabel).assertIsOff()
    }

    @Test
    fun tappingAnItemTogglesItsSetting() {
        val unlockedChanges = mutableListOf<Boolean>()
        val lockedChanges = mutableListOf<Boolean>()
        showScreen(
            defaultState.copy(opensControlsWhenLocked = false),
            onOpensControlsWhenUnlockedChanged = { unlockedChanges += it },
            onOpensControlsWhenLockedChanged = { lockedChanges += it },
        )

        composeTestRule.onNodeWithText(unlockedLabel).performClick()
        composeTestRule.onNodeWithText(lockedLabel).performClick()

        assertEquals(listOf(false), unlockedChanges)
        assertEquals(listOf(true), lockedChanges)
    }

    @Test
    fun privacyPolicyButtonCallsBack() {
        var privacyClicks = 0
        showScreen(
            defaultState,
            onPrivacyPolicyClicked = { privacyClicks++ },
        )

        composeTestRule.onNodeWithText(targetContext.getString(R.string.privacy)).performClick()

        assertEquals(1, privacyClicks)
    }

    @Test
    fun tappingAutoOffTogglesIt() {
        val changes = mutableListOf<Boolean>()
        showScreen(defaultState, onTurnsOffAutomaticallyChanged = { changes += it })

        composeTestRule.onNodeWithText(targetContext.getString(R.string.settings_auto_off)).performClick()

        assertEquals(listOf(true), changes)
    }

    @Test
    fun fixedBrightnessSliderIsShownOnlyForFixedLevel() {
        val sliderLabel = targetContext.getString(R.string.settings_fixed_brightness)
        var state by mutableStateOf(defaultState)
        composeTestRule.setContent {
            FlashlightTheme {
                SettingsScreen(
                    uiState = state, onBackClicked = {}, onStartBrightnessChanged = {},
                    onFixedBrightnessLevelChanged = {}, onTurnsOffAutomaticallyChanged = {},
                    onTurnsOnWhenAppOpensChanged = {}, onTurnsOffWhenAppLeavesChanged = {},
                    onOpensControlsWhenUnlockedChanged = {}, onOpensControlsWhenLockedChanged = {},
                    onPrivacyPolicyClicked = {},
                )
            }
        }
        composeTestRule.onNodeWithContentDescription(sliderLabel).assertDoesNotExist()

        state = defaultState.copy(startBrightness = StartBrightness.FIXED)
        composeTestRule.onNodeWithContentDescription(sliderLabel).assertExists()
    }
}
