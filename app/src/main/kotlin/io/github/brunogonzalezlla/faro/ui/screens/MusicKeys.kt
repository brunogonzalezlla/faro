package io.github.brunogonzalezlla.faro.ui.screens

import android.view.KeyEvent

/** What a remote key does on the music screen. */
enum class MusicKeyAction { TOGGLE, NEXT, PREVIOUS, PASS }

/**
 * OK pauses or resumes and the side arrows skip, for remotes without media keys. Back and the
 * media keys pass through: the screen's BackHandler pauses the music and goes home, and media keys
 * reach the media session.
 */
fun musicKeyAction(keyCode: Int): MusicKeyAction = when (keyCode) {
    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> MusicKeyAction.TOGGLE
    KeyEvent.KEYCODE_DPAD_RIGHT -> MusicKeyAction.NEXT
    KeyEvent.KEYCODE_DPAD_LEFT -> MusicKeyAction.PREVIOUS
    else -> MusicKeyAction.PASS
}
