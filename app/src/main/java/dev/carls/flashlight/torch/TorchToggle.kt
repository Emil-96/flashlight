package dev.carls.flashlight.torch

/**
 * Switches the torch to the opposite of its current mode, which is only known once a listener
 * is registered, so this happens asynchronously. [onDone] receives whether the torch is now on,
 * or null if it couldn't be switched. Returns a function that cancels the toggle if it hasn't
 * happened yet.
 */
fun Torch.toggle(strengthLevel: Int, onDone: (isOn: Boolean?) -> Unit = {}): () -> Unit {
    if (!isPresent) {
        onDone(null)
        return {}
    }
    var isDone = false
    val listener = object : Torch.Listener {
        override fun onTorchModeChanged(isOn: Boolean) {
            // Set first: the switch itself is reported too, possibly before unregistering
            if (isDone) return
            isDone = true
            val switched = if (isOn) turnOff() else turnOn(strengthLevel)
            unregisterListener(this)
            onDone(if (switched) !isOn else null)
        }

        override fun onTorchUnavailable() {
            if (isDone) return
            isDone = true
            unregisterListener(this)
            onDone(null)
        }
    }
    registerListener(listener)
    return {
        if (!isDone) {
            isDone = true
            unregisterListener(listener)
        }
    }
}
