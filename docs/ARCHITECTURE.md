# OneTapSound — Architecture & Business Logic Reference

Structured technical reference designed for developers, AI coding agents, and RAG retrieval systems. Every section is self-contained with exact repository paths, symbol names, constants, and platform invariants.

For agent rules and constraints, see `AGENTS.md`. For project progress and ADRs, see `docs/PLAN.md`. For the curated file map, see `llms.txt`.

---

## 1. System Overview & Product Boundaries

- **Application ID / Namespace**: `ru.sotber.onetapsound`
- **Version**: managed in `app/build.gradle.kts` (`versionCode = 1`, `versionName = "1.0.0"`), exposed at compile time via `BuildConfig`
- **Supported Android APIs**: `minSdk = 28` (Android 9 Pie) through `compileSdk = 37` / `targetSdk = 37`
- **Primary Target Device**: OPPO Reno 8T (ColorOS, Android 13+)
- **Core Purpose**: restore a preconfigured phone sound, display, and system feedback profile with a single tap on a minimalist home screen, protecting elderly or non-technical users from accidental changes.
- **Out of Scope (YAGNI)**: home-screen widgets, Quick Settings tiles, multiple profiles, cloud sync, analytics, and network access.

---

## 2. Layered Architecture & File Map

### 2.1 Domain Layer (`app/src/main/java/ru/sotber/onetapsound/domain/`)

Pure Kotlin only — zero `android.*` dependencies.

| Path | Responsibility |
| :--- | :--- |
| `domain/model/AudioStreamType.kt` | Enum of 6 controlled streams: `MEDIA`, `RING`, `NOTIFICATION`, `ALARM`, `VOICE_CALL`, `SYSTEM`. |
| `domain/model/VolumeLevels.kt` | Immutable volume percentages (`MIN_PERCENT = 0`, `MAX_PERCENT = 100`) with clamping helper. |
| `domain/model/RingerModeOption.kt` | `NORMAL`, `VIBRATE`, `SILENT` with `storageKey` mapping. |
| `domain/model/DndModeOption.kt` | `OFF`, `PRIORITY`, `ALARMS_ONLY`, `TOTAL_SILENCE` with `storageKey` mapping. |
| `domain/model/ScreenTimeoutOption.kt` | Timeout options (`15s`–`30m`), `storageKey`, and `nearestTo(durationMs)`. |
| `domain/model/DisplaySettings.kt` | Display section config; enforces `MIN_SAFE_BRIGHTNESS_PERCENT = 5`, `MAX_BRIGHTNESS_PERCENT = 100`, `DEFAULT_BRIGHTNESS_PERCENT = 75`. |
| `domain/model/SystemFeedbackSettings.kt` | Feedback section config: `vibrateWhenRinging`, `hapticFeedbackEnabled`, `touchSoundsEnabled` (no `lockscreen_sounds_enabled`). |
| `domain/model/SoundProfile.kt` | Aggregate root with per-section `isEnabled` flags, `SoundProfile.DEFAULT`, `sanitized()`, `hasEnabledSections()`. |
| `domain/model/SystemPermissionsState.kt` | Snapshot of `isDndAccessGranted` and `isWriteSettingsGranted`. |
| `domain/model/MissingPermission.kt` | Enum: `DND_ACCESS`, `WRITE_SETTINGS`. |
| `domain/model/ApplyProfileResult.kt` | Sealed interface: `Success`, `PartialSuccess`, `NoEnabledSections`, `Failure`. |
| `domain/model/DeviceSettingsSnapshot.kt` | Nullable snapshot returned when reading current device settings. |
| `domain/model/ButtonLabelSanitizer.kt` | Strips control chars, collapses whitespace, trims, limits to `MAX_BUTTON_LABEL_LENGTH = 40`. |
| `domain/repository/SoundProfileRepository.kt` | Abstraction for observing, reading, saving, updating, and resetting `SoundProfile`. |
| `domain/repository/SystemPermissionChecker.kt` | Abstraction returning `SystemPermissionsState`. |
| `domain/repository/SystemSettingsGateway.kt` | Abstraction for applying/reading Android audio, DND, display, and feedback settings. |
| `domain/usecase/ApplySoundProfileUseCase.kt` | Applies a sanitized profile in strict OEM-safe order and returns `ApplyProfileResult`. |
| `domain/usecase/CaptureCurrentDeviceProfileUseCase.kt` | Reads current device snapshot and merges non-null fields into existing `SoundProfile`. |
| `domain/usecase/SecretTapDetector.kt` | Thread-safe detector for secret gesture (short tap + continuous 9s hold within 3s window). |
| `domain/usecase/VolumePercentMapper.kt` | Pure linear scaling between percents and integer stream steps / raw brightness values. |

