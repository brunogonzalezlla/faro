package io.github.brunogonzalezlla.faro.service

import org.junit.Assert.assertEquals
import org.junit.Test

class VideoTitleTest {
    @Test fun `the stream's own title comes first`() =
        assertEquals("Trailer", videoTitle(stream = "Trailer", track = "Clip", trackBefore = "Song"))

    @Test fun `music from before the video never names it`() =
        assertEquals("", videoTitle(stream = "", track = "Song", trackBefore = "Song"))

    @Test fun `a title that came with the video's sound does`() =
        assertEquals("Clip", videoTitle(stream = "", track = "Clip", trackBefore = "Song"))
}
