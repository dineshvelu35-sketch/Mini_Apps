package com.rasijyothi.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.rasijyothi.app.data.settings.LanguageController
import com.rasijyothi.app.domain.settings.AppLanguage
import com.rasijyothi.app.ui.theme.toNightMode
import kotlinx.coroutines.runBlocking

class NakshatraApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        applyStartupSettings()
    }

    /**
     * Applies theme and first-run language before any activity is created, so the first frame
     * is already correct. This is one small blocking read of the DataStore file at startup.
     */
    private fun applyStartupSettings() {
        val repository = container.settingsRepository
        val settings = runBlocking { repository.current() }

        AppCompatDelegate.setDefaultNightMode(settings.themeMode.toNightMode())

        if (!settings.initialLanguageApplied) {
            // First launch: Tamil by default, unless the system already holds a per-app
            // language for us (for example restored by a device transfer on Android 13+).
            if (LanguageController.currentTags().isEmpty()) {
                LanguageController.apply(AppLanguage.DEFAULT)
            }
            runBlocking { repository.markInitialLanguageApplied() }
        }
    }
}
