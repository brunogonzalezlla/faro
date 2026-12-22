package io.github.brunogonzalezlla.faro.ui.screens

import io.github.brunogonzalezlla.faro.Prefs
import org.junit.Assert.assertEquals
import org.junit.Test

class AdvancedSettingsTest {
    // audio sync: Automatic (-1), then 0..500 ms in 50 ms steps
    @Test fun rightFromAutomaticStartsAtZero() = assertEquals(0, stepAudioDelay(AUDIO_DELAY_AUTO, +1))
    @Test fun rightAddsFiftyMs() = assertEquals(150, stepAudioDelay(100, +1))
    @Test fun rightStopsAtTheMaximum() = assertEquals(500, stepAudioDelay(500, +1))
    @Test fun leftTakesFiftyMs() = assertEquals(50, stepAudioDelay(100, -1))
    @Test fun leftFromZeroIsAutomatic() = assertEquals(AUDIO_DELAY_AUTO, stepAudioDelay(0, -1))
    @Test fun leftStopsAtAutomatic() = assertEquals(AUDIO_DELAY_AUTO, stepAudioDelay(AUDIO_DELAY_AUTO, -1))
    @Test fun offGridValueSnapsToTheNextStep() = assertEquals(100, stepAudioDelay(70, +1))
    @Test fun offGridValueSnapsToThePreviousStep() = assertEquals(50, stepAudioDelay(70, -1))
    @Test fun largeAdbValueComesBackIntoRange() = assertEquals(500, stepAudioDelay(900, -1))
    @Test fun okCyclesUp() = assertEquals(250, cycleAudioDelay(200))
    @Test fun okWrapsFromTheMaximumToAutomatic() = assertEquals(AUDIO_DELAY_AUTO, cycleAudioDelay(500))

    // mirroring quality: Automatic <-> Compatible (H.264 only); a forced "on" from adb goes back to Automatic
    @Test fun automaticGoesToCompatible() = assertEquals(Prefs.OFF, nextMirroringCodec(Prefs.AUTO))
    @Test fun compatibleGoesToAutomatic() = assertEquals(Prefs.AUTO, nextMirroringCodec(Prefs.OFF))
    @Test fun forcedOnGoesToAutomatic() = assertEquals(Prefs.AUTO, nextMirroringCodec(Prefs.ON))
}
