package dev.carls.flashlight.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.carls.flashlight.BrightnessLevelStorage
import dev.carls.flashlight.FlashlightSettings
import dev.carls.flashlight.SettingsCardStatus
import dev.carls.flashlight.SharedPreferencesBrightnessLevelStorage
import dev.carls.flashlight.SharedPreferencesFlashlightSettings
import dev.carls.flashlight.SharedPreferencesSettingsCardStatus
import dev.carls.flashlight.createTorch
import dev.carls.flashlight.startBrightnessLevel
import dev.carls.flashlight.torch.Torch
import dev.carls.flashlight.torch.TorchEvent
import dev.carls.flashlight.torch.clampToValidStrengthLevel
import dev.carls.flashlight.torch.events
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn

class FlashlightViewModel(
    private val torch: Torch,
    private val brightnessLevelStorage: BrightnessLevelStorage,
    private val settingsCardStatus: SettingsCardStatus,
    private val settings: FlashlightSettings,
) : ViewModel() {

    private val isSettingsCardDismissed = MutableStateFlow(settingsCardStatus.isDismissed())

    // Bumped when the settings may have changed, to show the new brightness to turn on at
    private val settingsChanges = MutableStateFlow(0)

    /**
     * Set when sliding to 0 turns the torch off: the level the slide started at, to keep as the
     * last used one instead of the low levels passed on the way down. Applied by the off event.
     */
    private var levelToKeepWhenTurnedOff: Int? = null

    /**
     * Kept across subscriptions, so the brightness to turn on with survives the app going to the
     * background. Its brightness is the last level used; [uiState] shows the start brightness
     * from the settings instead while the torch is off.
     */
    private var lastKnownState = FlashlightUiState(
        isTorchPresent = torch.isPresent,
        isTorchAvailable = torch.isPresent,
        isTorchOn = false,
        brightnessLevel = torch.clampToValidStrengthLevel(
            brightnessLevelStorage.loadBrightnessLevel() ?: torch.currentStrengthLevel() ?: 0,
        ),
        maximumBrightnessLevel = torch.maximumStrengthLevel,
        isSettingsCardDismissed = isSettingsCardDismissed.value,
    )

    /**
     * Listens to the torch only while collected, and for 5 seconds after,
     * to survive rotation.
     */
    val uiState: StateFlow<FlashlightUiState> = combine(
        flow { emitAll(torch.events().scan(stateWithSavedBrightnessLevel(), ::applyEvent)) }
            .onEach { state ->
                lastKnownState = state
                if (state.isTorchOn) brightnessLevelStorage.saveBrightnessLevel(state.brightnessLevel)
            },
        isSettingsCardDismissed,
        settingsChanges,
    ) { torchState, isCardDismissed, _ ->
        withStartBrightness(torchState).copy(isSettingsCardDismissed = isCardDismissed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), withStartBrightness(lastKnownState))

    fun onTorchToggled(isOn: Boolean) {
        levelToKeepWhenTurnedOff = null
        // The new state arrives as a torch event; if switching fails, nothing changes
        if (isOn) torch.turnOn(uiState.value.brightnessLevel) else torch.turnOff()
    }

    /**
     * Level 0 turns the torch off; any other level turns it on at that brightness.
     * [levelBeforeSliding] is the level the torch was lit at when the slide started, if it was lit.
     */
    fun onBrightnessChanged(brightnessLevel: Int, levelBeforeSliding: Int? = null) {
        if (brightnessLevel == 0) {
            levelToKeepWhenTurnedOff = levelBeforeSliding?.let(torch::clampToValidStrengthLevel)
            torch.turnOff()
        } else {
            levelToKeepWhenTurnedOff = null
            torch.turnOn(brightnessLevel)
        }
    }

    /** The user may have changed the app's settings while the screen wasn't shown. */
    fun onScreenResumed() {
        settingsChanges.value++
    }

    fun onSettingsCardDismissed() {
        settingsCardStatus.setDismissed()
        isSettingsCardDismissed.value = true
    }

    private fun withStartBrightness(state: FlashlightUiState): FlashlightUiState =
        if (state.isTorchOn) {
            state
        } else {
            state.copy(brightnessLevel = settings.startBrightnessLevel(torch, lastBrightnessLevel = state.brightnessLevel))
        }

    /** The tile may have changed the brightness while the app wasn't listening. */
    private fun stateWithSavedBrightnessLevel(): FlashlightUiState {
        val savedBrightnessLevel = brightnessLevelStorage.loadBrightnessLevel() ?: return lastKnownState
        return lastKnownState.copy(brightnessLevel = torch.clampToValidStrengthLevel(savedBrightnessLevel))
    }

    private fun applyEvent(state: FlashlightUiState, event: TorchEvent): FlashlightUiState =
        when (event) {
            is TorchEvent.ModeChanged -> state.copy(
                isTorchAvailable = true,
                isTorchOn = event.isOn,
                // The level may have changed while the app wasn't listening
                brightnessLevel = if (event.isOn) {
                    torch.currentStrengthLevel() ?: state.brightnessLevel
                } else {
                    takeLevelToKeepWhenTurnedOff() ?: state.brightnessLevel
                },
            )

            TorchEvent.Unavailable -> state.copy(isTorchAvailable = false)

            is TorchEvent.StrengthLevelChanged -> state.copy(
                brightnessLevel = torch.clampToValidStrengthLevel(event.strengthLevel),
            )
        }

    private fun takeLevelToKeepWhenTurnedOff(): Int? {
        val level = levelToKeepWhenTurnedOff ?: return null
        levelToKeepWhenTurnedOff = null
        brightnessLevelStorage.saveBrightnessLevel(level)
        return level
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                FlashlightViewModel(
                    torch = application.createTorch(),
                    brightnessLevelStorage = SharedPreferencesBrightnessLevelStorage(application),
                    settingsCardStatus = SharedPreferencesSettingsCardStatus(application),
                    settings = SharedPreferencesFlashlightSettings(application),
                )
            }
        }
    }
}
