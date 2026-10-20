package com.emil.flashlight.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.emil.flashlight.AssistantRoleStatus
import com.emil.flashlight.BrightnessLevelStorage
import com.emil.flashlight.PowerButtonCardStatus
import com.emil.flashlight.QuickSettingsTileStatus
import com.emil.flashlight.RoleManagerAssistantRoleStatus
import com.emil.flashlight.SharedPreferencesBrightnessLevelStorage
import com.emil.flashlight.SharedPreferencesPowerButtonCardStatus
import com.emil.flashlight.SharedPreferencesQuickSettingsTileStatus
import com.emil.flashlight.torch.CameraTorch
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
) : ViewModel() {

    private val isAssistantRoleHeld = MutableStateFlow(assistantRoleStatus.isRoleHeld())
    private val isPowerButtonCardDismissed = MutableStateFlow(powerButtonCardStatus.isDismissed())

    // Kept across subscriptions, so the brightness to turn on with survives the app going to the background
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
        flow { emitAll(torch.events().scan(stateWithSavedBrightnessLevel(), ::applyEvent)) },
        tileStatus.tileAddedChanges(),
        isAssistantRoleHeld,
        isPowerButtonCardDismissed,
    ) { torchState, isTileAdded, isRoleHeld, isCardDismissed ->
        torchState.copy(
            isQuickSettingsTileAdded = isTileAdded,
            isAssistantRoleHeld = isRoleHeld,
            isPowerButtonCardDismissed = isCardDismissed,
        )
    }
        .onEach { state ->
            lastKnownState = state
            brightnessLevelStorage.saveBrightnessLevel(state.brightnessLevel)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), lastKnownState)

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

    /** The user may have changed the digital assistant in the settings while the app wasn't shown. */
    fun onScreenResumed() {
        isAssistantRoleHeld.value = assistantRoleStatus.isRoleHeld()
    }

    fun onPowerButtonCardDismissed() {
        powerButtonCardStatus.setDismissed()
        isPowerButtonCardDismissed.value = true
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
                    torch = CameraTorch(application),
                    tileStatus = SharedPreferencesQuickSettingsTileStatus(application),
                    brightnessLevelStorage = SharedPreferencesBrightnessLevelStorage(application),
                    assistantRoleStatus = RoleManagerAssistantRoleStatus(application),
                    powerButtonCardStatus = SharedPreferencesPowerButtonCardStatus(application),
                )
            }
        }
    }
}
