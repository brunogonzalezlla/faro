package io.github.brunogonzalezlla.faro

/** Rules for the receiver name the user types (it becomes the mDNS service name). */
object NameRules {
    /**
     * DNS-SD instance names are limited to 63 bytes of UTF-8, and the music service is announced
     * as "<12 hex digits>@<name>", which leaves 50 for the name.
     */
    const val MAX_UTF8_BYTES = 50

    private val WHITESPACE = Regex("\\s+")

    /** Trims and collapses whitespace, truncates to [MAX_UTF8_BYTES]; null if nothing is left. */
    fun sanitize(input: String): String? {
        val collapsed = input.trim().replace(WHITESPACE, " ")
        if (collapsed.isEmpty()) return null
        val out = StringBuilder()
        var bytes = 0
        var i = 0
        while (i < collapsed.length) {
            val cp = collapsed.codePointAt(i)
            val cpBytes = String(Character.toChars(cp)).toByteArray(Charsets.UTF_8).size
            if (bytes + cpBytes > MAX_UTF8_BYTES) break
            out.appendCodePoint(cp)
            bytes += cpBytes
            i += Character.charCount(cp)
        }
        return out.toString().trimEnd().ifEmpty { null }
    }
}
