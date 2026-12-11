# Architecture

## Modules (locked: exactly two)
- `:engine` — pure Kotlin/JVM. All astronomy, Panchangam, Jathagam, Dasha, Porutham and the
  rules-engine core live here so they compile and test on any JVM. It must never import Android
  code (`tools/check_structure.py` enforces this).
- `:app` — Android: Compose UI, Room, DataStore, widgets, notifications, resources. Feature areas
  are packages, not modules.

## Layers inside :app
`ui` → `domain` → `data` → `:engine`. ViewModels are created with `viewModelFactory` and get their
dependencies from `AppContainer` (manual DI, no Hilt), which lives in `NakshatraApp`.
Files whose first line says `pure-kotlin` have no Android imports and are also compiled and tested
in environments without the Android SDK.

## Settings and language
- DataStore (`SettingsRepository`) stores the theme mode and a first-run flag.
- The UI language is stored by Android's per-app locale API through AppCompat
  (`LanguageController`): the system keeps it on Android 13+ (and shows the app in system language
  settings via `res/xml/locales_config.xml`); AppCompat keeps it on API 26–32
  (`autoStoreLocales`). One source of truth means the in-app picker and system settings never
  disagree. On first launch Tamil is applied unless a per-app language already exists.
- Theme: the stored mode is applied with `AppCompatDelegate.setDefaultNightMode`, so resources,
  system-bar icons and Compose (`isSystemInDarkTheme`) all follow it.
- Typography follows the UI language's script, using the bundled Noto Sans font for that script.

## Database
Room `AppDatabase`, version 2. Each version's schema is exported to `app/schemas/`. Migrations
keep their SQL in `MigrationSql` (plain Kotlin) and are tested twice: on real SQLite by
`tools/check_migration_sql.py`, and in `MigrationTest`, which builds the old database from its
exported schema and opens it with the real Room database so Room validates the result. Destructive
migrations are never enabled.

## CI
`.github/workflows/android-build.yml`: a fast `checks` job (structure, translations, migration SQL,
contrast, actionlint) and a `build` job (fonts, unit tests, debug APK, aapt2 inspection,
permission gate, delivery and source zips, artifacts).
