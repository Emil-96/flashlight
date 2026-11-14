package dev.carls.flashlight.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.carls.flashlight.AssistantRoleStatus
import dev.carls.flashlight.FlashlightSettings
import dev.carls.flashlight.QuickSettingsTileStatus
import dev.carls.flashlight.RoleManagerAssistantRoleStatus
import dev.carls.flashlight.SharedPreferencesFlashlightSettings
import dev.carls.flashlight.SharedPreferencesQuickSettingsTileStatus
import dev.carls.flashlight.StartBrightness
import dev.carls.flashlight.fixedBrightnessLevel
import dev.carls.flashlight.torch.CameraTorch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val opensControlsWhenUnlocked: Boolean,
    val opensControlsWhenLocked: Boolean,
    val startBrightness: StartBrightness,
    val fixedBrightnessLevel: Int,
    /** 1 when the brightness can't be adjusted. */
    val maximumBrightnessLevel: Int,
    val turnsOffAutomatically: Boolean,
    val turnsOnWhenAppOpens: Boolean,
    val turnsOffWhenAppLeaves: Boolean,
    val isQuickSettingsTileAdded: Boolean,
    /** False if the device doesn't let users choose a digital assistant. */
    val isAssistantRoleAvailable: Boolean,
    /** Whether the app is the digital assistant, so holding the power button toggles the torch. */
    val isAssistantRoleHeld: Boolean,
) {
    val supportsBrightnessControl: Boolean get() = maximumBrightnessLevel > 1

    val showsPowerButtonSetup: Boolean get() = isAssistantRoleAvailable && !isAssistantRoleHeld
}

class SettingsViewModel(
    private val settings: FlashlightSettings,
    private val maximumBrightnessLevel: Int,
    private val tileStatus: QuickSettingsTileStatus,
    private val assistantRoleStatus: AssistantRoleStatus,
) : ViewModel() {

    // Declared first, as loadState() reads it
    private val isAssistantRoleHeld = MutableStateFlow(assistantRoleStatus.isRoleHeld())
    private val savedSettingsState = MutableStateFlow(loadState())

    /** Listens to the tile status while the settings are open, as the tile can be added meanwhile. */
    val uiState: StateFlow<SettingsUiState> = combine(
        savedSettingsState,
        tileStatus.tileAddedChanges(),
        isAssistantRoleHeld,
    ) { state, isTileAdded, isRoleHeld ->
        state.copy(isQuickSettingsTileAdded = isTileAdded, isAssistantRoleHeld = isRoleHeld)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, savedSettingsState.value)

    fun onOpensControlsWhenUnlockedChanged(opensControls: Boolean) =
        update { settings.opensControlsWhenUnlocked = opensControls }

    fun onOpensControlsWhenLockedChanged(opensControls: Boolean) =
        update { settings.opensControlsWhenLocked = opensControls }

    fun onStartBrightnessChanged(startBrightness: StartBrightness) =
        update { settings.startBrightness = startBrightness }

    fun onFixedBrightnessLevelChanged(brightnessLevel: Int) =
        update { settings.fixedBrightnessLevel = brightnessLevel.coerceIn(1, maximumBrightnessLevel) }

    fun onTurnsOffAutomaticallyChanged(turnsOff: Boolean) = update { settings.turnsOffAutomatically = turnsOff }

    fun onTurnsOnWhenAppOpensChanged(turnsOn: Boolean) = update { settings.turnsOnWhenAppOpens = turnsOn }

    fun onTurnsOffWhenAppLeavesChanged(turnsOff: Boolean) = update { settings.turnsOffWhenAppLeaves = turnsOff }

    /** Called with the result of the system's "add tile" dialog. */
    fun onQuickSettingsTileAdded() {
        tileStatus.setTileAdded(true)
    }

    /** The user may have changed the digital assistant while the screen wasn't shown. */
    fun onScreenResumed() {
        isAssistantRoleHeld.value = assistantRoleStatus.isRoleHeld()
    }

    private inline fun update(change: () -> Unit) {
        change()
        savedSettingsState.value = loadState()
    }

    private fun loadState() = SettingsUiState(
        opensControlsWhenUnlocked = settings.opensControlsWhenUnlocked,
        opensControlsWhenLocked = settings.opensControlsWhenLocked,
        startBrightness = settings.startBrightness,
        fixedBrightnessLevel = settings.fixedBrightnessLevel(maximumBrightnessLevel),
        maximumBrightnessLevel = maximumBrightnessLevel,
        turnsOffAutomatically = settings.turnsOffAutomatically,
        turnsOnWhenAppOpens = settings.turnsOnWhenAppOpens,
        turnsOffWhenAppLeaves = settings.turnsOffWhenAppLeaves,
        isQuickSettingsTileAdded = tileStatus.isTileAdded(),
        isAssistantRoleAvailable = assistantRoleStatus.isRoleAvailable,
        isAssistantRoleHeld = isAssistantRoleHeld.value,
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                SettingsViewModel(
                    settings = SharedPreferencesFlashlightSettings(application),
                    maximumBrightnessLevel = CameraTorch(application).maximumStrengthLevel,
                    tileStatus = SharedPreferencesQuickSettingsTileStatus(application),
                    assistantRoleStatus = RoleManagerAssistantRoleStatus(application),
                )
            }
        }
    }
}
