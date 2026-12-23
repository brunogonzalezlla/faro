package io.github.brunogonzalezlla.faro.service

/** No Back on the music screen yet. */
const val NOT_DISMISSED = Long.MIN_VALUE / 2

/**
 * Sound already on its way when Back was pressed (the next track after a skip, say) starts a moment
 * later, before the pause reaches the iPhone: it must not bring the music screen back.
 */
const val DISMISS_GRACE_MS = 1_000L

/** Does sound starting at [nowMs] bring back the music screen that Back left at [dismissedAtMs]? */
fun soundEndsDismissal(nowMs: Long, dismissedAtMs: Long): Boolean = nowMs - dismissedAtMs >= DISMISS_GRACE_MS
