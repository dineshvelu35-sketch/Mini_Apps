// pure-kotlin: no Android imports; compiled and tested in the sandbox (tools/sandbox/run_jvm_tests.sh).
package com.rasijyothi.app.domain.settings

/**
 * Settings persisted in DataStore.
 *
 * The UI language is deliberately not stored here: Android's per-app locale API
 * (AppCompatDelegate.setApplicationLocales) is the single source of truth, so a change made in
 * Android 13+ system settings and a change made inside the app can never disagree.
 * [initialLanguageApplied] only records that the Tamil default was applied once on first launch.
 */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val initialLanguageApplied: Boolean = false,
)
