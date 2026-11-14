package dev.carls.flashlight

import android.content.Context
import androidx.core.content.edit

/** Whether the user has dismissed the main screen's card pointing to the settings. */
interface SettingsCardStatus {

    fun isDismissed(): Boolean

    fun setDismissed()
}

class SharedPreferencesSettingsCardStatus(context: Context) : SettingsCardStatus {

    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE)

    override fun isDismissed(): Boolean = preferences.getBoolean(DISMISSED_KEY, false)

    override fun setDismissed() {
        if (!isDismissed()) preferences.edit { putBoolean(DISMISSED_KEY, true) }
    }

    private companion object {
        const val PREFERENCES_FILE_NAME = "settings_card"
        const val DISMISSED_KEY = "is_dismissed"
    }
}