### 2.2 Data & DI Layers (`data/`, `di/`)

| Path | Responsibility |
| :--- | :--- |
| `data/preferences/AppTheme.kt` | Enum: `SYSTEM` (`isDark = null`), `LIGHT` (`false`), `DARK` (`true`), `MONOCHROME` (`null`, follows system dark mode with achromatic palette). |
| `data/preferences/SoundProfileRepositoryImpl.kt` | Persists `SoundProfile` fields via typed Jetpack DataStore `Preferences` keys; always sanitizes on read/write. |
| `data/preferences/UserPreferencesRepository.kt` | Persists `app_theme` and sanitized `primary_button_label` in DataStore `Preferences`. |
| `data/system/AndroidSystemSettingsGateway.kt` | Wraps `AudioManager`, `NotificationManager`, and `Settings.System` with safe `runCatching`, API-level branches, and dynamic brightness bounds. |
| `data/system/AndroidSystemPermissionChecker.kt` | Checks `notificationManager.isNotificationPolicyAccessGranted` and `Settings.System.canWrite(context)`. |
| `data/system/SystemSettingsIntentFactory.kt` | Resolves system settings intents with fallback chains for Android 9 and ColorOS. |
| `di/AppModule.kt` | Hilt module providing DataStore, system managers, repositories, `SecretTapDetector`, clock lambda, and `CoroutineDispatchers`. |

### 2.3 Navigation & UI Layers (`navigation/`, `ui/`, `MainActivity.kt`)

| Path | Responsibility |
| :--- | :--- |
| `MainActivity.kt` | `@AndroidEntryPoint` host; installs `SplashScreen` until DataStore theme loads, applies adaptive Edge-to-Edge bars, renders `OneTapSoundTheme { AppRoot() }`. |
| `navigation/AppRoute.kt` | Type-safe `@Serializable` Navigation 3 routes (internal only, never exported). |
| `navigation/AppRoot.kt` | Navigation 3 `NavDisplay` connecting `HomeScreen` and `SecretSettingsScreen`. |
| `ui/screens/home/` | `HomeUiState`, `HomeViewModel`, `HomeScreen`, `HomeContentView`, `PrimaryActionButton`, `HomeSkeleton`. |
| `ui/screens/settings/` | `SecretSettingsUiState`, `SecretSettingsViewModel`, `SecretSettingsScreen`, `SecretSettingsContentView`, section cards, `PermissionsCard`, `QuickActionsRow`, `PoweredBySappFooter`, `SettingsSkeleton`. |
| `ui/components/` | `ConfirmAlertDialog` (supports `isDestructive`), `PlatformHaptics`, `ShimmerEffect`. |
| `ui/theme/` | Design tokens: `Color.kt`, `Theme.kt`, `Type.kt` (offline Inter v21), `Shape.kt`, `Spacing.kt`, `Blur.kt`. |

---

## 3. Core Business Logic & State Machines

### 3.1 Profile Application Pipeline (`ApplySoundProfileUseCase`)

Execution order in `invoke(rawProfile: SoundProfile): ApplyProfileResult`:

