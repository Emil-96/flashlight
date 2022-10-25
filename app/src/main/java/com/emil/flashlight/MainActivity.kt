package com.emil.flashlight

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportFragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)
            .add(R.id.home_frame, HomeFragment.newInstance(), null)
            .commit()

    }
}