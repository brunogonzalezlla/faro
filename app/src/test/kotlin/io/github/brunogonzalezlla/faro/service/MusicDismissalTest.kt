package io.github.brunogonzalezlla.faro.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicDismissalTest {
    // Back right after a skip: the skip's sound starts a moment later, before the pause reaches the iPhone
    @Test fun soundRightAfterBackKeepsHome() = assertFalse(soundEndsDismissal(nowMs = 10_300, dismissedAtMs = 10_000))

    // played again from the iPhone
    @Test fun soundLaterBringsTheMusicBack() = assertTrue(soundEndsDismissal(nowMs = 15_000, dismissedAtMs = 10_000))

    @Test fun theGraceEndsAfterASecond() {
        assertFalse(soundEndsDismissal(nowMs = 10_999, dismissedAtMs = 10_000))
        assertTrue(soundEndsDismissal(nowMs = 11_000, dismissedAtMs = 10_000))
    }

    @Test fun neverDismissed() = assertTrue(soundEndsDismissal(nowMs = 500, dismissedAtMs = NOT_DISMISSED))
}
