package io.github.brunogonzalezlla.faro

import io.github.brunogonzalezlla.faro.audio.VolumeStepper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeStepperTest {
    private class Tv(var volume: Int, var stepSize: Int = 1) {
        val heard = mutableListOf<Int>()
        var onStep: () -> Unit = {}
        val stepper = VolumeStepper({ volume }, ::step, { it.run() })
        private fun step(direction: Int) {
            volume = (volume + direction * stepSize).coerceIn(0, 15)
            heard += volume
            onStep()
        }
    }

    @Test fun `one press moves one step and never gets louder on the way down`() {
        val tv = Tv(4)
        tv.stepper.walkTo(3)
        assertEquals(listOf(3), tv.heard)
    }

    @Test fun `walks up and down to the level`() {
        val tv = Tv(15)
        tv.stepper.walkTo(12)
        tv.stepper.walkTo(14)
        assertEquals(listOf(14, 13, 12, 13, 14), tv.heard)
        assertNull(tv.stepper.goal)
    }

    @Test fun `already there takes no step`() {
        val tv = Tv(7)
        tv.stepper.walkTo(7)
        assertTrue(tv.heard.isEmpty())
        assertFalse(tv.stepper.consumeOwnChange())
    }

    @Test fun `a new level redirects the walk under way`() {
        val tv = Tv(15)
        tv.onStep = { if (tv.volume == 12 && tv.heard.size == 3) tv.stepper.walkTo(14) }
        tv.stepper.walkTo(5)
        assertEquals(listOf(14, 13, 12, 13, 14), tv.heard)
    }

    @Test fun `coarse steps stop past the level instead of bouncing`() {
        val tv = Tv(15, stepSize = 2)
        tv.stepper.walkTo(10)
        assertEquals(9, tv.volume)
        assertNull(tv.stepper.goal)
    }

    @Test fun `a volume that does not move is tried once until told to retry`() {
        val tv = Tv(15, stepSize = 0)
        tv.stepper.walkTo(5)
        tv.stepper.walkTo(4)
        assertEquals(1, tv.heard.size)
        assertFalse(tv.stepper.consumeOwnChange())
        tv.stepSize = 1
        tv.stepper.retry()
        tv.stepper.walkTo(14)
        assertEquals(14, tv.volume)
    }

    @Test fun `gives way when the volume moves the other way`() {
        val tv = Tv(10, stepSize = -1)
        tv.stepper.walkTo(5)
        assertEquals(1, tv.heard.size)
        assertNull(tv.stepper.goal)
    }

    @Test fun `own changes are told apart from the remote's`() {
        val tv = Tv(10)
        tv.stepper.walkTo(8)
        assertTrue(tv.stepper.consumeOwnChange())
        assertTrue(tv.stepper.consumeOwnChange())
        assertFalse(tv.stepper.consumeOwnChange())
    }
}