1. **Sanitize & guard**: call `rawProfile.sanitized()`. If `!profile.hasEnabledSections()`, return `ApplyProfileResult.NoEnabledSections`.
2. **DND disable** (`applyDndDisableIfNeeded`): if DND section is enabled and `dndMode == DndModeOption.OFF`, require `isDndAccessGranted` (else record `MissingPermission.DND_ACCESS`) and call `setDndMode(OFF)`.
3. **Ringer mode** (`applyRingerModeIfNeeded`): if enabled, require `isDndAccessGranted` for `RingerModeOption.SILENT`. Returns `effectiveRingerMode` (requested mode if applied, otherwise current device mode).
4. **Volume streams** (`applyVolumesIfNeeded`):
   - Always apply `ALWAYS_APPLIED_STREAMS`: `MEDIA`, `ALARM`, `VOICE_CALL`.
   - Apply `NORMAL_MODE_ONLY_STREAMS` **only when `effectiveRingerMode == RingerModeOption.NORMAL`** (modifying them in `VIBRATE`/`SILENT` causes Android to switch back to `NORMAL`).
   - Order inside `NORMAL_MODE_ONLY_STREAMS` is strictly **`SYSTEM → NOTIFICATION → RING`**. On Android 13 and ColorOS, these streams can share an aliased channel; applying `RING` last prevents `SYSTEM` from overwriting ringtone volume (observed regression on API 33: `6/7 → 4/7`).
5. **Display** (`applyDisplayIfNeeded`): requires `isWriteSettingsGranted`. Applies `autoBrightness`, then `brightnessPercent` (only when manual), `screenTimeout`, and `autoRotate`.
6. **System feedback** (`applySystemFeedbackIfNeeded`): requires `isWriteSettingsGranted`. Applies `vibrateWhenRinging`, `hapticFeedbackEnabled`, and `touchSoundsEnabled`. `lockscreen_sounds_enabled` was intentionally removed because it cannot be written via `WRITE_SETTINGS` on Android 13.
7. **DND enable** (`applyDndEnableIfNeeded`): if DND section is enabled and `dndMode != DndModeOption.OFF`, require `isDndAccessGranted` and apply the active interruption filter.

Result mapping (`ApplyTracker.toResult()`):
- `appliedCount == 0 && (failedCount > 0 || missingPermissions.isNotEmpty())` → `ApplyProfileResult.Failure`
- `missingPermissions.isNotEmpty() || failedCount > 0` → `ApplyProfileResult.PartialSuccess`
- Otherwise → `ApplyProfileResult.Success(appliedParametersCount = appliedCount)`

### 3.2 Capturing Current Device Settings (`CaptureCurrentDeviceProfileUseCase` & `AndroidSystemSettingsGateway`)

- Triggered from `QuickActionsRow` behind a non-destructive `ConfirmAlertDialog` (`isDestructive = false`) so users cannot accidentally overwrite a tuned profile.
- `AndroidSystemSettingsGateway.captureCurrentSettings()` reads each field defensively (returns `null` on failure rather than throwing).
- `readCurrentVibrateWhenRinging()` reads `vibrate_when_ringing` **first**, falling back to `ring_vibration_intensity > 0` on Android 13+ (API 33+) only if the legacy key is absent.

### 3.3 Volume & Brightness Scaling (`VolumePercentMapper`)

- `percentToStep` / `stepToPercent`: linear rounding clamped to `[minStep, maxStep]` / `[0, 100]`.
- `brightnessPercentToRaw` / `rawBrightnessToPercent`: clamped to `[DisplaySettings.MIN_SAFE_BRIGHTNESS_PERCENT, 100]` (`5%..100%`) so users cannot accidentally darken the screen to unreadable `0%`.
- `AndroidSystemSettingsGateway.resolveBrightnessBounds()` reads `android:integer/config_screenBrightnessSettingMinimum` (fallback `0`) and `android:integer/config_screenBrightnessSettingMaximum` (fallback `255`), supporting ColorOS panels with `1023`/`2047`/`4095` maxima.

### 3.4 Secret Settings Gesture (`SecretTapDetector`, `HomeViewModel`, `PrimaryActionButton`)

- Unlock sequence:
  1. Perform a **short tap** on the main circular button (`onPrimaryButtonClick()` calls `secretTapDetector.registerTap()` and also applies the profile, subject to debounce).
  2. Within **`HOLD_START_WINDOW_MS = 3_000L`**, press and **continuously hold** the button for **`REQUIRED_HOLD_DURATION_MS = 9_000L`**.
