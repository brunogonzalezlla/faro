package io.github.brunogonzalezlla.faro

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.core.os.ConfigurationCompat
import java.util.Locale

private val LANGUAGE_ORDER = listOf(Prefs.LANG_AUTO, Prefs.LANG_ES, Prefs.LANG_EN)

/** The value the Language row moves to next: Automatic → Español → English → Automatic. */
fun nextLanguage(current: String): String {
    val i = LANGUAGE_ORDER.indexOf(current)
    return if (i < 0) Prefs.LANG_AUTO else LANGUAGE_ORDER[(i + 1) % LANGUAGE_ORDER.size]
}

/** The locale the owner chose, or null to follow the TV. */
fun appLocale(pref: String): Locale? = when (pref) {
    Prefs.LANG_ES -> Locale.forLanguageTag("es")
    Prefs.LANG_EN -> Locale.forLanguageTag("en")
    else -> null
}

/**
 * Wraps a base context with the chosen language (activity and service `attachBaseContext`).
 * The default locale follows too, so names built with `Locale.getDefault()` match the UI.
 */
fun Context.withAppLanguage(): Context {
    val locale = appLocale(getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE)[Prefs.LANGUAGE])
    if (locale == null) {
        // back to Automatic: undo an earlier override of the default locale
        ConfigurationCompat.getLocales(Resources.getSystem().configuration)[0]?.let(Locale::setDefault)
        return this
    }
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration).apply { setLocale(locale) }
    return createConfigurationContext(config)
}
