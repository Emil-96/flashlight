package dev.carls.flashlight

import dev.carls.flashlight.torch.FakeTorch
import org.junit.Assert.assertEquals
import org.junit.Test

class AutoOffTorchTest {

    private class CountingTimer : AutoOffTimer {
        var starts = 0
        var cancels = 0
        override fun start() { starts++ }
        override fun cancel() { cancels++ }
    }

    private class FakeAppVisibility(override var isAppVisible: Boolean = false) : AppVisibility

    @Test
    fun `turning on while the app is closed starts the timer and turning off cancels it`() {
        val timer = CountingTimer()
        val torch = AutoOffTorch(FakeTorch(), timer, FakeAppVisibility(isAppVisible = false))

        torch.turnOn(10)
        torch.turnOff()

        assertEquals(1, timer.starts)
        assertEquals(1, timer.cancels)
    }

    @Test
    fun `turning on while the app is open leaves the timer stopped`() {
        val timer = CountingTimer()
        val torch = AutoOffTorch(FakeTorch(), timer, FakeAppVisibility(isAppVisible = true))

        torch.turnOn(10)

        assertEquals(0, timer.starts)
    }

    @Test
    fun `failed switching leaves the timer alone`() {
        val timer = CountingTimer()
        val torch = AutoOffTorch(FakeTorch(isSwitchingSuccessful = false), timer, FakeAppVisibility())

        torch.turnOn(10)
        torch.turnOff()

        assertEquals(0, timer.starts)
        assertEquals(0, timer.cancels)
    }
}
