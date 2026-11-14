package dev.carls.flashlight.torch

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager

/** [Torch] backed by the flash unit of a camera, preferring the back camera. */
class CameraTorch(context: Context) : Torch {

    private val cameraManager = context.getSystemService(CameraManager::class.java)

    /** Back-facing camera with a flash unit, falling back to any camera with one. Null if there is none. */
    private val cameraId: String? by lazy {
        try {
            val flashCameras = cameraManager.cameraIdList.filter {
                characteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            flashCameras.firstOrNull {
                characteristics(it).get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: flashCameras.firstOrNull()
        } catch (exception: CameraAccessException) {
            null
        }
    }

    override val isPresent: Boolean get() = cameraId != null

    override val maximumStrengthLevel: Int by lazy {
        val id = cameraId ?: return@lazy 1
        try {
            characteristics(id).get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
        } catch (exception: CameraAccessException) {
            1
        }
    }

    private val callbacks = mutableMapOf<Torch.Listener, CameraManager.TorchCallback>()

    override fun currentStrengthLevel(): Int? {
        val id = cameraId ?: return null
        if (!supportsStrengthLevel) return null
        return try {
            cameraManager.getTorchStrengthLevel(id)
        } catch (exception: CameraAccessException) {
            null
        } catch (exception: IllegalArgumentException) {
            null
        }
    }

    override fun turnOn(strengthLevel: Int): Boolean = runCatchingCameraErrors { id ->
        if (supportsStrengthLevel) {
            cameraManager.turnOnTorchWithStrengthLevel(id, clampToValidStrengthLevel(strengthLevel))
        } else {
            cameraManager.setTorchMode(id, true)
        }
    }

    override fun turnOff(): Boolean = runCatchingCameraErrors { id -> cameraManager.setTorchMode(id, false) }

    override fun registerListener(listener: Torch.Listener) {
        val torchCameraId = cameraId ?: return
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == torchCameraId) listener.onTorchModeChanged(enabled)
            }

            override fun onTorchModeUnavailable(cameraId: String) {
                if (cameraId == torchCameraId) listener.onTorchUnavailable()
            }

            override fun onTorchStrengthLevelChanged(cameraId: String, newStrengthLevel: Int) {
                if (cameraId == torchCameraId) listener.onStrengthLevelChanged(newStrengthLevel)
            }
        }
        unregisterListener(listener)
        callbacks[listener] = callback
        cameraManager.registerTorchCallback(callback, null)
    }

    override fun unregisterListener(listener: Torch.Listener) {
        callbacks.remove(listener)?.let { cameraManager.unregisterTorchCallback(it) }
    }

    private fun characteristics(id: String) = cameraManager.getCameraCharacteristics(id)

    private inline fun runCatchingCameraErrors(action: (cameraId: String) -> Unit): Boolean {
        val id = cameraId ?: return false
        return try {
            action(id)
            true
        } catch (exception: CameraAccessException) {
            false
        } catch (exception: IllegalArgumentException) {
            false
        }
    }
}
