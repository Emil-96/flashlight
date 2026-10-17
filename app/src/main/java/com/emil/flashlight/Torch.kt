package com.emil.flashlight

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import java.text.NumberFormat

/**
 * Wraps the camera torch: picks the camera with a flash unit, exposes its brightness range
 * and turns it on and off without letting camera exceptions escape.
 */
class Torch(context: Context) {

    interface Listener {
        fun onTorchModeChanged(enabled: Boolean) {}
        fun onTorchUnavailable() {}
        fun onStrengthLevelChanged(level: Int) {}
    }

    private val cameraManager = context.getSystemService(CameraManager::class.java)

    /** Back-facing camera with a flash unit, falling back to any camera with one. Null if there is none. */
    val cameraId: String? by lazy {
        try {
            val flashCameras = cameraManager.cameraIdList.filter {
                characteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            flashCameras.firstOrNull {
                characteristics(it).get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: flashCameras.firstOrNull()
        } catch (e: CameraAccessException) {
            null
        }
    }

    val isPresent: Boolean get() = cameraId != null

    /** 1 when the brightness can't be adjusted. */
    val maxStrengthLevel: Int by lazy {
        val id = cameraId ?: return@lazy 1
        try {
            characteristics(id).get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
        } catch (e: CameraAccessException) {
            1
        }
    }

    val supportsStrengthLevel: Boolean get() = maxStrengthLevel > 1

    private val callbacks = mutableMapOf<Listener, CameraManager.TorchCallback>()

    /** Current brightness level as reported by the camera, or null if it can't be read. */
    fun currentStrengthLevel(): Int? {
        val id = cameraId ?: return null
        if (!supportsStrengthLevel) return null
        return try {
            cameraManager.getTorchStrengthLevel(id)
        } catch (e: CameraAccessException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    /** Clamps [level] into the supported range, using the maximum for unknown (≤ 0) levels. */
    fun validStrengthLevel(level: Int): Int =
        if (level in 1..maxStrengthLevel) level else maxStrengthLevel

    fun formatPercent(level: Int): String =
        NumberFormat.getPercentInstance().format(validStrengthLevel(level).toDouble() / maxStrengthLevel)

    /** Returns false if the torch couldn't be switched, e.g. because the camera is in use. */
    fun turnOn(level: Int): Boolean = runCatchingCamera { id ->
        if (supportsStrengthLevel) {
            cameraManager.turnOnTorchWithStrengthLevel(id, validStrengthLevel(level))
        } else {
            cameraManager.setTorchMode(id, true)
        }
    }

    /** Returns false if the torch couldn't be switched, e.g. because the camera is in use. */
    fun turnOff(): Boolean = runCatchingCamera { id -> cameraManager.setTorchMode(id, false) }

    /**
     * Registers [listener] for events of the torch camera only. Registering immediately
     * reports the current torch mode. Callbacks run on the calling thread's looper.
     */
    fun registerListener(listener: Listener) {
        val id = cameraId ?: return
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == id) listener.onTorchModeChanged(enabled)
            }

            override fun onTorchModeUnavailable(cameraId: String) {
                if (cameraId == id) listener.onTorchUnavailable()
            }

            override fun onTorchStrengthLevelChanged(cameraId: String, newStrengthLevel: Int) {
                if (cameraId == id) listener.onStrengthLevelChanged(newStrengthLevel)
            }
        }
        unregisterListener(listener)
        callbacks[listener] = callback
        cameraManager.registerTorchCallback(callback, null)
    }

    fun unregisterListener(listener: Listener) {
        callbacks.remove(listener)?.let { cameraManager.unregisterTorchCallback(it) }
    }

    private fun characteristics(id: String) = cameraManager.getCameraCharacteristics(id)

    private inline fun runCatchingCamera(action: (String) -> Unit): Boolean {
        val id = cameraId ?: return false
        return try {
            action(id)
            true
        } catch (e: CameraAccessException) {
            false
        } catch (e: IllegalArgumentException) {
            false
        }
    }
}
