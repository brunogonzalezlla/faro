package io.github.brunogonzalezlla.faro.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackPlayStatusTest {
    private fun item(tag: String, payload: ByteArray): ByteArray {
        val len = payload.size
        return tag.toByteArray(Charsets.US_ASCII) +
            byteArrayOf((len shr 24).toByte(), (len shr 16).toByte(), (len shr 8).toByte(), len.toByte()) + payload
    }

    // as an iPhone sends it: the names and play status inside an mlit item
    private fun metadata(caps: Int?) = DmapParser.parse(item("mlit",
        item("minm", "Song".toByteArray()) + (caps?.let { item("caps", byteArrayOf(it.toByte())) } ?: byteArrayOf())))

    @Test fun playing() = assertEquals(false, TrackInfo.pausedIn(metadata(1)))

    @Test fun paused() = assertEquals(true, TrackInfo.pausedIn(metadata(2)))

    @Test fun noStatus() = assertEquals(null, TrackInfo.pausedIn(metadata(null)))

    @Test fun theTitleStillReads() = assertEquals("Song", TrackInfo.fromDmap(metadata(2)).title)
}
