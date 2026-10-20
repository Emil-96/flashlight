package com.emil.flashlight

import android.content.Context
import androidx.core.content.edit

/** Whether the user has dismissed the card explaining how to use the power button. */
interface PowerButtonCardStatus {

    fun isDismissed(): Boolean

    fun setDismissed()
}

class SharedPreferencesPowerButtonCardStatus(context: Context) : PowerButtonCardStatus {

    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE)

    override fun isDismissed(): Boolean = preferences.getBoolean(DISMISSED_KEY, false)

    override fun setDismissed() {
        if (!isDismissed()) preferences.edit { putBoolean(DISMISSED_KEY, true) }
    }

    private companion object {
        const val PREFERENCES_FILE_NAME = "power_button_card"
        const val DISMISSED_KEY = "is_dismissed"
    }
}
