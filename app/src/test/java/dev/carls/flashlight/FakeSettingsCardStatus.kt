package dev.carls.flashlight

class FakeSettingsCardStatus(private var isDismissed: Boolean = false) : SettingsCardStatus {

    override fun isDismissed(): Boolean = isDismissed

    override fun setDismissed() {
        isDismissed = true
    }
}