- `SecretTapDetector.tryStartSecretHold()` consumes `lastTapTimestampMs` atomically under `synchronized(lock)` and rejects backwards clock jumps (`nowMs < tapTimestampMs`).
- `HomeViewModel.onPrimaryButtonPressStart()` launches a coroutine `delay(REQUIRED_HOLD_DURATION_MS)` then emits `HomeNavigationEvent.OpenSecretSettings` via `Channel.BUFFERED`.
- Releasing early (`onPrimaryButtonPressEnd()`) cancels `secretHoldJob`.
- In `PrimaryActionButton`, `detectTapGestures(onLongPress = {})` intentionally absorbs Android's standard ~400 ms long-press callback so releasing after a long hold never fires a second `onTap`.
- `HomeViewModel` debounces rapid clicks with `APPLY_DEBOUNCE_MS = 350L` and resets visual feedback back to `HomeFeedbackState.IDLE` after `FEEDBACK_DISPLAY_DURATION_MS = 2_500L`.

### 3.5 Button Label Sanitization (`ButtonLabelSanitizer`)

- Replaces `\n`, `\r`, `\t` with single spaces, strips remaining ISO control characters, collapses repeated spaces, trims edges, and truncates to `MAX_BUTTON_LABEL_LENGTH = 40`.
- Applied both when saving in `UserPreferencesRepository` and when observing, ensuring no corrupt persisted value reaches the UI.

### 3.6 Persistence (`DataStore Preferences`)

- `SoundProfileRepositoryImpl` uses flat, typed keys (`profile_volume_*`, `profile_ringer_mode*`, `profile_dnd*`, `profile_display_*`, `profile_feedback_*`).
- `UserPreferencesRepository` stores `app_theme` and `primary_button_label`.
- All changes auto-save immediately from `SecretSettingsViewModel`; there is no manual "Save" button.

---

## 4. Android API Level & ColorOS Compatibility Matrix

| Component | API / OEM Branch | Behavior |
| :--- | :--- | :--- |
| `AndroidSystemSettingsGateway.setVibrateWhenRinging` | `SDK_INT >= 33` (Android 13+) | Writes both `ring_vibration_intensity` (`2` or `0`) and legacy `vibrate_when_ringing` (`1` or `0`) for OEM/ColorOS compatibility. |
| `AndroidSystemSettingsGateway.setVibrateWhenRinging` | `SDK_INT < 33` (Android 9–12) | Writes `vibrate_when_ringing` (`1` or `0`). |
| `AndroidSystemSettingsGateway.readCurrentVibrateWhenRinging` | All APIs (fallback on `>= 33`) | Prefers `vibrate_when_ringing`; falls back to `ring_vibration_intensity > 0` on API 33+. |
| `AndroidSystemSettingsGateway.resolveBrightnessBounds` | ColorOS / custom panels | Dynamically reads `config_screenBrightnessSettingMaximum` (`255` fallback). |
| `AndroidSystemSettingsGateway.setStreamVolumePercent` | All APIs | Passes `VOLUME_FLAG_NONE = 0` to apply silently without showing system volume slider or beep. |
| `SystemSettingsIntentFactory` | Android 11+ / ColorOS | Explicit fallback chains (`ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS` → `ACTION_SETTINGS`; `ACTION_MANAGE_WRITE_SETTINGS` with package URI → without URI → `ACTION_APPLICATION_DETAILS_SETTINGS` → `ACTION_SETTINGS`), declared in manifest `<queries>`. |
| `PlatformHaptics` | `SDK_INT >= 30` (Android 11+) | Uses semantic `HapticFeedbackConstants.CONFIRM` and `REJECT`. |
| `PlatformHaptics` | `SDK_INT < 30` (Android 9–10) | Safe fallback to `VIRTUAL_KEY` and `LONG_PRESS`. |
| `MainActivity.applyEdgeToEdge` | `SDK_INT >= 29` (Android 10+) | Disables forced gesture bar scrim (`isNavigationBarContrastEnforced = false`). |

---

## 5. UI Architecture & Design System

- **Screens**:
  - `HomeScreen`: single large circular `PrimaryActionButton` (`236.dp`), no menus, no hints revealing hidden settings.
  - `SecretSettingsScreen`: `LazyColumn` with status banner, `MissingPermissionsCard` (top, only shown if any permission is missing), `QuickActionsRow`, collapsible/toggleable profile cards (Volume, Ringer, DND, Display, System Feedback, Appearance), `GrantedPermissionsCard` (bottom, only shown if any permission is granted), and `PoweredBySappFooter`.
