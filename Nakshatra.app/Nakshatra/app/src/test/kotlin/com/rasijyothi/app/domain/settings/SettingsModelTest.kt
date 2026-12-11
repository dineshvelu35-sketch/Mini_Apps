// pure-kotlin test: runs on a plain JVM (sandbox) and under Gradle.
package com.rasijyothi.app.domain.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsModelTest {

    @Test
    fun sixLanguages_tamilFirstAndDefault() {
        assertEquals(listOf("ta", "en", "te", "hi", "ml", "kn"), AppLanguage.entries.map { it.tag })
        assertEquals(AppLanguage.TAMIL, AppLanguage.DEFAULT)
    }

    @Test
    fun fromTag_acceptsRegionAndUnderscoreForms() {
        assertEquals(AppLanguage.TAMIL, AppLanguage.fromTag("ta-IN"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromTag("hi_IN"))
        assertEquals(AppLanguage.KANNADA, AppLanguage.fromTag(" KN "))
        assertNull(AppLanguage.fromTag("fr"))
        assertNull(AppLanguage.fromTag(""))
        assertNull(AppLanguage.fromTag(null))
    }

    @Test
    fun effective_unsupportedLocaleShowsEnglishResources() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.effective("fr-FR"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.effective(null))
        assertEquals(AppLanguage.MALAYALAM, AppLanguage.effective("ml-IN"))
    }

    @Test
    fun nativeNamesAreDistinctAndNonBlank() {
        val names = AppLanguage.entries.map { it.nativeName }
        assertEquals(names.size, names.toSet().size)
        assertFalse(names.any { it.isBlank() })
    }

    @Test
    fun themeMode_roundTripsAndDefaultsToSystem() {
        ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromStorage(it.storageValue)) }
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage("sepia"))
    }

    @Test
    fun appSettingsDefaults() {
        val defaults = AppSettings()
        assertEquals(ThemeMode.SYSTEM, defaults.themeMode)
        assertFalse(defaults.initialLanguageApplied)
    }
}
