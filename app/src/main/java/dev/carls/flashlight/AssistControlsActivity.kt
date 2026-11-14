package dev.carls.flashlight

/**
 * The controls, opened by [AssistActivity] after turning the torch on. Runs in a task of its own
 * that's excluded from recents, so the app isn't left there after using it from the lock screen.
 */
class AssistControlsActivity : TorchActivity() {
    // The assistant has just turned the torch on, possibly at a brightness the user then changed
    override val turnsOnWhenOpened = false
}
