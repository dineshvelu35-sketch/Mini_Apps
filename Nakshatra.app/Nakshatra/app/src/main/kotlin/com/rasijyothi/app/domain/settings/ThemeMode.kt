// pure-kotlin: no Android imports; compiled and tested in the sandbox (tools/sandbox/run_jvm_tests.sh).
package com.rasijyothi.app.domain.settings

/** Light/dark preference. [storageValue] is what DataStore persists; never rename it. */
enum class ThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        /** Unknown or missing values fall back to following the system setting. */
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}
