package com.emil.flashlight.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.emil.flashlight.FlashlightSettings
import com.emil.flashlight.SharedPreferencesFlashlightSettings
import com.emil.flashlight.StartBrightness
import com.emil.flashlight.fixedBrightnessLevel
import com.emil.flashlight.torch.CameraTorch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
) {
    val supportsBrightnessControl: Boolean get() = maximumBrightnessLevel > 1
}

class SettingsViewModel(
    private val settings: FlashlightSettings,
    private val maximumBrightnessLevel: Int,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(loadState())
    val uiState: StateFlow<SettingsUiState> = mutableUiState.asStateFlow()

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

    private inline fun update(change: () -> Unit) {
        change()
        mutableUiState.value = loadState()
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
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                SettingsViewModel(
                    settings = SharedPreferencesFlashlightSettings(application),
                    maximumBrightnessLevel = CameraTorch(application).maximumStrengthLevel,
                )
            }
        }
    }
}
