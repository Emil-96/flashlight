package dev.carls.flashlight

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeQuickSettingsTileStatus(isTileAdded: Boolean = false) : QuickSettingsTileStatus {

    private val tileAdded = MutableStateFlow(isTileAdded)

    override fun isTileAdded(): Boolean = tileAdded.value

    override fun setTileAdded(isAdded: Boolean) {
        tileAdded.value = isAdded
    }

    override fun tileAddedChanges(): Flow<Boolean> = tileAdded
}
