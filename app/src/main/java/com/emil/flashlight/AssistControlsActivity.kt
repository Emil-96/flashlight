package com.emil.flashlight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.emil.flashlight.ui.FlashlightNavHost
import com.emil.flashlight.ui.theme.FlashlightTheme

/**
 * The controls, opened by [AssistActivity] after turning the torch on. Runs in a task of its own
 * that's excluded from recents, so the app isn't left there after using it from the lock screen.
 */
class AssistControlsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            FlashlightTheme {
                FlashlightNavHost()
            }
        }
    }
}
