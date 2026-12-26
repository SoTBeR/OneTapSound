<div align="center">
  <img src="docs/assets/app-icon.svg" width="128" height="128" alt="OneTapSound" />
  <h1>OneTapSound</h1>
  <p><strong>English</strong> | <a href="README.ru.md">Русский</a></p>
  <p>
    <a href="https://github.com/SoTBeR/OneTapSound/actions/workflows/ci.yml"><img src="https://github.com/SoTBeR/OneTapSound/actions/workflows/ci.yml/badge.svg" alt="CI" /></a>
    <a href="https://github.com/SoTBeR/OneTapSound/releases"><img src="https://img.shields.io/github/v/release/SoTBeR/OneTapSound" alt="Latest Release" /></a>
    <img src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  </p>
  <p>A minimalist Android utility that restores a preconfigured phone sound, display, and system feedback profile with a <strong>single tap</strong>.</p>
</div>

## Overview

OneTapSound is designed for situations where a device's settings should stay safe from accidental changes — for example, on a phone used by an elderly relative.

- The **main screen** contains only one large, high-contrast button.
- Tapping it restores the saved profile immediately without opening Android Settings or showing technical prompts.
- All configuration lives on a **hidden settings screen** unlocked by a deliberate secret gesture.

Built and verified for **Android 9+ (API 28–37)**, with special handling for **ColorOS (OPPO Reno 8T, Android 13+)**.

## Features

### Minimalist Home Screen
- Single large circular button with smooth spring press animation, color/icon feedback (`Idle` → `Applied` / `Partially applied` / `Error`), and adaptive haptic feedback (`CONFIRM`/`REJECT` on Android 11+ with safe fallback on Android 9–10).
- Customizable button label (up to 40 characters, sanitized against control characters and line breaks).
- No menus, counters, or hints revealing the hidden settings screen.

### Hidden Settings Access
- To open Profile Settings:
  1. Perform a **short tap** on the main button.
  2. Within **3 seconds**, press and **continuously hold the button for 9 seconds**.
- Releasing earlier cancels the timer; the standard Android long-press event is absorbed so it does not trigger a second profile apply on release.

### Configurable Profile (Auto-Saved)
Every section can be enabled or disabled independently:

- **Volume levels (0–100%)**: Media, Ringtone, Notifications, Alarm, Call earpiece, and System sounds.
  - Uses strict apply ordering (`DND Off` → `Ringer mode` → `Volumes` → `Display / Feedback` → `DND On`).
  - Applies `SYSTEM → NOTIFICATION → RING` so aliased ring/notification channels on Android 13 / ColorOS do not overwrite the ringtone level.
  - Skips `RING`, `NOTIFICATION`, and `SYSTEM` streams when the target ringer mode is `Vibrate` or `Silent` so Android does not revert back to `Normal`.
- **Ringer mode**: Sound, Vibrate, or Silent.
- **Do Not Disturb (DND)**: Off, Priority, Alarms only, or Total silence.
- **Display & brightness**: Auto-brightness toggle, manual brightness (`5–100%` safe floor, dynamic detection of OEM max brightness such as `1023`/`2047`/`4095` on ColorOS), screen timeout (`15 s` – `30 min`), and auto-rotate.
- **Vibration & system sounds**: Vibrate when ringing (version-aware handling for Android 9–12 vs Android 13+), touch feedback, and touch sounds.

### Themes & Localization
- **4 themes**: System, Light, Dark, and **Monochrome** (high-contrast achromatic palette adapting to system light/dark mode).
- Full **English** and **Russian** localization.
- Edge-to-Edge layout with `SplashScreen` support and animated `Powered by SAPP` footer (diagonal metallic sheen sweeping from bottom-left to top-right).

### Admin Tools (Hidden Screen)
- **Split permission cards**: missing permissions are shown at the **top** with direct `Grant` buttons; granted permissions move to the **bottom** and refresh automatically on `ON_RESUME`.
- **Read from phone**: captures current device settings into the profile behind a confirmation `AlertDialog`.
- **Test profile**: applies the profile immediately and reports how many parameters succeeded or were skipped.
- **Reset**: restores default profile values after confirmation.

## Security & Privacy

- **Zero network access**: no `INTERNET` permission.
- **Minimal permissions**: only `ACCESS_NOTIFICATION_POLICY` (Silent/DND) and `WRITE_SETTINGS` (display, rotation, timeout, vibration, touch sounds).
- **Restricted package visibility**: `<queries>` declares only the exact system settings actions opened by the app.
- **No backups / data extraction**: `android:allowBackup="false"` and explicit exclusions in `data_extraction_rules.xml` and `backup_rules.xml`.
- **Cleartext disabled**: `android:usesCleartextTraffic="false"`.
- **Hardened release builds**: R8 minification (`optimization.enable = true`) and resource shrinking (`isShrinkResources = true`).
- **Offline typography & icons**: bundled **Inter** static font weights and official **Material Symbols Rounded** vector drawables.

## Tech Stack & Architecture

- **Architecture**: Clean Architecture (`domain` / `data` / `ui`) + MVVM + UDF (`sealed interface UiState`, `StateFlow`).
- **Language & Build**: Kotlin `2.2.10`, AGP `9.3.3` (built-in Kotlin), KSP2 `2.3.16`, Gradle Version Catalog.
- **UI**: Jetpack Compose (Material 3), design tokens (`Spacing`, `Blur`, `Shape`, `Color`, `Type`, `Theme`), shimmer skeletons.
- **DI & Navigation**: Dagger Hilt `2.61`, Jetpack Navigation 3 (`1.2.2`), `kotlinx-serialization-json` `1.9.0`.
- **Storage**: Jetpack DataStore Preferences `1.3.0`.
- **Testing**: JUnit 4 + `kotlinx-coroutines-test` with deterministic in-memory fakes (domain use cases, tap/hold detector, volume/brightness mapper, label sanitizer, and ViewModels).

## Build & Test

Prerequisites: **JDK 25** (configured via `gradle/gradle-daemon-jvm.properties`) and Android SDK (`compileSdk 37`).

```bash
# Run unit tests, lint, debug and release builds
./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

On Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleRelease
```

### Local Release Signing

1. Copy `keystore.properties.example` to `keystore.properties` (ignored by Git).
2. Point `storeFile` to your keystore inside the ignored `keystore/` directory and fill in `storePassword`, `keyAlias`, and `keyPassword`.
3. Run `./gradlew assembleRelease` (or `.\gradlew.bat assembleRelease`) to produce `app/build/outputs/apk/release/app-release.apk`.

Environment variables `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` take precedence over `keystore.properties` (used in CI).

## CI/CD & Releases

- **[`.github/workflows/ci.yml`](.github/workflows/ci.yml)** (on push/PR to `main` and `dev`): Gitleaks secret scan → unit tests → Android Lint → Debug & Release builds → uploads test/lint reports and R8 `mapping.txt`.
- **[`.github/workflows/release.yml`](.github/workflows/release.yml)** (on push of SemVer tags `v*.*.*`): verifies the tag format and that the commit belongs to `main` → secret scan → tests & lint → optional signing from GitHub Secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`) with guaranteed keystore cleanup → publishes GitHub Release with APK, R8 `mapping.txt`, and `SHA256SUMS.txt`.
- **[`.github/dependabot.yml`](.github/dependabot.yml)**: weekly updates for Gradle dependencies and GitHub Actions.
