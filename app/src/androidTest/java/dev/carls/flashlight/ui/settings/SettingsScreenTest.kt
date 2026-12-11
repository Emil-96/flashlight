package dev.carls.flashlight.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.carls.flashlight.R
import dev.carls.flashlight.StartBrightness
import dev.carls.flashlight.ui.theme.FlashlightTheme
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
        isQuickSettingsTileAdded = false,
        isAssistantRoleAvailable = true,
        isAssistantRoleHeld = true,
    )

    private fun showScreen(
        uiState: SettingsUiState,
        onOpensControlsWhenUnlockedChanged: (Boolean) -> Unit = {},
        onOpensControlsWhenLockedChanged: (Boolean) -> Unit = {},
        onTurnsOffAutomaticallyChanged: (Boolean) -> Unit = {},
        onPowerButtonSetupClicked: () -> Unit = {},
        onAddTileClicked: () -> Unit = {},
        onAboutLinkClicked: (AboutLink) -> Unit = {},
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
                    onPowerButtonSetupClicked = onPowerButtonSetupClicked,
                    onAddTileClicked = onAddTileClicked,
                    appVersion = "1.0",
                    onAboutLinkClicked = onAboutLinkClicked,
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
    fun aboutItemsCallBackWithTheirLink() {
        val clicks = mutableListOf<AboutLink>()
        showScreen(defaultState, onAboutLinkClicked = { clicks += it })

        listOf(R.string.about_contact, R.string.about_source_code, R.string.privacy, R.string.about_website)
            .forEach { composeTestRule.onNodeWithText(targetContext.getString(it)).performScrollTo().performClick() }

        assertEquals(AboutLink.entries, clicks)
    }

    @Test
    fun showsTheAppVersion() {
        showScreen(defaultState)

        composeTestRule.onNodeWithText("1.0").performScrollTo().assertExists()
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
                    onPowerButtonSetupClicked = {}, onAddTileClicked = {},
                    appVersion = "1.0", onAboutLinkClicked = {},
                )
            }
        }
        composeTestRule.onNodeWithContentDescription(sliderLabel).assertDoesNotExist()

        state = defaultState.copy(startBrightness = StartBrightness.FIXED)
        composeTestRule.onNodeWithContentDescription(sliderLabel).assertExists()
    }

    @Test
    fun addTileCardIsShownWhileTheTileIsNotAddedAndCallsBack() {
        var addTileClicks = 0
        showScreen(defaultState, onAddTileClicked = { addTileClicks++ })

        composeTestRule.onNodeWithText(targetContext.getString(R.string.msg_title)).performScrollTo().performClick()

        assertEquals(1, addTileClicks)
    }

    @Test
    fun addTileCardIsHiddenOnceTheTileIsAdded() {
        showScreen(defaultState.copy(isQuickSettingsTileAdded = true))

        composeTestRule.onNodeWithText(targetContext.getString(R.string.msg_title)).assertDoesNotExist()
    }

    @Test
    fun powerButtonSetupIsShownWhileTheAppIsNotTheAssistantAndCallsBack() {
        var setupClicks = 0
        showScreen(defaultState.copy(isAssistantRoleHeld = false), onPowerButtonSetupClicked = { setupClicks++ })

        composeTestRule.onNodeWithText(targetContext.getString(R.string.power_button_title)).performScrollTo().performClick()

        assertEquals(1, setupClicks)
    }

    @Test
    fun powerButtonSetupIsHiddenOnceTheAppIsTheAssistant() {
        showScreen(defaultState)

        composeTestRule.onNodeWithText(targetContext.getString(R.string.power_button_title)).assertDoesNotExist()
    }

    @Test
    fun assistantOptionsAreDisabledWhileTheAppIsNotTheAssistant() {
        showScreen(defaultState.copy(isAssistantRoleHeld = false))

        composeTestRule.onNodeWithText(unlockedLabel).performScrollTo().assertIsNotEnabled()
        composeTestRule.onNodeWithText(lockedLabel).performScrollTo().assertIsNotEnabled()
    }
}
