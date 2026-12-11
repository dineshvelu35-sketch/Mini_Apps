# Nakshatra

Fully offline, Tamil-first Indian astrology app for Android (Tamil, English, Telugu, Hindi,
Malayalam, Kannada; coverage 2027–2076). No internet permission, no accounts, ads or analytics.
Interpretations are shown as traditional belief, not scientifically established.

**Status:** M1 Foundation done (see [PROGRESS.md](PROGRESS.md)). No astronomy yet.

## Get an APK (GitHub Actions)
1. Create a GitHub repository (for example `Nakshatra`) and push this folder to `main`.
2. Open the repository's **Actions** tab; the "Android build" workflow runs on every push.
3. When it finishes, download the artifacts from the run page:
   - `Astrology-App-APK` → `Astrology-App-Delivery.zip` with the debug APK, README.txt,
     BUILD-INFO.txt, TEST-REPORT.txt and SHA256SUMS.txt
   - `Astrology-App-Source` → the source that was built (git-tracked files)
   - `Astrology-App-Test-Reports` → test reports, generated Room schemas, font checksums
4. Install the APK on an Android 8.0+ phone (allow "Install unknown apps" when asked).

The workflow fails if the APK ever requests `android.permission.INTERNET` or any permission
outside the allowlist.

## Build locally
See [BUILD-INFO.md](BUILD-INFO.md#building-locally-android-studio).

## Layout
```
app/      Android app: Compose UI, Room, DataStore, resources (feature areas are packages)
  src/main/kotlin/com/rasijyothi/app/
    ui/        theme, navigation, components, one package per tab
    data/      settings (DataStore, per-app language), db (Room)
    domain/    plain-Kotlin models shared by UI and data
  schemas/   exported Room schemas (one JSON per database version)
engine/   pure Kotlin/JVM calculation module (astronomy from M2); no Android dependencies
tools/    checks and helpers (all Python standard library unless noted)
docs/     architecture notes
```

## Tools
| Script | What it does |
|--------|--------------|
| `tools/check_structure.py` | Every import, resource reference, manifest class, permission and Gradle alias resolves; engine stays pure JVM; files < 400 lines |
| `tools/validate_translations.py` | All UI strings present and well-formed in 6 languages |
| `tools/check_migration_sql.py` | Runs the Room migration on real SQLite and compares with the entity |
| `tools/check_contrast.py` | WCAG AA contrast of every theme colour pair |
| `tools/check_workflow.py` | Offline check of the CI workflow (needs PyYAML) |
| `tools/fetch_fonts.py` | Downloads the bundled Noto Sans fonts and OFL licences |
| `tools/check_permissions.py` | CI gate on the built APK's permissions |
| `tools/ci/make_delivery.py` | Builds the delivery folder in CI |
| `tools/sandbox/run_jvm_tests.py` | Compiles and runs the plain-JVM tests without Gradle |

## Documents
[PROGRESS.md](PROGRESS.md) · [KNOWN-LIMITATIONS.md](KNOWN-LIMITATIONS.md) ·
[BUILD-INFO.md](BUILD-INFO.md) · [CONTENT-REVIEW.md](CONTENT-REVIEW.md) ·
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

## Licences
Code: to be decided by the owner. Fonts: Noto Sans family, SIL Open Font License 1.1 (licence files
are copied to `app/src/main/assets/licenses/` by `tools/fetch_fonts.py`).
