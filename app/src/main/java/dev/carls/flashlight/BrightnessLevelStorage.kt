package dev.carls.flashlight

import android.content.Context
import androidx.core.content.edit

/**
 * The last brightness level the torch was used at, from any source, so the app and the tile
 * turn the torch on at that brightness even after a restart.
 */
interface BrightnessLevelStorage {

    /** Null if no level has been saved yet. */
    fun loadBrightnessLevel(): Int?

    fun saveBrightnessLevel(brightnessLevel: Int)
}

class SharedPreferencesBrightnessLevelStorage(context: Context) : BrightnessLevelStorage {

    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE)

    override fun loadBrightnessLevel(): Int? =
        preferences.getInt(BRIGHTNESS_LEVEL_KEY, NO_BRIGHTNESS_LEVEL).takeIf { it > 0 }

    override fun saveBrightnessLevel(brightnessLevel: Int) {
        if (brightnessLevel > 0 && loadBrightnessLevel() != brightnessLevel) {
            preferences.edit { putInt(BRIGHTNESS_LEVEL_KEY, brightnessLevel) }
        }
    }

    private companion object {
        const val PREFERENCES_FILE_NAME = "brightness"
        const val BRIGHTNESS_LEVEL_KEY = "brightness_level"
        const val NO_BRIGHTNESS_LEVEL = 0
    }
}
