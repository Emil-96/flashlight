package dev.carls.flashlight

import android.content.Context
import androidx.core.content.edit
import dev.carls.flashlight.torch.Torch
import dev.carls.flashlight.torch.clampToValidStrengthLevel

/** Which brightness the app, the tile and the power button turn the torch on at. */
enum class StartBrightness { LAST_USED, FULL, FIXED }

/** The user's choices from the settings page. Read on every use, so changes apply immediately. */
interface FlashlightSettings {

    /** Whether turning the torch on with the digital assistant opens the controls while unlocked. */
    var opensControlsWhenUnlocked: Boolean

    /** Whether turning the torch on with the digital assistant opens the controls while locked or the screen is off. */
    var opensControlsWhenLocked: Boolean

    var startBrightness: StartBrightness

    /** Level for [StartBrightness.FIXED]; null if the user hasn't picked one yet. */
    var fixedBrightnessLevel: Int?

    /** Whether the torch turns itself off a while after the app was closed, see [AutoOffTimer]. */
    var turnsOffAutomatically: Boolean

    var turnsOnWhenAppOpens: Boolean

    /** Leaving doesn't include turning the screen off, so the light stays on in a pocket. */
    var turnsOffWhenAppLeaves: Boolean
}

fun FlashlightSettings.opensControls(isLocked: Boolean): Boolean =
    if (isLocked) opensControlsWhenLocked else opensControlsWhenUnlocked

/** The fixed level to use and show, defaulting to half brightness. */
fun FlashlightSettings.fixedBrightnessLevel(maximumBrightnessLevel: Int): Int =
    (fixedBrightnessLevel ?: ((maximumBrightnessLevel + 1) / 2)).coerceIn(1, maximumBrightnessLevel.coerceAtLeast(1))

/** The level to turn [torch] on at; [lastBrightnessLevel] is used for [StartBrightness.LAST_USED]. */
fun FlashlightSettings.startBrightnessLevel(torch: Torch, lastBrightnessLevel: Int?): Int =
    when (startBrightness) {
        StartBrightness.LAST_USED -> torch.clampToValidStrengthLevel(lastBrightnessLevel ?: 0)
        StartBrightness.FULL -> torch.maximumStrengthLevel
        StartBrightness.FIXED -> fixedBrightnessLevel(torch.maximumStrengthLevel)
    }

class SharedPreferencesFlashlightSettings(context: Context) : FlashlightSettings {

    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE)

    override var opensControlsWhenUnlocked: Boolean
        get() = preferences.getBoolean(OPENS_CONTROLS_WHEN_UNLOCKED_KEY, true)
        set(value) = preferences.edit { putBoolean(OPENS_CONTROLS_WHEN_UNLOCKED_KEY, value) }

    override var opensControlsWhenLocked: Boolean
        get() = preferences.getBoolean(OPENS_CONTROLS_WHEN_LOCKED_KEY, true)
        set(value) = preferences.edit { putBoolean(OPENS_CONTROLS_WHEN_LOCKED_KEY, value) }

    override var startBrightness: StartBrightness
        get() = StartBrightness.entries.firstOrNull { it.name == preferences.getString(START_BRIGHTNESS_KEY, null) }
            ?: StartBrightness.LAST_USED
        set(value) = preferences.edit { putString(START_BRIGHTNESS_KEY, value.name) }

    override var fixedBrightnessLevel: Int?
        get() = preferences.getInt(FIXED_BRIGHTNESS_LEVEL_KEY, 0).takeIf { it > 0 }
        set(value) = preferences.edit { putInt(FIXED_BRIGHTNESS_LEVEL_KEY, value ?: 0) }

    override var turnsOffAutomatically: Boolean
        get() = preferences.getBoolean(TURNS_OFF_AUTOMATICALLY_KEY, false)
        set(value) = preferences.edit { putBoolean(TURNS_OFF_AUTOMATICALLY_KEY, value) }

    override var turnsOnWhenAppOpens: Boolean
        get() = preferences.getBoolean(TURNS_ON_WHEN_APP_OPENS_KEY, false)
        set(value) = preferences.edit { putBoolean(TURNS_ON_WHEN_APP_OPENS_KEY, value) }

    override var turnsOffWhenAppLeaves: Boolean
        get() = preferences.getBoolean(TURNS_OFF_WHEN_APP_LEAVES_KEY, false)
        set(value) = preferences.edit { putBoolean(TURNS_OFF_WHEN_APP_LEAVES_KEY, value) }

    private companion object {
        const val PREFERENCES_FILE_NAME = "settings"
        const val OPENS_CONTROLS_WHEN_UNLOCKED_KEY = "opens_controls_when_unlocked"
        const val OPENS_CONTROLS_WHEN_LOCKED_KEY = "opens_controls_when_locked"
        const val START_BRIGHTNESS_KEY = "start_brightness"
        const val FIXED_BRIGHTNESS_LEVEL_KEY = "fixed_brightness_level"
        const val TURNS_OFF_AUTOMATICALLY_KEY = "turns_off_automatically"
        const val TURNS_ON_WHEN_APP_OPENS_KEY = "turns_on_when_app_opens"
        const val TURNS_OFF_WHEN_APP_LEAVES_KEY = "turns_off_when_app_leaves"
    }
}
