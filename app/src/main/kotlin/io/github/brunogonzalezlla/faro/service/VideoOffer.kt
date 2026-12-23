package io.github.brunogonzalezlla.faro.service

/**
 * An iPhone sends the TV that plays its music every video its apps play, adverts that autoplay in a
 * feed included, and the video takes the TV over. With "Videos while music plays" off, the TV says it
 * takes no video while music comes in, so the apps play their videos on the phone.
 * Screen mirroring is still offered: it is asked for on purpose.
 *
 * [soundComing] goes by the audio session, not by the track's play status: when another app's video
 * takes the sound over, the sender reports the track paused while the video's sound keeps coming.
 */
fun withholdsVideo(
    videoDuringMusic: Boolean,
    audioOnly: Boolean,
    soundComing: Boolean,
    videoActive: Boolean,
    connections: Int,
): Boolean = !videoDuringMusic && connections > 0 && audioOnly && soundComing && !videoActive

/** A video's sound can come before its picture, as if it were music: the picture follows within a few seconds. */
const val STOP_OFFERING_VIDEO_MS = 10_000L

/** Long enough for a skip to another track, which stops the sound for a moment. */
const val OFFER_VIDEO_AGAIN_MS = 3_000L
