package com.rasijyothi.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rasijyothi.app.domain.settings.AppSettings
import com.rasijyothi.app.domain.settings.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nakshatra_settings",
)

/** Reads and writes [AppSettings] in a Preferences DataStore file on the device. */
class SettingsRepository(private val context: Context) {

    private val store: DataStore<Preferences>
        get() = context.settingsDataStore

    val settings: Flow<AppSettings> = store.data
        .catch { error ->
            // A corrupt or unreadable file must not crash the app: fall back to defaults.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs -> prefs.toAppSettings() }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { prefs -> prefs[Keys.THEME_MODE] = mode.storageValue }
    }

    suspend fun markInitialLanguageApplied() {
        store.edit { prefs -> prefs[Keys.INITIAL_LANGUAGE_APPLIED] = true }
    }

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        themeMode = ThemeMode.fromStorage(this[Keys.THEME_MODE]),
        initialLanguageApplied = this[Keys.INITIAL_LANGUAGE_APPLIED] ?: false,
    )

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val INITIAL_LANGUAGE_APPLIED = booleanPreferencesKey("initial_language_applied")
    }
}
