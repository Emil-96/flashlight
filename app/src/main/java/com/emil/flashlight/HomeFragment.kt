package com.emil.flashlight

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context.CAMERA_SERVICE
import android.content.Context.STATUS_BAR_SERVICE
import android.content.Intent
import android.graphics.drawable.Icon
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraManager.TorchCallback
import android.net.Uri
import android.os.Bundle
import android.service.quicksettings.Tile
import android.view.DragEvent
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CompoundButton
import android.widget.Toast
import androidx.core.content.getSystemService
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.slider.Slider
import com.google.android.material.slider.Slider.OnChangeListener
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.concurrent.Executor

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class HomeFragment : Fragment() {

    lateinit var slider: Slider;
    lateinit var switch: SwitchMaterial
    lateinit var btn_privacy: Button

    var feedback = true;

    var flash = false
    var strengthLevel = 0

    val callback = object : CameraManager.TorchCallback(){
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            flash = enabled
            switch.isChecked = flash
            //super.onTorchModeChanged(cameraId, enabled)
        }

        override fun onTorchStrengthLevelChanged(cameraId: String, newStrengthLevel: Int) {
            strengthLevel = newStrengthLevel

            feedback = false
            slider.value = strengthLevel.toFloat()
            feedback = true

            //super.onTorchStrengthLevelChanged(cameraId, newStrengthLevel)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        switch = view.findViewById(R.id.home_switch)
        slider = view.findViewById(R.id.home_slider)
        btn_privacy = view.findViewById(R.id.home_button_privacy)
        val btn_add = view.findViewById<MaterialCardView>(R.id.home_button_add)

        val mCameraManager : CameraManager = context?.getSystemService(CAMERA_SERVICE) as CameraManager

        mCameraManager.registerTorchCallback(callback, null)

        strengthLevel = mCameraManager.getTorchStrengthLevel(mCameraManager.cameraIdList[0])

        slider.valueTo = mCameraManager.getCameraCharacteristics(mCameraManager.cameraIdList[0]).get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL)!!.toFloat()
        slider.value = strengthLevel.toFloat()

        switch.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener{
            override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {
                if(p1) {
                    mCameraManager.turnOnTorchWithStrengthLevel(
                        mCameraManager.cameraIdList[0],
                        strengthLevel
                    )
                }else{
                    mCameraManager.setTorchMode(mCameraManager.cameraIdList[0], false)
                }
            }

        })

        slider.addOnChangeListener(OnChangeListener { slider, value, fromUser ->
            val level = slider.value.toInt()
            if(feedback) {
                if (level == 0) {
                    mCameraManager.setTorchMode(mCameraManager.cameraIdList[0], false)
                } else {
                    mCameraManager.turnOnTorchWithStrengthLevel(
                        mCameraManager.cameraIdList[0],
                        level
                    )
                }
            }
        })

        btn_privacy.setOnClickListener(object : View.OnClickListener{
            override fun onClick(p0: View?) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.url_privacy))))
            }
        })

        btn_add.setOnClickListener( object : View.OnClickListener {
            override fun onClick(p0: View?) {

                //Toast.makeText(context, "Clicked", Toast.LENGTH_SHORT).show()

                val mStatusBarManager : StatusBarManager = context?.getSystemService(StatusBarManager::class.java)!!

                mStatusBarManager.requestAddTileService(
                    ComponentName(context!!, TorchQSTileService::class.java),
                    getString(R.string.qs_title),
                    Icon.createWithResource(context!!, R.drawable.ic_flashlight), Executor
                    {  }) {}
            }

        })

        /*btn_switch.setOnCheckedChangeListener { p0, is_on ->
            mCameraManager.cameraIdList[0]?.let {
                mCameraManager.setTorchMode(mCameraManager.cameraIdList[0], is_on)
                //mCameraManager.turnOnTorchWithStrengthLevel(mCameraManager.cameraIdList[0], 1)
            }
        }*/

        return view;
    }

    override fun onDestroyView() {

        val mCameraManager : CameraManager = context?.getSystemService(CAMERA_SERVICE) as CameraManager

        mCameraManager.unregisterTorchCallback(callback)

        super.onDestroyView()
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            HomeFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}