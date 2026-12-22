package io.github.brunogonzalezlla.faro.renderer

import androidx.media3.common.PlaybackException

// The MStar AVC decoder on the MiTV-MOOQ1 rejects streams it claims to support: every portrait
// size, and some 1080p landscape encodes (X/Twitter's High@5.0). It plays smaller landscape
// variants fine, and the software decoder keeps up with up to 720p. So a failed start steps down:
// landscape -> hardware at <= 720p -> software at <= 720p; portrait -> software at <= 720p.

enum class DecoderAttempt(val software: Boolean, val capped: Boolean) {
    HARDWARE(software = false, capped = false),
    HARDWARE_CAPPED(software = false, capped = true),
    SOFTWARE_CAPPED(software = true, capped = true),
}

data class VideoSizeCap(val maxWidth: Int, val maxHeight: Int)

/** 720p either way round; a 1280x1280 box keeps both orientations of it. */
val CAPPED_VIDEO_SIZE = VideoSizeCap(maxWidth = 1280, maxHeight = 1280)

private val DECODER_ERRORS = setOf(
    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
)

/** What to try after [current] failed with [errorCode] on a [width]x[height] video; null = give up. */
fun nextDecoderAttempt(current: DecoderAttempt, errorCode: Int, width: Int, height: Int): DecoderAttempt? {
    if (errorCode !in DECODER_ERRORS) return null
    val portrait = height > width
    return when (current) {
        DecoderAttempt.HARDWARE -> if (portrait) DecoderAttempt.SOFTWARE_CAPPED else DecoderAttempt.HARDWARE_CAPPED
        DecoderAttempt.HARDWARE_CAPPED -> DecoderAttempt.SOFTWARE_CAPPED
        DecoderAttempt.SOFTWARE_CAPPED -> null
    }
}

/**
 * Software decoders only, when there are any. Keeping the hardware ones as a fallback is not
 * enough: ExoPlayer re-sorts the list by declared format support and picks the hardware one again.
 */
fun <T> softwareOnlyIfAny(decoders: List<T>, isSoftware: (T) -> Boolean): List<T> =
    decoders.filter(isSoftware).ifEmpty { decoders }

/**
 * Android's own decoders, by name as well as by flag: some vendors (the MiTV-MOOQ1) leave
 * OMX.google.h264.decoder unflagged, so MediaCodecInfo.softwareOnly alone misses it.
 */
fun isSoftwareDecoder(name: String, flaggedSoftwareOnly: Boolean): Boolean =
    flaggedSoftwareOnly || name.startsWith("OMX.google.") || name.startsWith("c2.android.")
