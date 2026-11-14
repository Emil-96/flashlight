package dev.carls.flashlight

import android.app.role.RoleManager
import android.content.Context

/** Whether the app is the default digital assistant, which holding the power button can start. */
interface AssistantRoleStatus {

    /** False if the device doesn't let users choose a digital assistant. */
    val isRoleAvailable: Boolean

    fun isRoleHeld(): Boolean
}

/**
 * Android doesn't notify apps when the user changes the assistant, so callers ask again when the
 * user may have returned from the settings.
 */
class RoleManagerAssistantRoleStatus(context: Context) : AssistantRoleStatus {

    private val roleManager = context.getSystemService(RoleManager::class.java)

    override val isRoleAvailable: Boolean
        get() = roleManager?.isRoleAvailable(RoleManager.ROLE_ASSISTANT) == true

    override fun isRoleHeld(): Boolean = roleManager?.isRoleHeld(RoleManager.ROLE_ASSISTANT) == true
}
