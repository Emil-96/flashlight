package dev.carls.flashlight

import android.app.KeyguardManager
import android.content.Context
import android.os.PowerManager

/** True while the lock screen is shown, with or without a secure lock. */
fun Context.isKeyguardLocked(): Boolean = getSystemService(KeyguardManager::class.java).isKeyguardLocked

/** The screen counts as locked when it's off, even without a lock screen set up. */
fun Context.isDeviceLockedOrScreenOff(): Boolean = isKeyguardLocked() || !isScreenOn()

fun Context.isScreenOn(): Boolean = getSystemService(PowerManager::class.java).isInteractive
