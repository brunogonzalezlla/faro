package io.github.brunogonzalezlla.faro.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoOfferTest {
    private fun withholds(
        videoDuringMusic: Boolean = false,
        audioOnly: Boolean = true,
        soundComing: Boolean = true,
        videoActive: Boolean = false,
        connections: Int = 1,
    ) = withholdsVideo(videoDuringMusic, audioOnly, soundComing, videoActive, connections)

    @Test fun musicPlayingWithTheSettingOffWithholdsVideo() = assertTrue(withholds())

    @Test fun theSettingOnAlwaysOffersVideo() = assertFalse(withholds(videoDuringMusic = true))

    // a pause ends the audio session
    @Test fun noSoundOffersVideo() = assertFalse(withholds(soundComing = false))

    @Test fun mirroringIsNotMusic() = assertFalse(withholds(audioOnly = false))

    // the sender's silent audio session runs next to a video it sends
    @Test fun aVideoOnTheTvIsNotMusic() = assertFalse(withholds(videoActive = true))

    @Test fun nobodyConnectedOffersVideo() = assertFalse(withholds(connections = 0))
}
