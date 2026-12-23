package io.github.brunogonzalezlla.faro.ui

/** The top-level screens Faro can show. */
enum class FaroScreen { FIRST_RUN_NAME, FIRST_RUN_OVERLAY, IDLE, VIDEO, MIRROR, MUSIC }

/**
 * Picks the screen to show. An active session always wins (an iPhone may send before
 * the first-run setup is finished); then first-run steps; otherwise the idle screen.
 */
fun resolveScreen(
    nameChosen: Boolean,
    overlayGranted: Boolean,
    overlayStepDone: Boolean,
    videoActive: Boolean,
    mirroring: Boolean,
    audioOnly: Boolean,
    // Back on the music screen: home until something plays again
    musicDismissed: Boolean,
): FaroScreen = when {
    videoActive -> FaroScreen.VIDEO
    mirroring -> FaroScreen.MIRROR
    audioOnly && !musicDismissed -> FaroScreen.MUSIC
    !nameChosen -> FaroScreen.FIRST_RUN_NAME
    !overlayGranted && !overlayStepDone -> FaroScreen.FIRST_RUN_OVERLAY
    else -> FaroScreen.IDLE
}
