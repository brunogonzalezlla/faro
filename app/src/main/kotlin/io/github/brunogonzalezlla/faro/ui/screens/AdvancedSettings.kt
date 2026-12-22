package io.github.brunogonzalezlla.faro.ui.screens

import io.github.brunogonzalezlla.faro.Prefs

/** Prefs.AUDIO_LATENCY_MS value that leaves the delay to the sender. */
const val AUDIO_DELAY_AUTO = -1
const val AUDIO_DELAY_STEP_MS = 50
const val AUDIO_DELAY_MAX_MS = 500

/**
 * One remote step on "Audio sync": Automatic, then 0..500 ms on a 50 ms grid.
 * Values set over ADB that are off the grid or out of range snap back onto it.
 */
fun stepAudioDelay(current: Int, direction: Int): Int = when {
    direction > 0 && current < 0 -> 0
    direction > 0 -> minOf((current / AUDIO_DELAY_STEP_MS + 1) * AUDIO_DELAY_STEP_MS, AUDIO_DELAY_MAX_MS)
    current <= 0 -> AUDIO_DELAY_AUTO
    else -> minOf(
        ((current + AUDIO_DELAY_STEP_MS - 1) / AUDIO_DELAY_STEP_MS - 1) * AUDIO_DELAY_STEP_MS,
        AUDIO_DELAY_MAX_MS,
    )
}

/** OK on "Audio sync" walks up and wraps from the maximum back to Automatic. */
fun cycleAudioDelay(current: Int): Int =
    if (current >= AUDIO_DELAY_MAX_MS) AUDIO_DELAY_AUTO else stepAudioDelay(current, +1)

/** "Mirroring quality": Automatic or Compatible (H.264 only); a forced H.265 from ADB returns to Automatic. */
fun nextMirroringCodec(current: String): String = if (current == Prefs.AUTO) Prefs.OFF else Prefs.AUTO
