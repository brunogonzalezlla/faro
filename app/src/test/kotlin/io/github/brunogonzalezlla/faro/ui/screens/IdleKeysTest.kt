package io.github.brunogonzalezlla.faro.ui.screens

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class IdleKeysTest {
    @Test fun upFocusesGear() = assertEquals(IdleKeyAction.FOCUS_GEAR, idleKeyAction(KeyEvent.KEYCODE_DPAD_UP, gearFocused = false))
    @Test fun downFocusesGear() = assertEquals(IdleKeyAction.FOCUS_GEAR, idleKeyAction(KeyEvent.KEYCODE_DPAD_DOWN, gearFocused = false))
    @Test fun leftFocusesGear() = assertEquals(IdleKeyAction.FOCUS_GEAR, idleKeyAction(KeyEvent.KEYCODE_DPAD_LEFT, gearFocused = false))
    @Test fun rightFocusesGear() = assertEquals(IdleKeyAction.FOCUS_GEAR, idleKeyAction(KeyEvent.KEYCODE_DPAD_RIGHT, gearFocused = false))
    @Test fun centerFocusesGear() = assertEquals(IdleKeyAction.FOCUS_GEAR, idleKeyAction(KeyEvent.KEYCODE_DPAD_CENTER, gearFocused = false))
    @Test fun backUnfocusesFocusedGear() = assertEquals(IdleKeyAction.UNFOCUS_GEAR, idleKeyAction(KeyEvent.KEYCODE_BACK, gearFocused = true))
    @Test fun backWithNothingFocusedPasses() = assertEquals(IdleKeyAction.PASS, idleKeyAction(KeyEvent.KEYCODE_BACK, gearFocused = false))
    @Test fun arrowOnFocusedGearPasses() = assertEquals(IdleKeyAction.PASS, idleKeyAction(KeyEvent.KEYCODE_DPAD_LEFT, gearFocused = true))
    @Test fun mediaKeyPasses() = assertEquals(IdleKeyAction.PASS, idleKeyAction(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, gearFocused = false))
}
