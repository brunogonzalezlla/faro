package io.github.brunogonzalezlla.faro.renderer

import androidx.media3.common.PlaybackException
import io.github.brunogonzalezlla.faro.renderer.DecoderAttempt.HARDWARE
import io.github.brunogonzalezlla.faro.renderer.DecoderAttempt.HARDWARE_CAPPED
import io.github.brunogonzalezlla.faro.renderer.DecoderAttempt.SOFTWARE_CAPPED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DecoderFallbackTest {

    private val decoding = PlaybackException.ERROR_CODE_DECODING_FAILED

    @Test fun landscapeFailureRetriesHardwareCapped() =
        assertEquals(HARDWARE_CAPPED, nextDecoderAttempt(HARDWARE, decoding, width = 1920, height = 1080))

    @Test fun portraitFailureGoesStraightToSoftware() =
        assertEquals(SOFTWARE_CAPPED, nextDecoderAttempt(HARDWARE, decoding, width = 720, height = 1280))

    @Test fun cappedHardwareFailureGoesToSoftware() =
        assertEquals(SOFTWARE_CAPPED, nextDecoderAttempt(HARDWARE_CAPPED, decoding, width = 1280, height = 720))

    @Test fun softwareFailureGivesUp() =
        assertNull(nextDecoderAttempt(SOFTWARE_CAPPED, decoding, width = 720, height = 1280))

    @Test fun decoderInitFailureAlsoRetries() = assertEquals(
        HARDWARE_CAPPED,
        nextDecoderAttempt(HARDWARE, PlaybackException.ERROR_CODE_DECODER_INIT_FAILED, width = 1920, height = 1080),
    )

    @Test fun unknownSizeIsTreatedAsLandscape() =
        assertEquals(HARDWARE_CAPPED, nextDecoderAttempt(HARDWARE, decoding, width = -1, height = -1))

    @Test fun networkErrorDoesNotRetry() = assertNull(
        nextDecoderAttempt(HARDWARE, PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS, width = 1920, height = 1080),
    )

    @Test fun onlySoftwareDecodersAreKeptWhenThereAreAny() = assertEquals(
        listOf("sw1", "sw2"),
        softwareOnlyIfAny(listOf("hw1", "sw1", "hw2", "sw2")) { it.startsWith("sw") },
    )

    @Test fun hardwareListIsKeptWhenThereIsNoSoftwareDecoder() = assertEquals(
        listOf("hw1"),
        softwareOnlyIfAny(listOf("hw1")) { false },
    )

    @Test fun androidOmxDecoderIsSoftwareEvenWhenNotFlagged() =
        assertTrue(isSoftwareDecoder("OMX.google.h264.decoder", flaggedSoftwareOnly = false))

    @Test fun androidCodec2DecoderIsSoftware() =
        assertTrue(isSoftwareDecoder("c2.android.avc.decoder", flaggedSoftwareOnly = false))

    @Test fun vendorDecoderIsHardware() =
        assertFalse(isSoftwareDecoder("OMX.MS.AVC.Decoder", flaggedSoftwareOnly = false))

    @Test fun flaggedDecoderIsSoftware() =
        assertTrue(isSoftwareDecoder("OMX.vendor.sw.decoder", flaggedSoftwareOnly = true))

    @Test fun onlyHardwareFullIsUncapped() {
        assertFalse(HARDWARE.capped)
        assertTrue(HARDWARE_CAPPED.capped)
        assertTrue(SOFTWARE_CAPPED.capped)
    }

    @Test fun onlySoftwareAttemptUsesSoftwareDecoders() {
        assertFalse(HARDWARE.software)
        assertFalse(HARDWARE_CAPPED.software)
        assertTrue(SOFTWARE_CAPPED.software)
    }
}
