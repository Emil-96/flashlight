package com.emil.flashlight

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.google.android.material.card.MaterialCardView
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.concurrent.Executor

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class HomeFragment : Fragment() {

    lateinit var slider: Slider
    lateinit var switch: SwitchMaterial
    lateinit var btn_privacy: Button

    private lateinit var torch: Torch

    // Set while the controls are updated to mirror the torch, so their listeners don't act on it
    private var updatingFromTorch = false

    private var strengthLevel = 0

    private val listener = object : Torch.Listener {
        override fun onTorchModeChanged(enabled: Boolean) {
            setControlsEnabled(true)
            updatingFromTorch = true
            switch.isChecked = enabled
            updatingFromTorch = false
        }

        override fun onTorchUnavailable() {
            setControlsEnabled(false)
        }

        override fun onStrengthLevelChanged(level: Int) {
            strengthLevel = level
            updatingFromTorch = true
            slider.value = level.toFloat().coerceIn(slider.valueFrom, slider.valueTo)
            updatingFromTorch = false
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

        torch = Torch(requireContext())

        strengthLevel = torch.currentStrengthLevel() ?: torch.maxStrengthLevel
        slider.valueTo = torch.maxStrengthLevel.toFloat()
        slider.value = torch.validStrengthLevel(strengthLevel).toFloat()
        slider.visibility = if (torch.supportsStrengthLevel) View.VISIBLE else View.GONE
        setControlsEnabled(torch.isPresent)

        switch.setOnCheckedChangeListener { _, isChecked ->
            if (updatingFromTorch) return@setOnCheckedChangeListener
            val switched = if (isChecked) torch.turnOn(strengthLevel) else torch.turnOff()
            if (!switched) {
                updatingFromTorch = true
                switch.isChecked = !isChecked
                updatingFromTorch = false
            }
        }

        slider.addOnChangeListener { _, value, fromUser ->
            if (!fromUser || updatingFromTorch) return@addOnChangeListener
            val level = value.toInt()
            if (level == 0) {
                torch.turnOff()
            } else {
                strengthLevel = level
                torch.turnOn(level)
            }
        }

        torch.registerListener(listener)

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

        return view
    }

    override fun onDestroyView() {
        torch.unregisterListener(listener)
        super.onDestroyView()
    }

    private fun setControlsEnabled(enabled: Boolean) {
        switch.isEnabled = enabled
        slider.isEnabled = enabled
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