package io.github.brunogonzalezlla.faro.ui.components

import android.graphics.Bitmap
import androidx.core.graphics.scale

/**
 * Software blur for API < 31 (no RenderEffect): downscale, then a box blur run three
 * times (close to a gaussian). Cheap enough for one full-screen snapshot on a TV SoC.
 */
fun softwareBlur(src: Bitmap, downscale: Int = 4, radius: Int = 6): Bitmap {
    val w = (src.width / downscale).coerceAtLeast(1)
    val h = (src.height / downscale).coerceAtLeast(1)
    val small = src.copy(Bitmap.Config.ARGB_8888, false).scale(w, h, filter = true)
    val pixels = IntArray(w * h)
    small.getPixels(pixels, 0, w, 0, 0, w, h)
    val tmp = IntArray(w * h)
    repeat(3) {
        boxBlur(pixels, tmp, w, h, radius, horizontal = true)
        boxBlur(tmp, pixels, w, h, radius, horizontal = false)
    }
    return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
}

private fun boxBlur(input: IntArray, output: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) {
    val lines = if (horizontal) h else w
    val len = if (horizontal) w else h
    for (line in 0 until lines) {
        fun idx(i: Int) = if (horizontal) line * w + i else i * w + line
        var a = 0; var rr = 0; var g = 0; var b = 0
        for (i in -r..r) {
            val p = input[idx(i.coerceIn(0, len - 1))]
            a += p ushr 24; rr += (p shr 16) and 0xFF; g += (p shr 8) and 0xFF; b += p and 0xFF
        }
        val n = 2 * r + 1
        for (i in 0 until len) {
            output[idx(i)] = ((a / n) shl 24) or ((rr / n) shl 16) or ((g / n) shl 8) or (b / n)
            val out = input[idx((i - r).coerceIn(0, len - 1))]
            val inn = input[idx((i + r + 1).coerceIn(0, len - 1))]
            a += (inn ushr 24) - (out ushr 24)
            rr += ((inn shr 16) and 0xFF) - ((out shr 16) and 0xFF)
            g += ((inn shr 8) and 0xFF) - ((out shr 8) and 0xFF)
            b += (inn and 0xFF) - (out and 0xFF)
        }
    }
}
