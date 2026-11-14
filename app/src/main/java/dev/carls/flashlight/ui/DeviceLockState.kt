package dev.carls.flashlight.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.carls.flashlight.isKeyguardLocked

/**
 * Whether the lock screen is shown, which the app's activities can appear over. Updated when the
 * screen turns off, when the user unlocks, and whenever the screen resumes.
 */
@Composable
fun rememberIsDeviceLocked(): Boolean {
    val context = LocalContext.current
    var isLocked by remember { mutableStateOf(context.isKeyguardLocked()) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                isLocked = context.isKeyguardLocked()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        // System broadcasts only, so the receiver needn't be exported
        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
    LifecycleResumeEffect(context) {
        isLocked = context.isKeyguardLocked()
        onPauseOrDispose {}
    }
    return isLocked
}
