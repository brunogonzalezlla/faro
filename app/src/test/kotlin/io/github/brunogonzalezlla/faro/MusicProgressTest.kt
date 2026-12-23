package io.github.brunogonzalezlla.faro

import io.github.brunogonzalezlla.faro.audio.MusicProgress
import io.github.brunogonzalezlla.faro.audio.musicProgress
import io.github.brunogonzalezlla.faro.audio.progressFloor
import io.github.brunogonzalezlla.faro.audio.sameTrackLength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicProgressTest {
    private val second = 44100L

    private fun report(startMs: Long, positionMs: Long, durationMs: Long = 180_000, previous: MusicProgress? = null) =
        musicProgress(startMs * 441 / 10, (startMs + positionMs) * 441 / 10, (startMs + durationMs) * 441 / 10, previous)!!

    @Test fun `position within a track`() {
        assertEquals(30_000, report(0, 30_000).positionMs)
        assertEquals(180_000, report(0, 30_000).durationMs)
    }

    // as logged from an iPhone: 20 ms, then 1.12 s later 130 ms
    @Test fun `timer does not run ahead of a new track and fall back`() {
        val old = report(0, 100_000)
        val announced = report(100_000, 20, previous = old)
        val corrected = report(101_010, 130, previous = announced)
        assertEquals(130, corrected.positionMs)
        assertEquals(corrected.positionMs.toDouble(), (announced.positionMs + 1120).toDouble(), 50.0)
    }

    // as logged from Spotify on an iPhone: while it loads the next track it reports it as just
    // begun three times in 2.1 s, the first time 12 s longer (crossfade)
    @Test fun `timer does not fall back while spotify settles a new track`() {
        val old = report(0, 100_000, durationMs = 300_000)
        val first = report(100_000, 13, durationMs = 374_665, previous = old)
        val second = report(100_571, 17, durationMs = 362_666, previous = first)
        val third = report(102_126, 42, durationMs = 362_666, previous = second)
        assertEquals(0, progressFloor(100_500, first, old))
        assertEquals(0, progressFloor(0, second, first))
        // the timer started from the second report and ran 1.55 s until the third
        val shown = second.positionMs + 1_552
        assertEquals(shown, progressFloor(shown, third, second))
    }

    // as logged: after a seek to 2:15.600, Spotify says 2:15.646 2.2 s later, its start moved 2.16 s
    @Test fun `timer does not fall back while spotify settles a seek`() {
        val seek = report(0, 135_600, durationMs = 242_652)
        val corrected = report(2_164, 135_646, durationMs = 242_652, previous = seek)
        assertEquals(137_800, progressFloor(137_800, corrected, seek))
    }

    @Test fun `a new track or a seek back goes back`() {
        val playing = report(0, 100_000)
        assertEquals(0, progressFloor(100_500, report(100_000, 20, durationMs = 200_000, previous = playing), playing))
        assertEquals(0, progressFloor(100_500, report(0, 60_000, previous = playing), playing))
        assertEquals(0, progressFloor(null, report(0, 99_000, previous = playing), playing))
        assertEquals(0, progressFloor(1_500, report(0, 20), null))
    }

    @Test fun `a report ahead of the timer is taken as is`() {
        val playing = report(0, 98_000)
        assertEquals(0, progressFloor(99_000, report(0, 100_000, previous = playing), playing))
    }

    @Test fun `track of another length is new even right after a skip`() =
        assertEquals(-980, report(1_500, 20, durationMs = 200_000, previous = report(0, 20)).positionMs)

    @Test fun `joining in the middle of a track is taken as is`() =
        assertEquals(3_300, report(0, 3_300).positionMs)

    @Test fun `rtp time may wrap around during a track`() {
        val start = (1L shl 32) - 10 * second
        assertEquals(MusicProgress(20_000, 180_000, start), musicProgress(start, 10 * second, 170 * second, null))
    }

    @Test fun `degenerate progress is ignored`() {
        assertNull(musicProgress(5, 5, 5, null))
        assertNull(musicProgress(5, 5, 4, null))
    }

    @Test fun `track length tells whether a paused sender changed track`() {
        assertTrue(sameTrackLength(210_000, 210_004))
        assertFalse(sameTrackLength(210_000, 295_000))
        assertFalse(sameTrackLength(0, 210_000))
    }
}
