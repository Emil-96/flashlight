package dev.carls.flashlight

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Whether the user has added [TorchQSTileService] to their quick settings panel. */
interface QuickSettingsTileStatus {

    fun isTileAdded(): Boolean

    fun setTileAdded(isAdded: Boolean)

    /** Emits the current value, then every change. */
    fun tileAddedChanges(): Flow<Boolean>
}

/**
 * Android offers no way to ask whether a tile is added, so the tile service records it.
 * The preferences file is excluded from backups, as a restored device doesn't have the tile.
 */
class SharedPreferencesQuickSettingsTileStatus(context: Context) : QuickSettingsTileStatus {

    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE)

    override fun isTileAdded(): Boolean = preferences.getBoolean(TILE_ADDED_KEY, false)

    override fun setTileAdded(isAdded: Boolean) {
        if (isTileAdded() != isAdded) preferences.edit { putBoolean(TILE_ADDED_KEY, isAdded) }
    }

    override fun tileAddedChanges(): Flow<Boolean> = callbackFlow {
        // Held here, as SharedPreferences only keeps a weak reference to its listeners
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changedKey ->
            if (changedKey == TILE_ADDED_KEY) trySend(isTileAdded())
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        send(isTileAdded())
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private companion object {
        // Also referenced by res/xml/backup_rules.xml and data_extraction_rules.xml
        const val PREFERENCES_FILE_NAME = "quick_settings_tile"
        const val TILE_ADDED_KEY = "is_tile_added"
    }
}
