# OneTapSound — AI Agent Instructions

Canonical rules and invariants for all AI coding agents working in this repository (`OneTapSound`, package `ru.sotber.onetapsound`).

## Project Identity

Minimalist Android utility (**Android 9+ / API 28–37**, target device **OPPO Reno 8T / ColorOS Android 13+**) that restores a preconfigured sound, display, and system feedback profile with a **single tap**. All settings live on a hidden screen accessible only via a secret gesture.

## Recommended Reading Order

1. `AGENTS.md` — rules, invariants, constraints, and workflow (this file).
2. `docs/PLAN.md` — current handoff status, active branch, roadmap, and ADRs.
3. `docs/ARCHITECTURE.md` — RAG-friendly deep reference of layers, state machines, Android/ColorOS quirks, and tests.
4. `llms.txt` — curated repository retrieval map (all key files and roles).

## Decision Priority Hierarchy

When resolving trade-offs, strictly follow this order (top to bottom):

1. **Security** — protect user data, device integrity, and signing secrets.
2. **Optimization** — low memory/CPU/battery usage, no main-thread blocking, minimal recompositions.
3. **Functionality** — correctness, edge-case handling, OEM/API compatibility.
4. **UX** — clear feedback, accessibility, predictable flows.
5. **Design** — visual consistency using theme tokens.

## Hard Security & Privacy Invariants

