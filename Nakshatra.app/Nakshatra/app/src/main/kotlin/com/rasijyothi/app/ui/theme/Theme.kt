package com.rasijyothi.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat
import com.rasijyothi.app.domain.settings.AppLanguage

/**
 * App theme. [darkTheme] reads the activity configuration, which AppCompat overrides when the
 * user picks Light or Dark in settings (see [toNightMode]); "Follow system" leaves it alone.
 */
@Composable
fun NakshatraTheme(
    language: AppLanguage,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val typography = remember(language) { typographyFor(language) }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = typography,
        content = content,
    )
}

/** The language Android is showing strings in right now (per-app locale or system locale). */
@Composable
fun currentAppLanguage(): AppLanguage {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]
    return AppLanguage.effective(locale?.toLanguageTag())
}
