package dev.carls.flashlight

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.activity.ComponentActivity
import dev.carls.flashlight.torch.Torch
import dev.carls.flashlight.torch.toggle

/**
 * Started by the system when the app is the default digital assistant, e.g. by holding the power
 * button. Toggles the torch without showing any UI of its own, and opens [AssistControlsActivity]
 * when the torch was turned on, if the [FlashlightSettings] ask for it in the current lock state.
 * Controls that are already open stay open either way.
 */
// Don't rename or move this class: Android stores the assistant setting by it
class AssistActivity : ComponentActivity() {

    private val torch: Torch by lazy { createTorch() }
    private val brightnessLevelStorage: BrightnessLevelStorage by lazy {
        SharedPreferencesBrightnessLevelStorage(this)
    }
    private val settings: FlashlightSettings by lazy { SharedPreferencesFlashlightSettings(this) }
    private val timeoutHandler = Handler(Looper.getMainLooper())
    private var cancelToggle: () -> Unit = {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableTransitions()
        // Read before toggling, as the system may wake or unlock the device in the meantime
        val opensControls = settings.opensControls(isLocked = isDeviceLockedOrScreenOff())
        val startBrightnessLevel =
            settings.startBrightnessLevel(torch, lastBrightnessLevel = brightnessLevelStorage.loadBrightnessLevel())
        cancelToggle = torch.toggle(startBrightnessLevel) { isOn ->
            // Replaces the system's own vibration for invoking the assistant, which it then skips
            if (isOn != null) vibrate(isOn)
            when (isOn) {
                true -> if (opensControls) {
                    startActivity(
                        Intent(this, AssistControlsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
                false -> {}
                null -> Toast.makeText(this, R.string.torch_unavailable, Toast.LENGTH_SHORT).show()
            }
            finish()
        }
        // Never leave an invisible activity on screen if the camera doesn't report back
        timeoutHandler.postDelayed(::finish, TIMEOUT_MILLIS)
    }

    override fun finish() {
        super.finish()
        // Before Android 14, the closing transition can only be overridden right after finishing
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) disablePendingTransition()
    }

    override fun onDestroy() {
        cancelToggle()
        timeoutHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    /** No animation, as the activity shows nothing. */
    private fun disableTransitions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            disablePendingTransition()
        }
    }

    @Suppress("DEPRECATION") // The replacement, overrideActivityTransition, needs Android 14
    private fun disablePendingTransition() = overridePendingTransition(0, 0)

    /** One tick for on, two for off, so the result can be felt in a pocket. */
    private fun vibrate(isOn: Boolean) {
        val effect = VibrationEffect.createPredefined(
            if (isOn) VibrationEffect.EFFECT_CLICK else VibrationEffect.EFFECT_DOUBLE_CLICK,
        )
        getSystemService(Vibrator::class.java).vibrate(
            effect,
            VibrationAttributes.createForUsage(VibrationAttributes.USAGE_HARDWARE_FEEDBACK),
        )
    }

    private companion object {
        const val TIMEOUT_MILLIS = 1_000L
    }
}
