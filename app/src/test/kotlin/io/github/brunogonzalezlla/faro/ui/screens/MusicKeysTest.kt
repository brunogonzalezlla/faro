package io.github.brunogonzalezlla.faro.ui.screens

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicKeysTest {
    @Test fun okTogglesPlayback() {
        assertEquals(MusicKeyAction.TOGGLE, musicKeyAction(KeyEvent.KEYCODE_DPAD_CENTER))
        assertEquals(MusicKeyAction.TOGGLE, musicKeyAction(KeyEvent.KEYCODE_ENTER))
    }

    @Test fun arrowsSkip() {
        assertEquals(MusicKeyAction.NEXT, musicKeyAction(KeyEvent.KEYCODE_DPAD_RIGHT))
        assertEquals(MusicKeyAction.PREVIOUS, musicKeyAction(KeyEvent.KEYCODE_DPAD_LEFT))
    }

    @Test fun backAndMediaKeysPassThrough() {
        // Back leaves the screen; media keys already reach the media session
        for (k in listOf(KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_DPAD_UP)) {
            assertEquals(MusicKeyAction.PASS, musicKeyAction(k))
        }
    }
}
