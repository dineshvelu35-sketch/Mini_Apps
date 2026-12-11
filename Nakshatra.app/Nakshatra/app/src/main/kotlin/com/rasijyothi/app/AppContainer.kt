package com.rasijyothi.app

import android.content.Context
import com.rasijyothi.app.data.db.AppDatabase
import com.rasijyothi.app.data.settings.SettingsRepository

/**
 * Manual dependency container (locked decision: no Hilt). One instance lives in [NakshatraApp].
 */
class AppContainer(context: Context) {

    private val appContext: Context = context.applicationContext

    val settingsRepository: SettingsRepository = SettingsRepository(appContext)

    /** Opened lazily: nothing in M1 reads it at startup. */
    val database: AppDatabase by lazy { AppDatabase.build(appContext) }
}
