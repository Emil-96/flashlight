package dev.carls.flashlight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.carls.flashlight.torch.Torch
import dev.carls.flashlight.ui.FlashlightNavHost
import dev.carls.flashlight.ui.theme.FlashlightTheme

/**
 * Shows the controls, and turns the torch on when the app is opened and off when it's left, if
 * the [FlashlightSettings] ask for it. Neither rotating nor turning the screen off and on again
 * counts as leaving or opening.
 *
 * The [AutoOffTimer] is paused while the app is open, and starts when it's closed with the torch
 * on. For the timer, turning the screen off does count as closing, so a light left on in a pocket
 * still turns off.
 */
abstract class TorchActivity : ComponentActivity() {

    /** False where the torch is already on when the activity opens. */
    protected abstract val turnsOnWhenOpened: Boolean

    private val torch: Torch by lazy { createTorch() }
    private val autoOffTimer: AutoOffTimer by lazy { createAutoOffTimer() }
    private val settings: FlashlightSettings by lazy { SharedPreferencesFlashlightSettings(this) }
    private val brightnessLevelStorage: BrightnessLevelStorage by lazy {
        SharedPreferencesBrightnessLevelStorage(this)
    }

    private var isTorchOn = false
    private val torchListener = object : Torch.Listener {
        override fun onTorchModeChanged(isOn: Boolean) {
            isTorchOn = isOn
        }
    }

    /** Whether the next start only continues a visit, after rotating or turning the screen off. */
    private var isContinuingVisit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        isContinuingVisit = savedInstanceState?.getBoolean(IS_CHANGING_CONFIGURATIONS_KEY) == true
        torch.registerListener(torchListener)
        setContent {
            FlashlightTheme {
                FlashlightNavHost()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        ProcessAppVisibility.onActivityStarted()
        autoOffTimer.cancel()
        if (!isContinuingVisit && turnsOnWhenOpened && settings.turnsOnWhenAppOpens) {
            torch.turnOn(
                settings.startBrightnessLevel(torch, lastBrightnessLevel = brightnessLevelStorage.loadBrightnessLevel()),
            )
        }
        isContinuingVisit = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(IS_CHANGING_CONFIGURATIONS_KEY, isChangingConfigurations)
    }

    override fun onStop() {
        ProcessAppVisibility.onActivityStopped()
        isContinuingVisit = isChangingConfigurations || !isScreenOn()
        when {
            !isContinuingVisit && settings.turnsOffWhenAppLeaves -> torch.turnOff()
            !isChangingConfigurations && isTorchOn && !ProcessAppVisibility.isAppVisible -> autoOffTimer.start()
        }
        super.onStop()
    }

    override fun onDestroy() {
        torch.unregisterListener(torchListener)
        super.onDestroy()
    }

    private companion object {
        const val IS_CHANGING_CONFIGURATIONS_KEY = "is_changing_configurations"
    }
}
