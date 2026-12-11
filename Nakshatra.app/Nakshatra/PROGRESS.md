# Nakshatra — PROGRESS

Single source of truth for what is done. Updated at the end of every session.

**Last session:** 11 Dec 2026, milestone **M1 Foundation**.
**Next session:** `Continue with M2` (read "Before M2" below first).

## Milestones

| M | Name | Status | Notes |
|---|------|--------|-------|
| M1 | Foundation | **DONE** (sandbox-verified) | Android/Compose code is written but has never been compiled; its first compile is your first GitHub Actions run. |
| M2 | Astronomy and Panchangam engine | NOT STARTED | Needs network or the old Phase 1 ZIP; see "Before M2". |
| M3 | Core astrology | NOT STARTED | |
| M4 | Rules engine, content, horoscope | NOT STARTED | `tools/validate_translations.py` already exists; M4 extends it to content. |
| M5 | Personal features | NOT STARTED | Room `profiles` table (v2) is ready for it. |
| M6 | Remaining modules | NOT STARTED | |
| M7 | Device features | NOT STARTED | Manifest already declares POST_NOTIFICATIONS and RECEIVE_BOOT_COMPLETED. |
| M8 | Verification and polish | NOT STARTED | |

## M1 detail

| Item | Status | Evidence |
|------|--------|----------|
| Gradle project with exactly `:app` and `:engine`; version catalog | DONE | `settings.gradle.kts`, `gradle/libs.versions.toml`; `check_structure.py` OK |
| Gradle wrapper 8.14.3 | DONE | Generated offline from the local Gradle 8.14.3 distribution; `gradle-wrapper.jar` sha256 `7d3a4ac4de1c32b59bc6a4eb8ecb8e612ccd0cf1ae1e99f66902da64df296172` |
| `:engine` is pure Kotlin/JVM | DONE | No Android plugin or imports (enforced by `check_structure.py`); `CoverageYears` + test |
| Compose theme: maroon/purple/gold/cream; light, dark, follow-system | DONE, uncompiled | `ui/theme/*`; `check_contrast.py`: 32/32 text pairs ≥ 4.5:1 |
| Bottom navigation: Home, Horoscope, Panchangam, Jathagam, More | DONE, uncompiled | `NakshatraAppRoot.kt`; `TopLevelRouteTest` 3/3 |
| Screens | DONE, uncompiled | Home: real date in UI language, coverage, privacy note, disclaimer. More: real language + theme settings, About. Horoscope / Panchangam / Jathagam: labelled "Coming in M4 / M2 / M5", no invented data. |
| Room skeleton with a real migration test | DONE; Robolectric test not yet run | `AppDatabase` v2, `ProfileEntity`, `ProfileDao`, `MIGRATION_1_2`, `schemas/.../1.json`. `check_migration_sql.py` OK on real SQLite; `MigrationSqlTest` 2/2; `MigrationTest` (2 Robolectric tests) runs in CI |
| DataStore settings | DONE, uncompiled | `SettingsRepository` (theme, first-run flag); `SettingsModelTest` 6/6 |
| Strings in 6 languages | DONE (AI-drafted, unreviewed) | `validate_translations.py`: 29 keys × 6 languages, 0 errors, 0 warnings |
| Noto fonts wired | PARTIAL | Code and `res/font` names wired; the TTF files are downloaded by CI (`tools/fetch_fonts.py`) because this sandbox has no network |
| Runtime locale switching | DONE, uncompiled | AppCompat per-app locales, `locales_config.xml`, `autoStoreLocales`; Tamil applied on first launch |
| CI workflow (Part 4) | DONE, never run | `.github/workflows/android-build.yml`; `check_workflow.py` OK (YAML, pins, no secrets, `bash -n`, step order); actionlint runs in the CI `checks` job |
| No INTERNET permission | DONE | `check_structure.py` (manifest) + CI gate on the built APK (`check_permissions.py`, tested with a fake badging file) |
| PROGRESS.md, README, docs | DONE | this file, `README.md`, `BUILD-INFO.md`, `KNOWN-LIMITATIONS.md`, `CONTENT-REVIEW.md`, `docs/ARCHITECTURE.md` |

### Tests actually run in the sandbox (11 Dec 2026)

- `python3 tools/sandbox/run_jvm_tests.py` → **OK (13 tests)**, JUnit 4.13.2, Kotlin 2.0.21 compiler:
  `CoverageYearsTest` 2, `MigrationSqlTest` 2, `SettingsModelTest` 6, `TopLevelRouteTest` 3.
- `tools/check_structure.py --allow-missing-fonts` → OK (36 Kotlin files, 119 reviewed external imports).
- `tools/validate_translations.py` → OK. `tools/check_migration_sql.py` → OK. `tools/check_contrast.py` → OK.
  `tools/check_workflow.py` → OK.
- Fault injection: 8 deliberate faults (INTERNET permission, missing string, bad import, unreviewed API,
  Android import in engine, Android plugin in engine, missing Tamil key, migration missing an index)
  → all 8 caught.

### Written but not run here

- `MigrationTest` (Robolectric, 2 tests) and the Gradle runs of all JVM tests: CI only.
- Everything Compose/Android: no Android SDK or Maven access in the sandbox.

## Before M2

M2 must produce golden data (Part 1 says pyswisseph + astropy) and an accurate ephemeris. This
sandbox currently has **no network at all**, so `pip install` fails. Choose one before the M2 session:

1. Allow network for Claude's workspace (pypi.org and GitHub; for the JPL-derived engine also
   ssd.jpl.nasa.gov) and start a new chat. Recommended.
2. Attach the previous Phase 1 ZIP: its JPL DE441 state vectors and validation data can be re-used
   as inputs while the code is rewritten.

## Open decisions

- Final applicationId (currently `com.rasijyothi.app`) before any Play Store upload.
- Panchangam screen: the master prompt gives M2 only the engine; this build labels the tab "M2" and
  proposes wiring a minimal daily screen (default city until M5's location search) at the end of M2.
- Who reviews the five translations (see CONTENT-REVIEW.md).
