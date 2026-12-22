package io.github.brunogonzalezlla.faro.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SenderSleepDetectorTest {
    private var t = 0L
    private val d = SenderSleepDetector({ t })

    private val video = "https://cdn-a.example/tok=1/hls/videos/1234/720p/master.m3u8?"

    /** iPhone pauses at 100 ms and then stops polling (locked). */
    private fun lockAndDetach() {
        d.onPlay(video)
        d.onPoll(); t = 100; d.onRate(0f); t = 170; d.onPoll()
        t = 2_600; assertTrue(d.checkAsleep())
        t = 10_000; assertEquals(StopDecision.DETACH, d.onStop())
    }

    @Test fun pauseThenSilenceResumes() {
        d.onPlay(video); d.onPoll()
        t = 100; d.onRate(0f)
        t = 170; d.onPoll()
        t = 2_600
        assertTrue(d.checkAsleep())
    }

    @Test fun manualPauseWithPollsStaysPaused() {
        d.onPlay(video); d.onPoll()
        t = 100; d.onRate(0f)
        for (p in listOf(1_100L, 2_100L)) { t = p; d.onPoll() }
        t = 2_600
        assertFalse(d.checkAsleep())
    }

    @Test fun manualPauseWithSlowPollsDoesNotResume() {
        d.onPlay(video); d.onPoll()
        t = 100; d.onRate(0f)
        t = 1_800; d.onPoll()
        t = 2_600
        assertFalse(d.checkAsleep())
    }

    @Test fun checkWithoutPauseDoesNothing() {
        d.onPlay(video); d.onPoll()
        t = 5_000
        assertFalse(d.checkAsleep())
    }

    @Test fun stopAfterSleepDetaches() {
        lockAndDetach()
        assertTrue(d.detached)
        assertFalse(d.shouldEndOnLastDisconnect())
    }

    @Test fun stopWhilePlayingEnds() {
        d.onPlay(video); d.onPoll(); d.onRate(1f)
        t = 5_000
        assertEquals(StopDecision.END, d.onStop())
        assertTrue(d.shouldEndOnLastDisconnect())
    }

    @Test fun stopShortlyAfterManualPauseEnds() {
        d.onPlay(video); d.onPoll()
        t = 100; d.onRate(0f)
        for (p in 1_100L..5_100L step 1_000L) { t = p; d.onPoll() }
        t = 2_600; assertFalse(d.checkAsleep())
        t = 5_100
        assertEquals(StopDecision.END, d.onStop())
    }

    @Test fun sameVideoNewTokenReattaches() {
        lockAndDetach()
        t = 40_000
        val resent = "https://cdn-b.example/hls/videos/1234/720p/master.m3u8?sig=x"
        assertEquals(PlayDecision.REATTACH, d.onPlay(resent))
        assertFalse(d.detached)
    }

    @Test fun differentVideoWhileDetachedIsNew() {
        lockAndDetach()
        assertEquals(PlayDecision.NEW, d.onPlay("https://cdn-a.example/hls/videos/9999/720p/master.m3u8"))
        assertFalse(d.detached)
    }

    @Test fun sameVideoWhileNotDetachedIsNew() {
        d.onPlay(video)
        assertEquals(PlayDecision.NEW, d.onPlay(video))
    }

    @Test fun sameVideoAfterPlaybackEndedIsNew() {
        lockAndDetach()
        d.onPlaybackEnded()
        assertEquals(PlayDecision.NEW, d.onPlay(video))
    }

    @Test fun scrubIgnoredDuringGraceAfterReattach() {
        lockAndDetach()
        t = 40_000; d.onPlay(video)
        t = 42_999; assertTrue(d.shouldIgnoreScrub())
        t = 43_000; assertFalse(d.shouldIgnoreScrub())
    }

    @Test fun scrubNotIgnoredOnNormalPlay() {
        d.onPlay(video)
        assertFalse(d.shouldIgnoreScrub())
    }

    @Test fun stopAfterReattachWhilePlayingEnds() {
        lockAndDetach()
        t = 40_000; d.onPlay(video); d.onPoll(); d.onRate(1f)
        t = 50_000
        assertEquals(StopDecision.END, d.onStop())
    }

    /** Safari in the background stops polling while still playing; the user then pauses from the Dynamic Island. */
    @Test fun pauseWhileSenderInBackgroundDoesNotResume() {
        d.onPlay(video); d.onPoll()
        t = 1_000; d.onPoll()          // last poll: Safari goes to the background
        t = 12_000; d.onRate(0f)       // pause from the Dynamic Island
        t = 14_500
        assertFalse(d.checkAsleep())
    }

    @Test fun stopAfterBackgroundPauseDetachesKeepingPause() {
        d.onPlay(video); d.onPoll()
        t = 1_000; d.onPoll()
        t = 12_000; d.onRate(0f)
        t = 14_500; assertFalse(d.checkAsleep())
        t = 22_000
        assertEquals(StopDecision.DETACH, d.onStop())
        assertTrue(d.detached)
    }

    /** Paused on purpose in Safari, then the iPhone locks: stays paused but the TV keeps the video. */
    @Test fun lockAfterManualPauseDetachesWithoutResuming() {
        d.onPlay(video); d.onPoll()
        t = 100; d.onRate(0f)
        t = 1_100; d.onPoll()
        t = 2_100; d.onPoll()          // locks right after this poll
        t = 2_600; assertFalse(d.checkAsleep())
        t = 12_000
        assertEquals(StopDecision.DETACH, d.onStop())
    }

    /** "Stop sending" from Control Center while Safari is in the background and playing. */
    @Test fun stopWhilePlayingWithoutPollsEnds() {
        d.onPlay(video); d.onPoll()
        t = 1_000; d.onPoll()
        t = 20_000
        assertEquals(StopDecision.END, d.onStop())
    }

    @Test fun videoKeyIgnoresHostAndQuery() {
        assertEquals("y/z/master.m3u8", videoKey("https://a/x/y/z/master.m3u8?q"))
        assertEquals(videoKey("https://a/x/y/z/master.m3u8?q"), videoKey("https://b/w/y/z/master.m3u8?r"))
    }

    @Test fun videoKeyWithoutPathIsWholeLocation() {
        assertEquals("https://host", videoKey("https://host"))
    }

    @Test fun videoKeyOfUnparseableLocationIsWholeLocation() {
        assertEquals("not a url ^", videoKey("not a url ^"))
    }

    /** YouTube goes through UxPlay's local proxy: every video has the same loopback location. */
    @Test fun proxiedVideoWhileDetachedIsNew() {
        d.onPlay("http://localhost:7000/master.m3u8")
        d.onPoll(); t = 100; d.onRate(0f); t = 170; d.onPoll()
        t = 2_600; assertTrue(d.checkAsleep())
        t = 10_000; assertEquals(StopDecision.DETACH, d.onStop())
        t = 40_000
        assertEquals(PlayDecision.NEW, d.onPlay("http://localhost:7000/master.m3u8"))
        assertEquals(PlayDecision.NEW, d.onPlay("http://127.0.0.1:7000/master.m3u8"))
    }

    /** Paused from the iPhone, resumed with the TV remote, then "Stop sending" from Control Center. */
    @Test fun stopAfterResumeOnTvEnds() {
        d.onPlay(video); d.onPoll()
        t = 100; d.onRate(0f)
        t = 1_100; d.onPoll()
        t = 2_100; d.onLocalPlay()
        t = 20_000
        assertEquals(StopDecision.END, d.onStop())
    }

    /** After a lock, pausing and resuming with the remote must not turn iOS's own /stop into an end. */
    @Test fun resumeOnTvAfterLockStillDetaches() {
        d.onPlay(video)
        d.onPoll(); t = 100; d.onRate(0f); t = 170; d.onPoll()
        t = 2_600; assertTrue(d.checkAsleep())
        t = 5_000; d.onLocalPlay()
        t = 10_000
        assertEquals(StopDecision.DETACH, d.onStop())
    }
}
