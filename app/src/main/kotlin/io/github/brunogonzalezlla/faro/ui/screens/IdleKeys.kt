package io.github.brunogonzalezlla.faro.ui.screens

import android.view.KeyEvent

/** What a remote key does on the waiting screen, where nothing is focused until the owner asks. */
enum class IdleKeyAction { FOCUS_GEAR, UNFOCUS_GEAR, PASS }

private val NAVIGATION_KEYS = setOf(
    KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT,
    KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
)

/**
 * The first arrow (or OK) only reveals the selection on the settings gear; Back hides it again,
 * and with nothing selected Back passes through so the app closes as usual.
 */
fun idleKeyAction(keyCode: Int, gearFocused: Boolean): IdleKeyAction = when {
    !gearFocused && keyCode in NAVIGATION_KEYS -> IdleKeyAction.FOCUS_GEAR
    gearFocused && keyCode == KeyEvent.KEYCODE_BACK -> IdleKeyAction.UNFOCUS_GEAR
    else -> IdleKeyAction.PASS
}
