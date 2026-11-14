package dev.carls.flashlight.torch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// FakeTorch doesn't report the current mode on registration like the camera does, so the tests do
class TorchToggleTest {

    private val torch = FakeTorch(maximumStrengthLevel = 45)
    private var isOn: Boolean? = null
    private var isDone = false

    @Test
    fun `torch that is off is turned on at the given level`() {
        torch.toggle(strengthLevel = 20) { isOn = it; isDone = true }
        torch.reportTorchModeChanged(isOn = false)

        assertEquals(listOf(20), torch.turnOnRequests)
        assertEquals(0, torch.turnOffRequestCount)
        assertEquals(true, isOn)
    }

    @Test
    fun `torch that is on is turned off`() {
        torch.toggle(strengthLevel = 20) { isOn = it; isDone = true }
        torch.reportTorchModeChanged(isOn = true)

        assertEquals(1, torch.turnOffRequestCount)
        assertEquals(emptyList<Int>(), torch.turnOnRequests)
        assertEquals(false, isOn)
    }

    @Test
    fun `nothing is switched before the current mode is known`() {
        torch.toggle(strengthLevel = 20) { isOn = it; isDone = true }

        assertEquals(emptyList<Int>(), torch.turnOnRequests)
        assertEquals(0, torch.turnOffRequestCount)
        assertEquals(false, isDone)
    }

    @Test
    fun `torch is switched only once, although its own switch is reported too`() {
        torch.toggle(strengthLevel = 20)
        torch.reportTorchModeChanged(isOn = false)
        torch.reportTorchModeChanged(isOn = true)

        assertEquals(listOf(20), torch.turnOnRequests)
        assertEquals(0, torch.turnOffRequestCount)
    }

    @Test
    fun `unavailable torch is not switched`() {
        torch.toggle(strengthLevel = 20) { isOn = it; isDone = true }
        torch.reportTorchUnavailable()
        torch.reportTorchModeChanged(isOn = false)

        assertEquals(emptyList<Int>(), torch.turnOnRequests)
        assertEquals(true, isDone)
        assertNull(isOn)
    }

    @Test
    fun `failed switch is reported`() {
        torch.isSwitchingSuccessful = false
        torch.toggle(strengthLevel = 20) { isOn = it; isDone = true }
        torch.reportTorchModeChanged(isOn = false)

        assertEquals(true, isDone)
        assertNull(isOn)
    }

    @Test
    fun `device without a torch reports failure right away`() {
        FakeTorch(isPresent = false).toggle(strengthLevel = 20) { isOn = it; isDone = true }

        assertEquals(true, isDone)
        assertNull(isOn)
    }

    @Test
    fun `cancelled toggle doesn't switch`() {
        val cancel = torch.toggle(strengthLevel = 20) { isOn = it; isDone = true }
        cancel()
        torch.reportTorchModeChanged(isOn = false)

        assertEquals(emptyList<Int>(), torch.turnOnRequests)
        assertEquals(false, isDone)
    }
}