- **Never add `android.permission.INTERNET`** or any network client. The app is strictly offline (including bundled Inter v21 `.ttf` fonts).
- Keep `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, explicit exclude-all rules in `app/src/main/res/xml/data_extraction_rules.xml` and `app/src/main/res/xml/backup_rules.xml`, and minimal `<queries>` in `app/src/main/AndroidManifest.xml`.
- Only request minimal permissions: `ACCESS_NOTIFICATION_POLICY` and `WRITE_SETTINGS`.
- **Never commit secrets**: keystores (`/keystore/`, `*.jks`, `*.keystore`, `*.p12`, `*.pfx`), `keystore.properties`, passwords, or tokens. Never log PII or secrets.
- The secret settings screen is an internal Navigation 3 route (`AppRoute`) only — **never expose it via exported `Activity`, `intent-filter`, or deep link**.

## Engineering & UI Rules

- **Architecture**: strict Clean Architecture separation:
  - `domain/` — pure Kotlin only (zero `android.*` imports), immutable models, repository/gateway interfaces, use cases.
  - `data/` — Android system APIs, DataStore Preferences, intent factories, repository implementations.
  - `ui/` — MVVM + Unidirectional Data Flow (UDF), `sealed interface UiState`, thin root screens, stateless view composables.
- **Principles**: follow SOLID, DRY, KISS, YAGNI. Do not add multi-profile, widgets, Quick Settings tiles, or cloud sync unless explicitly requested.
- **No hardcoding**: extract magic numbers, durations, limits, storage keys, and flags into named constants. Use design tokens (`MaterialTheme.colorScheme`, `MaterialTheme.typography`, `MaterialTheme.shapes`, `MaterialThemeSpacing`).
- **Mandatory dual localization**: every user-facing string and `contentDescription` must be defined in **both**:
  - `app/src/main/res/values/strings.xml` (EN)
  - `app/src/main/res/values-ru/strings.xml` (RU)
- **Icon policy**: never create, draw, or simulate icons with `Canvas`, CSS shapes, inline `<svg>`, `Icons.Default.*`, text symbols, or emojis. Check `app/src/main/res/drawable/ic_*.xml` first; if a new icon is missing, ask the user before adding it.
- **Language of comments/KDoc**: write concise comments and KDoc **in Russian**, explaining only non-obvious "why", platform constraints, or public contracts.

## Tech Stack & Compatibility Constraints

- **AGP `9.3.3`** with **built-in Kotlin** — NEVER apply `org.jetbrains.kotlin.android` plugin.
- **Kotlin `2.2.10`**, **KSP2 `2.3.16`**, **Hilt `2.61`**, **Navigation 3 `1.2.2`**, **DataStore Preferences `1.3.0`**, **Compose BOM `2026.02.01`**, **SplashScreen `1.2.0`**, offline Inter v21 fonts (`app/src/main/res/font/inter_*.ttf`).
- **`app/build.gradle.kts`** enables `buildFeatures { compose = true; buildConfig = true }`, R8 (`optimization { enable = true }`), and `isShrinkResources = true` for release builds.
- **Do NOT upgrade `kotlinx-serialization-json` above `1.9.0` while on Kotlin `2.2.10`**: `1.13.0` transitively pulls `kotlin-stdlib:2.4.10` (metadata 2.4.0), which breaks compilation under Kotlin `2.2.10`.
- Centralize all dependency versions in `gradle/libs.versions.toml` and prefer stable releases only.

## Critical Domain & Android/ColorOS Invariants

- **Strict apply order** in `ApplySoundProfileUseCase`:
  1. Disable DND (if `dndMode == DndModeOption.OFF`)
  2. Set ringer mode (`RingerModeOption`)
  3. Set volumes (`ALWAYS_APPLIED_STREAMS`: `MEDIA`, `ALARM`, `VOICE_CALL`; then `NORMAL_MODE_ONLY_STREAMS` **only when effective ringer mode is `NORMAL`**, strictly in order **`SYSTEM → NOTIFICATION → RING`** so Android 13/ColorOS stream aliasing does not overwrite `RING`)
  4. Apply display settings (if `WRITE_SETTINGS` granted)
  5. Apply system feedback settings (if `WRITE_SETTINGS` granted)
  6. Enable DND (if active DND option selected)
- **Never re-introduce `lockscreen_sounds_enabled`**: it is not writable via `WRITE_SETTINGS` on Android 13 and causes false `PartialSuccess`.
- **Brightness safety**: read device max from `config_screenBrightnessSettingMaximum` (fallback `255` for ColorOS `1023`/`2047`/`4095` panels) and clamp to minimum `DisplaySettings.MIN_SAFE_BRIGHTNESS_PERCENT = 5`.
- **Vibrate-when-ringing**: read `vibrate_when_ringing` before `ring_vibration_intensity`; on Android 13+ write both keys for OEM compatibility.
- **Secret settings gesture** (`SecretTapDetector` + `HomeViewModel` + `PrimaryActionButton`): short tap followed within `HOLD_START_WINDOW_MS = 3_000L` by a continuous `REQUIRED_HOLD_DURATION_MS = 9_000L` hold; `onLongPress` absorbs the tap event so releasing never triggers a second apply.
- **Home debounce & feedback**: rapid taps are debounced by `APPLY_DEBOUNCE_MS = 350L`; status resets after `FEEDBACK_DISPLAY_DURATION_MS = 2_500L`.
- **Settings footer performance**: `PoweredBySappFooter` displays `BuildConfig.VERSION_NAME` / `BuildConfig.VERSION_CODE` above an isolated `MetallicSappLabel()` so the infinite sheen animation never recomposes the version label.

## Verification Commands

- **Windows PowerShell 5.1**:
  `.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease lintDebug --no-daemon`
- **Linux / macOS / CI**:
  `./gradlew testDebugUnitTest lintDebug assembleRelease --stacktrace`

(In PowerShell 5.1, do not use `&&` or `||`; chain with `;` and check `$LASTEXITCODE`.)

## Git & Release Workflow

- **Simplified GitFlow**: `main` (protected production + SemVer `vX.Y.Z` tags), `dev` (integration), short-lived feature branches (`feat/*`, `fix/*`, `refactor/*`, `docs/*`, `ci/*`, `chore/*`).
- **Commit format**: Conventional Commits with English `type(scope)` and **Russian** past-tense description (e.g., `fix(audio): исправлен порядок потоков громкости`).
- **Hard prohibitions**: never push directly to `main`, never force push, never use `--no-verify`, never run blind `git add -A` (stage files explicitly).
- After completing work and passing checks, update the Handoff section in `docs/PLAN.md` and commit it alongside the changes.
