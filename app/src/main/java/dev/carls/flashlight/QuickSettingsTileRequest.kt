package dev.carls.flashlight

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon

/**
 * Asks the system to show its "add tile" dialog for [TorchQSTileService].
 * [onResult] receives one of the `StatusBarManager.TILE_ADD_REQUEST_RESULT_*` codes.
 */
fun requestAddingQuickSettingsTile(context: Context, onResult: (resultCode: Int) -> Unit = {}) {
    val statusBarManager = context.getSystemService(StatusBarManager::class.java) ?: return
    statusBarManager.requestAddTileService(
        ComponentName(context, TorchQSTileService::class.java),
        context.getString(R.string.qs_title),
        Icon.createWithResource(context, R.drawable.ic_flashlight),
        context.mainExecutor,
    ) { resultCode -> onResult(resultCode) }
}
