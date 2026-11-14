package dev.carls.flashlight.torch

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.NumberFormat

/** The device's flashlight. All switching functions return false instead of throwing. */
interface Torch {

    interface Listener {
        fun onTorchModeChanged(isOn: Boolean) {}
        fun onTorchUnavailable() {}
        fun onStrengthLevelChanged(strengthLevel: Int) {}
    }

    /** False if the device has no camera with a flash unit. */
    val isPresent: Boolean

    /** 1 when the brightness can't be adjusted. */
    val maximumStrengthLevel: Int

    val supportsStrengthLevel: Boolean get() = maximumStrengthLevel > 1

    /** Current brightness level as reported by the camera, or null if it can't be read. */
    fun currentStrengthLevel(): Int?

    /** Returns false if the torch couldn't be switched, e.g. because the camera is in use. */
    fun turnOn(strengthLevel: Int): Boolean

    /** Returns false if the torch couldn't be switched, e.g. because the camera is in use. */
    fun turnOff(): Boolean

    /**
     * Registers [listener] for events of the torch camera only. Registering immediately
     * reports the current torch mode. Callbacks run on the calling thread's looper.
     */
    fun registerListener(listener: Listener)

    fun unregisterListener(listener: Listener)
}

sealed interface TorchEvent {
    data class ModeChanged(val isOn: Boolean) : TorchEvent
    data object Unavailable : TorchEvent
    data class StrengthLevelChanged(val strengthLevel: Int) : TorchEvent
}

/** Clamps [strengthLevel] into the supported range, using the maximum for unknown (≤ 0) levels. */
fun Torch.clampToValidStrengthLevel(strengthLevel: Int): Int =
    if (strengthLevel in 1..maximumStrengthLevel) strengthLevel else maximumStrengthLevel

fun Torch.formatAsPercentage(strengthLevel: Int): String =
    NumberFormat.getPercentInstance()
        .format(clampToValidStrengthLevel(strengthLevel).toDouble() / maximumStrengthLevel)

/**
 * Torch events for as long as the flow is collected. Must be collected on a thread with a
 * looper, such as the main thread.
 */
fun Torch.events(): Flow<TorchEvent> = callbackFlow {
    val listener = object : Torch.Listener {
        override fun onTorchModeChanged(isOn: Boolean) {
            trySend(TorchEvent.ModeChanged(isOn))
        }

        override fun onTorchUnavailable() {
            trySend(TorchEvent.Unavailable)
        }

        override fun onStrengthLevelChanged(strengthLevel: Int) {
            trySend(TorchEvent.StrengthLevelChanged(strengthLevel))
        }
    }
    registerListener(listener)
    awaitClose { unregisterListener(listener) }
}
