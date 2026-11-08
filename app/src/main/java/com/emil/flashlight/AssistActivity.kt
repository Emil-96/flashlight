package com.emil.flashlight

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.emil.flashlight.torch.CameraTorch
import com.emil.flashlight.torch.Torch
import com.emil.flashlight.torch.toggle

/**
 * Started by the system when the app is the default digital assistant, e.g. by holding the power
 * button. Toggles the torch without showing any UI of its own, and opens [AssistControlsActivity]
 * when the torch was turned on. Controls that are already open stay open either way.
 */
// Don't rename or move this class: Android stores the assistant setting by it
class AssistActivity : ComponentActivity() {

    private val torch: Torch by lazy { CameraTorch(this) }
    private val brightnessLevelStorage: BrightnessLevelStorage by lazy {
        SharedPreferencesBrightnessLevelStorage(this)
    }
    private val timeoutHandler = Handler(Looper.getMainLooper())
    private var cancelToggle: () -> Unit = {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableTransitions()
        cancelToggle = torch.toggle(brightnessLevelStorage.loadBrightnessLevel() ?: 0) { isOn ->
            when (isOn) {
                true -> startActivity(
                    Intent(this, AssistControlsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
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

    private companion object {
        const val TIMEOUT_MILLIS = 1_000L
    }
}
