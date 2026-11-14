package dev.carls.flashlight

class FakeAssistantRoleStatus(
    override val isRoleAvailable: Boolean = true,
    var isHeld: Boolean = false,
) : AssistantRoleStatus {

    override fun isRoleHeld(): Boolean = isHeld
}
