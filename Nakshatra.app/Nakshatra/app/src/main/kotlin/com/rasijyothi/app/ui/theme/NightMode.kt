package com.rasijyothi.app.ui.theme

import androidx.appcompat.app.AppCompatDelegate
import com.rasijyothi.app.domain.settings.ThemeMode

/** Maps the stored preference to AppCompat's night mode, which drives resources and Compose. */
fun ThemeMode.toNightMode(): Int = when (this) {
    ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
    ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
}
