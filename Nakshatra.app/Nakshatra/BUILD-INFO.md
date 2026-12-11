# Build information

## Sandbox environment check (11 Dec 2026, M1 session)

| Check | Result |
|-------|--------|
| `curl` services.gradle.org, dl.google.com, repo.maven.apache.org, raw.githubusercontent.com, pypi.org | All refused by the sandbox proxy (HTTP 403). Network for Bash is off for this account. |
| Java | OpenJDK 21.0.13 |
| Gradle | 8.14.3 installed at /opt/gradle (contains the Kotlin 2.0.21 compiler and JUnit 4.13.2 jars) |
| Python | 3.13 with numpy and PyYAML; **no** pyswisseph, astropy, yamllint or actionlint |
| Android SDK | not available |

Consequences: Gradle cannot resolve plugins or dependencies here, so no Gradle build and no APK in
the sandbox. Pure Kotlin code is compiled and tested with the local Kotlin compiler
(`tools/sandbox/run_jvm_tests.py`); everything else is checked by the scripts in `tools/`. The APK
is built by GitHub Actions.

## Gradle wrapper
Generated offline: `gradle wrapper --gradle-version 8.14.3 --distribution-type bin` using the local
Gradle 8.14.3 install, so `gradle-wrapper.jar` is the genuine jar shipped in that distribution
(sha256 `7d3a4ac4de1c32b59bc6a4eb8ecb8e612ccd0cf1ae1e99f66902da64df296172`). CI's
`gradle/actions/setup-gradle` validates it against Gradle's published checksums.

## Toolchain (pinned in gradle/libs.versions.toml)

| Component | Version | Why |
|-----------|---------|-----|
| compileSdk / targetSdk / minSdk | 36 / 36 / 26 | Google Play has required targetSdk 36 for new apps and updates since 31 Aug 2026 (Play Console Help, "Target API level requirements"). |
| Android Gradle Plugin | 8.13.2 | Newest 8.x line; supports API 36 (AGP 8.13 release notes); 8.13.2 adds Kotlin 2.3 support via R8 8.13.19. Avoids the AGP 9 migration (built-in Kotlin, new DSL) for now. |
| Gradle | 8.14.3 | AGP 8.13 needs ≥ 8.13; 8.14.3 matches the local install used to generate the wrapper. |
| JDK | 17 (CI) | Locked decision; AGP 8.x minimum. |
| Kotlin / Compose compiler plugin | 2.3.10 | Same AGP 8.13.2 + Kotlin 2.3.10 + KSP 2.3.6 combination Firefox for Android 149 builds with. |
| KSP | 2.3.6 | KSP 2.3.x is independent of the Kotlin version (KSP2 only). |
| Compose BOM | 2025.12.00 | Compose 1.10, Material 3 1.4; released while API 36 was current, so no compileSdk 37 requirement. |
| activity-compose | 1.12.4 | |
| core-ktx / appcompat | 1.17.0 / 1.7.1 | AppCompat provides per-app locales and night mode on API 26–32. |
| lifecycle | 2.10.0 | Stable Nov 2025. |
| navigation-compose | 2.9.6 | Stable Nov 2025. |
| Room | 2.8.4 | Stable Nov 2025; KSP2-compatible. |
| DataStore preferences | 1.2.0 | Stable Nov 2025. |
| Robolectric / androidx.test | 4.16 / core 1.7.0, ext-junit 1.3.0 | Robolectric 4.16 supports SDK 36 (tests pinned to SDK 34 for JDK 17). |

These replace the versions locked in Part 2 of the master prompt (AGP 8.5.2, Kotlin 2.0.20,
Gradle 8.7, SDK 34, Compose BOM 2024.09.00, Room 2.6.1). You approved the change in the M1 session
because an SDK 34 app can no longer be submitted to Google Play.

## CI actions (pinned to major versions)
`actions/checkout@v6`, `actions/setup-java@v5`, `android-actions/setup-android@v3`,
`gradle/actions/setup-gradle@v6`, `actions/upload-artifact@v6` (Node 24), and the
`rhysd/actionlint:1.7.7` Docker image for workflow linting. Pinning to full commit SHAs is a
possible hardening step later.

## Building locally (Android Studio)
1. `python3 tools/fetch_fonts.py` (once; then commit the fonts).
2. Open the folder in Android Studio Otter (2025.2.1) or newer, which supports AGP 8.13.
3. Run `./gradlew :engine:test :app:testDebugUnitTest :app:assembleDebug`.
