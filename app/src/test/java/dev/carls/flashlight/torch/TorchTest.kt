package dev.carls.flashlight.torch

import org.junit.Assert.assertEquals
import org.junit.Test

class TorchTest {

    private val torch = FakeTorch(maximumStrengthLevel = 45)

    @Test
    fun `levels inside the supported range are kept`() {
        assertEquals(1, torch.clampToValidStrengthLevel(1))
        assertEquals(20, torch.clampToValidStrengthLevel(20))
        assertEquals(45, torch.clampToValidStrengthLevel(45))
    }

    @Test
    fun `unknown and out of range levels use the maximum`() {
        assertEquals(45, torch.clampToValidStrengthLevel(0))
        assertEquals(45, torch.clampToValidStrengthLevel(-3))
        assertEquals(45, torch.clampToValidStrengthLevel(46))
    }

    @Test
    fun `torch without brightness control reports no strength level support`() {
        assertEquals(false, FakeTorch(maximumStrengthLevel = 1).supportsStrengthLevel)
    }
}
