package io.github.brunogonzalezlla.faro.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FaroStateTest {
    private fun screen(
        nameChosen: Boolean = true, overlayGranted: Boolean = true, overlayStepDone: Boolean = false,
        videoActive: Boolean = false, mirroring: Boolean = false, audioOnly: Boolean = false,
        musicDismissed: Boolean = false,
    ) = resolveScreen(nameChosen, overlayGranted, overlayStepDone, videoActive, mirroring, audioOnly, musicDismissed)

    @Test fun firstRunWhenNoName() = assertEquals(FaroScreen.FIRST_RUN_NAME, screen(nameChosen = false, overlayGranted = false))
    @Test fun overlayStepAfterName() = assertEquals(FaroScreen.FIRST_RUN_OVERLAY, screen(overlayGranted = false))
    @Test fun overlayStepSkipped() = assertEquals(FaroScreen.IDLE, screen(overlayGranted = false, overlayStepDone = true))
    @Test fun idleWhenSetUp() = assertEquals(FaroScreen.IDLE, screen())
    @Test fun videoBeatsFirstRun() = assertEquals(FaroScreen.VIDEO, screen(nameChosen = false, videoActive = true))
    @Test fun videoBeatsMirror() = assertEquals(FaroScreen.VIDEO, screen(videoActive = true, mirroring = true))
    @Test fun mirrorBeatsMusic() = assertEquals(FaroScreen.MIRROR, screen(mirroring = true, audioOnly = true))
    @Test fun musicWhenAudioOnly() = assertEquals(FaroScreen.MUSIC, screen(audioOnly = true))

    // Back on the music screen pauses the music and goes home until something plays again
    @Test fun dismissedMusicShowsHome() = assertEquals(FaroScreen.IDLE, screen(audioOnly = true, musicDismissed = true))
    @Test fun mirrorStillShowsWhenMusicDismissed() =
        assertEquals(FaroScreen.MIRROR, screen(mirroring = true, audioOnly = true, musicDismissed = true))
    @Test fun videoStillShowsWhenMusicDismissed() =
        assertEquals(FaroScreen.VIDEO, screen(videoActive = true, audioOnly = true, musicDismissed = true))
}
