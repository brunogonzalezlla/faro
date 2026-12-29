package io.github.brunogonzalezlla.faro.service

/**
 * The title to show for a video: the stream's own, or else the one that came with its sound.
 * [trackBefore] is the track known when the video began: that is the music it interrupted, so it
 * never names the video.
 */
fun videoTitle(stream: String, track: String, trackBefore: String): String =
    stream.ifBlank { if (track == trackBefore) "" else track }