- **Confirmation Dialogs**: `ConfirmAlertDialog` guards both destructive profile reset (`isDestructive = true`) and reading settings from the phone (`isDestructive = false`).
- **Footer & Version Display**: `PoweredBySappFooter` renders localized `settings_app_version` from `BuildConfig.VERSION_NAME` / `BuildConfig.VERSION_CODE` above an isolated private `MetallicSappLabel()` composable so the infinite diagonal metallic sheen animation (`3400 ms` cycle, bottom-left to top-right) does not recompose the version label.
- **Themes**: `SYSTEM`, `LIGHT`, `DARK`, and `MONOCHROME` (achromatic light/dark palettes in `Color.kt`).
- **Adaptive Icon**: exact vector layers in `ic_launcher_background.xml` and `ic_launcher_foreground.xml` (`<monochrome>` intentionally omitted so the multi-layer colored mark does not collapse into a solid shape on Android 13); clean GitHub-safe SVG stored at `docs/assets/app-icon.svg`.
- **Localization**: complete English (`values/strings.xml`) and Russian (`values-ru/strings.xml`) string tables.

---

## 6. Security, Privacy & Release Signing

- **Manifest hardening**: zero `INTERNET` permission, `allowBackup="false"`, `usesCleartextTraffic="false"`, exclude-all rules in `app/src/main/res/xml/data_extraction_rules.xml` and `app/src/main/res/xml/backup_rules.xml`.
- **Release optimization**: R8 enabled (`optimization { enable = true }`) and `isShrinkResources = true`.
- **Signing precedence** in `app/build.gradle.kts`:
  1. Environment variables (CI): `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.
  2. Local ignored file: `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`).
  3. Unsigned fallback if neither is configured.

---

## 7. Testing & Quality Gates

### 7.1 Unit Test Suite (`app/src/test/java/ru/sotber/onetapsound/`)

| Test File | Coverage |
| :--- | :--- |
| `testing/TestFakes.kt` | Deterministic fake repositories, gateways, permission checkers, and test clock/dispatcher helpers. |
| `domain/model/ButtonLabelSanitizerTest.kt` | Control character removal, whitespace collapsing, trimming, 40-char cap. |
| `domain/usecase/SecretTapDetectorTest.kt` | Tap + hold window (`3_000 ms`), single consumption, backwards clock protection, reset. |
| `domain/usecase/VolumePercentMapperTest.kt` | Boundary clamping, custom step ranges, brightness safe floor (`5%`), ColorOS maxima. |
| `domain/usecase/ApplySoundProfileUseCaseTest.kt` | Strict ordering (`DND Off → Ringer → Volumes → Display/Feedback → DND On`), `SYSTEM → NOTIFICATION → RING`, `VIBRATE`/`SILENT` protection, permission tracking, partial/failure results. |
| `domain/usecase/CaptureCurrentDeviceProfileUseCaseTest.kt` | Partial snapshot merging, preserving existing fields when read returns `null`. |
| `ui/screens/home/HomeViewModelTest.kt` | Tap debounce (`350 ms`), feedback auto-reset (`2_500 ms`), tap + 9s hold navigation, early release cancellation. |
| `ui/screens/settings/SecretSettingsViewModelTest.kt` | Auto-save mutations, capture/reset/test banners, permission refresh, theme and label updates. |

### 7.2 CI/CD Workflows (`.github/workflows/`)

- **`.github/workflows/ci.yml`** (on push/PR to `main` and `dev`):
  1. `Secret Scan` (`gitleaks/gitleaks-action@v3`).
  2. `Unit Tests, Lint & Build` (JDK 25 Temurin, `testDebugUnitTest`, `lintDebug`, `assembleDebug assembleRelease`, uploads reports & R8 `mapping.txt`).
- **`.github/workflows/release.yml`** (on tag push `v*.*.*`):
  - Verifies strict SemVer `vX.Y.Z` format and confirms tag commit is an ancestor of `origin/main`.
  - Runs Gitleaks, unit tests, lint, and release APK assembly (optional signing from `SIGNING_*` repository secrets with `if: always()` keystore cleanup).
  - Stages APK, `mapping.txt`, and `SHA256SUMS.txt` and publishes a GitHub Release via `gh release create`.
- **`.github/dependabot.yml`**: automated dependency update checks.
