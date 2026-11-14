package dev.carls.flashlight

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import dev.carls.flashlight.torch.CameraTorch
import dev.carls.flashlight.torch.Torch

/**
 * Turns the torch off a while after the app was closed, or after it was turned on without the
 * app, if [FlashlightSettings.turnsOffAutomatically] is set. Never runs while the app is open.
 */
interface AutoOffTimer {

    /** (Re)starts the countdown, unless the setting is off. Callers check that the app isn't open. */
    fun start()

    fun cancel()
}

/** Whether one of the app's screens is started, which pauses the [AutoOffTimer]. */
interface AppVisibility {
    val isAppVisible: Boolean
}

/** Counts the started [TorchActivity]s of this process. */
object ProcessAppVisibility : AppVisibility {

    private var startedActivityCount = 0

    override val isAppVisible: Boolean get() = startedActivityCount > 0

    fun onActivityStarted() {
        startedActivityCount++
    }

    fun onActivityStopped() {
        startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
    }
}

/**
 * Starts the [AutoOffTimer] when the torch is turned on while the app isn't open, e.g. by the
 * tile or the power button, and cancels it when the torch is turned off. Every part of the app
 * switches the torch through this.
 */
class AutoOffTorch(
    private val torch: Torch,
    private val timer: AutoOffTimer,
    private val appVisibility: AppVisibility,
) : Torch by torch {

    override fun turnOn(strengthLevel: Int): Boolean = torch.turnOn(strengthLevel).also {
        if (it && !appVisibility.isAppVisible) timer.start()
    }

    override fun turnOff(): Boolean = torch.turnOff().also { if (it) timer.cancel() }
}

/** The torch every part of the app should switch. */
fun Context.createTorch(): Torch =
    AutoOffTorch(CameraTorch(this), createAutoOffTimer(), ProcessAppVisibility)

fun Context.createAutoOffTimer(): AutoOffTimer =
    AlarmManagerAutoOffTimer(this, SharedPreferencesFlashlightSettings(this))

/**
 * Uses an inexact alarm, as exact ones need a permission the user has to grant: Android may
 * deliver it up to about 1.5 minutes late.
 */
class AlarmManagerAutoOffTimer(context: Context, private val settings: FlashlightSettings) : AutoOffTimer {

    private val context = context.applicationContext
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val alarmIntent = PendingIntent.getBroadcast(
        this.context,
        0,
        Intent(this.context, AutoOffReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE,
    )

    override fun start() {
        if (!settings.turnsOffAutomatically) {
            cancel()
            return
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + DELAY_MILLIS,
            alarmIntent,
        )
    }

    override fun cancel() {
        alarmManager.cancel(alarmIntent)
    }

    companion object {
        const val DELAY_MILLIS = 2 * 60_000L
    }
}

class AutoOffReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // The app may have been opened without the alarm being cancelled, e.g. after a crash
        if (!ProcessAppVisibility.isAppVisible) CameraTorch(context).turnOff()
    }
}
