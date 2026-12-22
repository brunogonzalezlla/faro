package io.github.brunogonzalezlla.faro

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppLanguageTest {
    @Test fun autoGoesToSpanish() = assertEquals("es", nextLanguage("auto"))
    @Test fun spanishGoesToEnglish() = assertEquals("en", nextLanguage("es"))
    @Test fun englishGoesBackToAuto() = assertEquals("auto", nextLanguage("en"))
    @Test fun unknownGoesToAuto() = assertEquals("auto", nextLanguage("xx"))
    @Test fun autoFollowsTheSystem() = assertNull(appLocale("auto"))
    @Test fun spanishLocale() = assertEquals("es", appLocale("es")!!.language)
    @Test fun englishLocale() = assertEquals("en", appLocale("en")!!.language)
    @Test fun unknownFollowsTheSystem() = assertNull(appLocale("xx"))
}
