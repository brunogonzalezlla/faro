package io.github.brunogonzalezlla.faro.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PausedIndicatorTest {
    @Test fun shownWhenPaused() =
        assertTrue(showPausedIndicator(active = true, playing = false, buffering = false))

    @Test fun hiddenWhilePlaying() =
        assertFalse(showPausedIndicator(active = true, playing = true, buffering = false))

    @Test fun hiddenWhileBufferingSoTheSpinnerIsAlone() =
        assertFalse(showPausedIndicator(active = true, playing = false, buffering = true))

    @Test fun hiddenBeforePlaybackStarts() =
        assertFalse(showPausedIndicator(active = false, playing = false, buffering = false))
}
