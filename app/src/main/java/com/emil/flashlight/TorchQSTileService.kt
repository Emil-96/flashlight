package com.emil.flashlight

import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.IBinder
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class TorchQSTileService : TileService() {

    var flash = false
    var strengthLevel = 0//CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL

    val callback = object : CameraManager.TorchCallback(){
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            flash = enabled

            if(flash){
                qsTile.state = Tile.STATE_ACTIVE
            }else{
                qsTile.state = Tile.STATE_INACTIVE
            }
            qsTile.updateTile()
            //super.onTorchModeChanged(cameraId, enabled)
        }

        override fun onTorchStrengthLevelChanged(cameraId: String, newStrengthLevel: Int) {
            strengthLevel = newStrengthLevel
            //super.onTorchStrengthLevelChanged(cameraId, newStrengthLevel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {

        val mCameraManager : CameraManager = baseContext?.getSystemService(CAMERA_SERVICE) as CameraManager

        mCameraManager.registerTorchCallback(callback, null)

        return super.onBind(intent)
    }

    override fun onUnbind(intent: Intent?): Boolean {

        val mCameraManager : CameraManager = baseContext?.getSystemService(CAMERA_SERVICE) as CameraManager

        mCameraManager.unregisterTorchCallback(callback)

        return super.onUnbind(intent)
    }

    override fun onTileAdded() {
        super.onTileAdded()
    }

    override fun onStartListening() {
        qsTile.state = Tile.STATE_INACTIVE
        qsTile.updateTile()
        //super.onStartListening()
    }

    override fun onStopListening() {
        //super.onStopListening()
    }

    override fun onClick() {
        super.onClick()

        //if(qsTile.state == Tile.STATE_INACTIVE){

        val mCameraManager : CameraManager = baseContext?.getSystemService(CAMERA_SERVICE) as CameraManager

        if(strengthLevel == 0){
            strengthLevel = mCameraManager.getCameraCharacteristics(mCameraManager.cameraIdList[0]).get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL)!!
        }

        val set_on = !flash//mCameraManager.getTorchStrengthLevel(mCameraManager.cameraIdList[0]) == 45

        //CameraCharacteristics.FLASH_INFO_STRENGTH_DEFAULT_LEVEL.

        //Toast.makeText(baseContext, CameraCharacteristics.FLASH_INFO_STRENGTH_DEFAULT_LEVEL, Toast.LENGTH_LONG).show()

        mCameraManager.cameraIdList[0]?.let {
            if(set_on) {
                mCameraManager.turnOnTorchWithStrengthLevel(mCameraManager.cameraIdList[0], strengthLevel)
            }else{
                mCameraManager.setTorchMode(mCameraManager.cameraIdList[0], set_on)
            }
        }

        qsTile.label = getString(R.string.qs_title)

        //Toast.makeText(baseContext, "Clicked!", Toast.LENGTH_LONG).show()
        //startActivity(Intent(baseContext, MainActivity::class.java))
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
    }

}