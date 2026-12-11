package com.rasijyothi.app.data.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.rasijyothi.app.domain.settings.AppLanguage

/**
 * Thin wrapper over Android's per-app language API.
 * On Android 13+ the system stores the choice (and shows it in system settings via
 * res/xml/locales_config.xml); on API 26–32 AppCompat stores it, because the manifest enables
 * `autoStoreLocales` on AppLocalesMetadataHolderService.
 */
object LanguageController {

    /** Switches the UI language at runtime; open activities are recreated by the framework. */
    fun apply(language: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }

    /** Language tags currently set for this app; empty means "follow the system language". */
    fun currentTags(): String = AppCompatDelegate.getApplicationLocales().toLanguageTags()
}
