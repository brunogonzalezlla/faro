package io.github.brunogonzalezlla.faro.service

import java.net.URI

/**
 * Identifies "the same video" across re-sends: signed URLs change host, token prefix and
 * query, but keep the tail of the path. Falls back to the whole location.
 */
fun videoKey(location: String): String {
    val path = runCatching { URI(location).path }.getOrNull() ?: return location
    val segments = path.split('/').filter { it.isNotEmpty() }
    return if (segments.isEmpty()) location else segments.takeLast(KEY_SEGMENTS).joinToString("/")
}

private const val KEY_SEGMENTS = 3

/**
 * UxPlay serves proxied senders (YouTube) from a local URL that is the same for every video,
 * so such a location can never prove it is the video already on the TV.
 */
private fun isLoopback(location: String): Boolean {
    val host = runCatching { URI(location).host }.getOrNull() ?: return false
    return host == "localhost" || host.startsWith("127.") || host == "[::1]" || host == "::1"
}

enum class PlayDecision { NEW, REATTACH }

enum class StopDecision { DETACH, END }

/**
 * Decides what to do when an iPhone locks while sending an AirPlay video.
 *
 * Observed Safari behaviour: it polls /playback-info about every second while in the
 * foreground and stops polling as soon as it goes to the background or the iPhone locks.
 * When the iPhone locks it pauses (rate 0) while still polling, then goes silent. About
 * 10 s after any pause made without Safari in the foreground it removes the item and
 * sends /stop.
 *
 * So: paused while polling, then silent for [pollGapMs] → the iPhone locked → resume on
 * the TV. Paused when polls had already stopped → a pause from the Dynamic Island with
 * Safari in the background → stay paused. A /stop while paused and silent was sent by iOS,
 * not the user → detach (keep the video and its play state) instead of ending playback.
 * Re-sending the same video afterwards reattaches without restarting it.
 *
 * Pure logic with an injected clock so it can be unit-tested; not thread-safe by itself
 * (callers serialize access).
 */
class SenderSleepDetector(
    private val now: () -> Long,
    val checkDelayMs: Long = 2_500,
    val pollGapMs: Long = 1_800,
    val scrubGraceMs: Long = 3_000,
) {
    var detached = false
        private set

    private var currentKey: String? = null
    private var lastPollAt = 0L
    private var pausedAt: Long? = null
    private var pollingAtPause = false
    private var asleep = false
    private var ignoreScrubUntil = 0L

    fun onPlay(location: String): PlayDecision {
        val key = videoKey(location)
        val decision =
            if (detached && key == currentKey && !isLoopback(location)) PlayDecision.REATTACH else PlayDecision.NEW
        resetSleep()
        detached = false
        currentKey = key
        lastPollAt = now()
        ignoreScrubUntil = if (decision == PlayDecision.REATTACH) now() + scrubGraceMs else 0L
        return decision
    }

    /**
     * Playback resumed from the TV: a pause the sender made is no longer in force, so a later
     * stop is the owner's. After a detected lock the stop iOS sends on its own must still detach.
     */
    fun onLocalPlay() {
        if (!asleep) resetSleep()
    }

    fun onPoll() {
        lastPollAt = now()
    }

    /** A rate <= 0 arms the sleep check; call [checkAsleep] [checkDelayMs] later. */
    fun onRate(rate: Float) {
        asleep = false
        pausedAt = if (rate <= 0f) now() else null
        pollingAtPause = senderPolling()
    }

    /** True once, when the sender paused and then went silent: resume playback locally. */
    fun checkAsleep(): Boolean {
        if (pausedAt == null || asleep || !pollingAtPause) return false
        if (senderPolling()) return false
        asleep = true
        return true
    }

    /** [StopDecision.DETACH] keeps the current play state: playing if resumed after a lock, else paused. */
    fun onStop(): StopDecision =
        if (pausedAt != null && !senderPolling()) {
            detached = true
            StopDecision.DETACH
        } else {
            onPlaybackEnded()
            StopDecision.END
        }

    /** While detached the sender is gone on purpose; its last disconnect must not end playback. */
    fun shouldEndOnLastDisconnect(): Boolean = !detached

    fun shouldIgnoreScrub(): Boolean = now() < ignoreScrubUntil

    fun onPlaybackEnded() {
        resetSleep()
        detached = false
        currentKey = null
        ignoreScrubUntil = 0L
    }

    private fun senderPolling(): Boolean = now() - lastPollAt < pollGapMs

    private fun resetSleep() {
        pausedAt = null
        pollingAtPause = false
        asleep = false
    }
}
