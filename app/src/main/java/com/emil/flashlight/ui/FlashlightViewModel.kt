package com.emil.flashlight.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.emil.flashlight.AssistantRoleStatus
import com.emil.flashlight.BrightnessLevelStorage
import com.emil.flashlight.FlashlightSettings
import com.emil.flashlight.PowerButtonCardStatus
import com.emil.flashlight.QuickSettingsTileStatus
import com.emil.flashlight.RoleManagerAssistantRoleStatus
import com.emil.flashlight.SharedPreferencesBrightnessLevelStorage
import com.emil.flashlight.SharedPreferencesFlashlightSettings
import com.emil.flashlight.SharedPreferencesPowerButtonCardStatus
import com.emil.flashlight.SharedPreferencesQuickSettingsTileStatus
import com.emil.flashlight.createTorch
import com.emil.flashlight.startBrightnessLevel
import com.emil.flashlight.torch.Torch
import com.emil.flashlight.torch.TorchEvent
import com.emil.flashlight.torch.clampToValidStrengthLevel
import com.emil.flashlight.torch.events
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
    private val tileStatus: QuickSettingsTileStatus,
    private val brightnessLevelStorage: BrightnessLevelStorage,
    private val assistantRoleStatus: AssistantRoleStatus,
    private val powerButtonCardStatus: PowerButtonCardStatus,
    private val settings: FlashlightSettings,
) : ViewModel() {

    private val isAssistantRoleHeld = MutableStateFlow(assistantRoleStatus.isRoleHeld())
    private val isPowerButtonCardDismissed = MutableStateFlow(powerButtonCardStatus.isDismissed())

    // Bumped when the settings may have changed, to show the new brightness to turn on at
    private val settingsChanges = MutableStateFlow(0)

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
        isQuickSettingsTileAdded = tileStatus.isTileAdded(),
        isAssistantRoleAvailable = assistantRoleStatus.isRoleAvailable,
        isAssistantRoleHeld = isAssistantRoleHeld.value,
        isPowerButtonCardDismissed = isPowerButtonCardDismissed.value,
    )

    /**
     * Listens to the torch and the tile status only while collected, and for 5 seconds after,
     * to survive rotation.
     */
    val uiState: StateFlow<FlashlightUiState> = combine(
        flow { emitAll(torch.events().scan(stateWithSavedBrightnessLevel(), ::applyEvent)) }
            .onEach { state ->
                lastKnownState = state
                if (state.isTorchOn) brightnessLevelStorage.saveBrightnessLevel(state.brightnessLevel)
            },
        tileStatus.tileAddedChanges(),
        isAssistantRoleHeld,
        isPowerButtonCardDismissed,
        settingsChanges,
    ) { torchState, isTileAdded, isRoleHeld, isCardDismissed, _ ->
        withStartBrightness(torchState).copy(
            isQuickSettingsTileAdded = isTileAdded,
            isAssistantRoleHeld = isRoleHeld,
            isPowerButtonCardDismissed = isCardDismissed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), withStartBrightness(lastKnownState))

    fun onTorchToggled(isOn: Boolean) {
        // The new state arrives as a torch event; if switching fails, nothing changes
        if (isOn) torch.turnOn(uiState.value.brightnessLevel) else torch.turnOff()
    }

    /** Level 0 turns the torch off; any other level turns it on at that brightness. */
    fun onBrightnessChanged(brightnessLevel: Int) {
        if (brightnessLevel == 0) torch.turnOff() else torch.turnOn(brightnessLevel)
    }

    /** Called with the result of the system's "add tile" dialog. */
    fun onQuickSettingsTileAdded() {
        tileStatus.setTileAdded(true)
    }

    /** The user may have changed the digital assistant or the app's settings while the screen wasn't shown. */
    fun onScreenResumed() {
        isAssistantRoleHeld.value = assistantRoleStatus.isRoleHeld()
        settingsChanges.value++
    }

    fun onPowerButtonCardDismissed() {
        powerButtonCardStatus.setDismissed()
        isPowerButtonCardDismissed.value = true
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
                    state.brightnessLevel
                },
            )

            TorchEvent.Unavailable -> state.copy(isTorchAvailable = false)

            is TorchEvent.StrengthLevelChanged -> state.copy(
                brightnessLevel = torch.clampToValidStrengthLevel(event.strengthLevel),
            )
        }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                FlashlightViewModel(
                    torch = application.createTorch(),
                    tileStatus = SharedPreferencesQuickSettingsTileStatus(application),
                    brightnessLevelStorage = SharedPreferencesBrightnessLevelStorage(application),
                    assistantRoleStatus = RoleManagerAssistantRoleStatus(application),
                    powerButtonCardStatus = SharedPreferencesPowerButtonCardStatus(application),
                    settings = SharedPreferencesFlashlightSettings(application),
                )
            }
        }
    }
}
