package io.github.brunogonzalezlla.faro

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NameRulesTest {
    @Test fun blankNameRejected() {
        assertNull(NameRules.sanitize("   "))
        assertNull(NameRules.sanitize(""))
    }

    @Test fun nameTrimmed() {
        assertEquals("Salón", NameRules.sanitize("  Salón  "))
    }

    @Test fun innerWhitespaceCollapsed() {
        assertEquals("Mi tele", NameRules.sanitize("Mi \t  tele"))
    }

    /** The music service is announced as "<12 hex digits>@<name>", which must fit in 63 bytes. */
    @Test fun nameTruncatedTo50Utf8Bytes() {
        val name = NameRules.sanitize("ñ".repeat(40))!!
        assertEquals("ñ".repeat(25), name)
        assertEquals(50, name.toByteArray(Charsets.UTF_8).size)
    }

    @Test fun truncationKeepsWholeEmoji() {
        // 4-byte code point (surrogate pair) must not be split
        val name = NameRules.sanitize("a".repeat(48) + "📺")!!
        assertEquals("a".repeat(48), name)
    }

    @Test fun truncationDoesNotLeaveTrailingSpace() {
        assertEquals("a".repeat(49), NameRules.sanitize("a".repeat(49) + " bc"))
    }
}
