package io.github.brunogonzalezlla.faro.ui.screens

/** "4:05" or "1:02:03". */
fun formatPlaybackTime(ms: Long): String {
    val total = ms.coerceAtLeast(0) / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

/** Time left, Apple-style with a leading minus: "-3:20". */
fun formatRemaining(positionMs: Long, durationMs: Long): String =
    "-" + formatPlaybackTime(durationMs - positionMs)

/**
 * Whole seconds, as music players count them (Spotify cuts the fraction off): "-" + time left
 * from these adds up with the time played to the track's length.
 */
fun Long.wholeSeconds(): Long = coerceAtLeast(0) / 1000 * 1000
