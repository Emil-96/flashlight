package com.emil.flashlight

class FakePowerButtonCardStatus(private var isDismissed: Boolean = false) : PowerButtonCardStatus {

    override fun isDismissed(): Boolean = isDismissed

    override fun setDismissed() {
        isDismissed = true
    }
}
