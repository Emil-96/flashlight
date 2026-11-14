package dev.carls.flashlight.torch

/**
 * In-memory [Torch]. Like the camera, a successful switch is reported to the listeners;
 * events from outside the app can be simulated with the `report…` functions.
 */
class FakeTorch(
    override val isPresent: Boolean = true,
    override val maximumStrengthLevel: Int = 45,
    var strengthLevelReportedByCamera: Int? = 30,
    var isSwitchingSuccessful: Boolean = true,
) : Torch {

    private val listeners = mutableListOf<Torch.Listener>()

    val turnOnRequests = mutableListOf<Int>()
    var turnOffRequestCount = 0
        private set

    override fun currentStrengthLevel(): Int? = strengthLevelReportedByCamera

    override fun turnOn(strengthLevel: Int): Boolean {
        turnOnRequests += strengthLevel
        if (!isSwitchingSuccessful) return false
        strengthLevelReportedByCamera = clampToValidStrengthLevel(strengthLevel)
        reportTorchModeChanged(isOn = true)
        reportStrengthLevelChanged(clampToValidStrengthLevel(strengthLevel))
        return true
    }

    override fun turnOff(): Boolean {
        turnOffRequestCount++
        if (!isSwitchingSuccessful) return false
        reportTorchModeChanged(isOn = false)
        return true
    }

    override fun registerListener(listener: Torch.Listener) {
        if (!isPresent) return
        listeners += listener
    }

    override fun unregisterListener(listener: Torch.Listener) {
        listeners -= listener
    }

    fun reportTorchModeChanged(isOn: Boolean) = listeners.toList().forEach { it.onTorchModeChanged(isOn) }

    fun reportTorchUnavailable() = listeners.toList().forEach { it.onTorchUnavailable() }

    fun reportStrengthLevelChanged(strengthLevel: Int) =
        listeners.toList().forEach { it.onStrengthLevelChanged(strengthLevel) }
}
