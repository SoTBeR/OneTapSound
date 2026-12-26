# План разработки — OneTapSound

> Единый источник правды о текущем этапе разработки, принятых решениях и прогрессе между чатами.

## Текущий статус (Handoff)

- **Активный этап**: MVP v1.0.0 **завершён** (подготовлен к релизу через PR `dev → main`)
- **Активная ветка**: `dev` (синхронизирована с `origin/dev`, `origin/main` подключена)
- **Последнее выполненное**: добавлены локальная подпись (`keystore.properties`), двуязычные `README.md`/`README.ru.md`, векторная Adaptive Icon и иконка в README, отображение версии приложения (`BuildConfig`) в футере настроек и универсальная документация/индекс RAG для ИИ-агентов (`AGENTS.md`, `docs/ARCHITECTURE.md`, `llms.txt`, `CLAUDE.md`, `.github/copilot-instructions.md`, `.cursor/rules/project.mdc`)
- **Следующий шаг**: открыть Pull Request `dev → main`, влить после зелёных проверок CI и поставить SemVer-тег `v1.0.0` на `main` для автоматического GitHub Release
- **Блокеры / открытые вопросы**: нет
- **Обновлено**: 2026-12-26

---

## Цели и границы

- **Цель**: Android-приложение `OneTapSound` (`ru.sotber.onetapsound`, `minSdk = 28` / Android 9+, целевое устройство OPPO Reno 8T / ColorOS Android 13+) для восстановления профиля звука, экрана и системных параметров по одному нажатию, со скрытым экраном настроек (короткое нажатие + удержание 9 секунд).
- **Вне рамок (YAGNI)**: виджет рабочего стола, плитка Quick Settings, несколько профилей, облачная синхронизация.

## Ключевые требования безопасности и оптимизации

- **Безопасность**: отсутствие разрешения `INTERNET`, `allowBackup="false"`, явный запрет cloud-backup и device-transfer в `data_extraction_rules.xml` / `backup_rules.xml`, `<queries>` только для системных экранов настроек, только минимальные права `ACCESS_NOTIFICATION_POLICY` и `WRITE_SETTINGS`, строгая валидация/clamping всех значений, санитизация подписи кнопки, скрытый экран недоступен через внешние Intent.
- **Оптимизация**: release-оптимизация R8 (`optimization.enable = true`, `isShrinkResources = true`), отсутствие тяжёлых операций на main thread, асинхронный `DataStore`, локальный шрифт Inter, детерминированные unit-тесты, адаптивное ветвление по `Build.VERSION.SDK_INT`.

---

## Этапы разработки

### Этап 1. Инициализация Git, `docs/PLAN.md` и настройка сборки
**Критерий готовности**: Git (`main`, `dev`, `feat/mvp-core`) настроен, `docs/PLAN.md` создан, `.\gradlew.bat compileDebugKotlin` успешно разрешает зависимости (KSP2, Hilt, Navigation 3, DataStore, SplashScreen, Serialization).

- [x] Обновить `.gitignore` и инициализировать Git (`main` → `dev` → `feat/mvp-core`)
- [x] Создать `docs/PLAN.md`, настроить `libs.versions.toml`, Gradle, `AndroidManifest.xml`, `themes.xml`, `OneTapSoundApplication.kt` и проверить сборку

### Этап 2. Domain-слой и Unit-тесты ядра
**Критерий готовности**: чистый Kotlin-слой без зависимостей от `android.*`, все unit-тесты домена зелёные.

- [x] Реализовать доменные модели (`AudioStreamType`, `VolumeLevels`, `RingerModeOption`, `DndModeOption`, `ScreenTimeoutOption`, `DisplaySettings`, `SystemFeedbackSettings`, `SoundProfile`, `SystemPermissionsState`, `MissingPermission`, `ApplyProfileResult`, `DeviceSettingsSnapshot`, `ButtonLabelSanitizer`)
- [x] Реализовать интерфейсы репозиториев и шлюзов (`SoundProfileRepository`, `SystemSettingsGateway`, `SystemPermissionChecker`)
- [x] Реализовать use cases (`SecretTapDetector`, `VolumePercentMapper`, `ApplySoundProfileUseCase`, `CaptureCurrentDeviceProfileUseCase`)
- [x] Покрыть domain-слой unit-тестами (`SecretTapDetectorTest`, `VolumePercentMapperTest`, `ApplySoundProfileUseCaseTest`, `CaptureCurrentDeviceProfileUseCaseTest`, `ButtonLabelSanitizerTest`)

### Этап 3. Data-слой и Hilt DI
**Критерий готовности**: `DataStore`, `AndroidSystemSettingsGateway` с адаптивным ветвлением Android 9–16+, `SystemSettingsIntentFactory` и Hilt-модуль компилируются, тесты проходят.

- [x] Реализовать `AppTheme`, `UserPreferencesRepository`, `SoundProfileRepositoryImpl`
- [x] Реализовать `AndroidSystemSettingsGateway`, `AndroidSystemPermissionChecker`, `SystemSettingsIntentFactory`
- [x] Реализовать `di/AppModule.kt` и `CoroutineDispatchers`

### Этап 4. Дизайн-система, локализация (RU + EN), ViewModels и их Unit-тесты
**Критерий готовности**: токены темы, локализация RU+EN, общие компоненты без иконок, `AppRoute`, ViewModels и их тесты зелёные.

- [x] Добавить `values/strings.xml` (EN) и `values-ru/strings.xml` (RU)
- [x] Реализовать `ui/theme/` (`Spacing`, `Blur`, `Shape`, `Color`, `Type`, `Theme`)
- [x] Реализовать `ui/components/` (`ShimmerEffect`, `ConfirmAlertDialog`, `PlatformHaptics`)
- [x] Реализовать `navigation/AppRoute.kt`
- [x] Реализовать `HomeUiState`/`HomeViewModel` и `SecretSettingsUiState`/`SecretSettingsViewModel`
- [x] Покрыть ViewModels unit-тестами (`HomeViewModelTest`, `SecretSettingsViewModelTest`)

### Этап 5. Иконки, шрифт Inter и UI-экраны (`Home`, `SecretSettings`, `AppRoot`, `MainActivity`)
**Критерий готовности**: все 13 иконок и шрифт Inter добавлены, экраны реализованы, `testDebugUnitTest`, `assembleDebug`, `assembleRelease` и `lintDebug` зелёные.

- [x] Скачать 13 официальных иконок Material Symbols Rounded и 4 начертания шрифта Inter v21
- [x] Реализовать главный экран (`ui/screens/home/`)
- [x] Реализовать скрытый экран настроек (`ui/screens/settings/`)
- [x] Реализовать `navigation/AppRoot.kt` и обновить `MainActivity.kt`
- [x] Выполнить полную проверку (`testDebugUnitTest`, `assembleDebug`, `assembleRelease`, `lintDebug`) и влить `feat/mvp-core` в `dev`

---

## Принятые архитектурные решения (ADR)

| Дата | Решение | Почему выбрано (и что отклонили) |
| :--- | :--- | :--- |
| 2026-12-26 | Главный экран для пожилого родственника: 1 крупная кнопка, скрытый вход 9 нажатий / 5 сек, без перехода в системные настройки | Защита от случайного сбоя настроек; управление правами остаётся только на скрытом экране |
| 2026-12-26 | Максимально полный профиль (6 громкостей, режим звука, 4 уровня DND, яркость/автояркость, таймаут, автоповорот, вибро/системные звуки) с индивидуальными флагами `isEnabled` | Покрывает все настройки, которые пользователь может случайно сбить без root |
| 2026-12-26 | `minSdk = 28` (Android 9+) с адаптивным ветвлением по `Build.VERSION.SDK_INT` | Все нужные AudioManager/DND/Settings.System API и современные библиотеки AndroidX поддерживают API 28; ветвления сохраняют лучший UX на новых версиях |
| 2026-12-26 | AGP 9.3.3 built-in Kotlin + KSP2 + Hilt 2.61 + Navigation 3 (`1.2.2`) + DataStore (`1.3.0`) | Актуальный стабильный стек без устаревших `kapt`/`kotlin-android` и строковых роутов |
| 2026-12-26 | `kotlinx-serialization-json:1.9.0` вместо `1.13.0` | `1.13.0` транзитивно тянула `kotlin-stdlib:2.4.10` (метаданные 2.4.0), несовместимую с компилятором Kotlin `2.2.10` |
| 2026-12-26 | Официальные иконки Material Symbols Rounded и локальный шрифт Inter v21 (`res/font/inter_*.ttf`) | Единый мягкий визуальный стиль, полное соответствие дизайн-системе и 100% оффлайн-работа без разрешения `INTERNET` |
| 2026-12-26 | Строгий порядок применения: `DND Off` → `RingerMode` → `Volumes` (защита `VIBRATE`/`SILENT`) → `Display/Feedback` → `DND On` | Исключает сброс беззвучного режима и игнорирование громкости на ColorOS |
| 2026-12-26 | Автоопределение `config_screenBrightnessSettingMaximum` с fallback `255` и порогом `5%` | На OPPO ColorOS максимум яркости бывает `1023`/`2047`/`4095`; порог `5%` не даёт погасить экран |
| 2026-12-26 | `<queries>` для системных экранов настроек и строгий запрет бэкапа в `data_extraction_rules.xml` / `backup_rules.xml` | Корректный `resolveActivity()` на Android 11+ (включая OPPO ColorOS) и соблюдение `lintDebug` |
| 2026-12-26 | Порядок применения `NORMAL_MODE_ONLY_STREAMS`: `SYSTEM → NOTIFICATION → RING` | На Android 13 потоки алиасятся к `STREAM_RING`; проверка на эмуляторе показала, что `STREAM_SYSTEM` в конце перезаписывал громкость звонка с `6/7` на `4/7` |
| 2026-12-26 | Удалён `lockscreen_sounds_enabled`, чтение `vibrate_when_ringing` приоритетно перед `ring_vibration_intensity` | На Android 13 `lockscreen_sounds_enabled` недоступен через `WRITE_SETTINGS` и вызывал ложный `Partially applied`; после удаления стандартный профиль даёт полный зелёный `Success` |
| 2026-12-26 | Разделение карточек разрешений (`MissingPermissionsCard` сверху, `GrantedPermissionsCard` снизу) и `ConfirmAlertDialog` для чтения с телефона | Скрывает уже решённые задачи с первого экрана настроек и защищает настроенный профиль от случайной перезаписи |
| 2026-12-26 | Монохромная тема (`AppTheme.MONOCHROME`) и футер `Powered by SAPP` с диагональным бликом | Расширение мульти-тем на базе единой ахроматической палитры без хардкода цветов и аккуратный брендинг |
| 2026-12-26 | GitHub Actions (`ci.yml` + `release.yml` + `dependabot.yml`) с `Gitleaks`, проверкой SemVer-тега на `main` и опциональной подписью APK | Автоматизация quality/security gates, воспроизводимые релизы по тегам `v*.*.*` без хранения ключей в репозитории |
| 2026-12-26 | Скрытый жест входа в настройки: короткое нажатие + удержание 9 с (окно старта 3 с) | Заменена серия из 9 нажатий по запросу пользователя; `onLongPress` гасит `onTap`, чтобы при отпускании не запускалось повторное применение |
| 2026-12-26 | Векторная Android Adaptive Icon (точные пути/градиенты без `<monochrome>`) и очищенный `docs/assets/app-icon.svg` | Сохраняет многослойную цветную эмблему без слипания в пятно на Android 13 и корректно отображается в README на GitHub |
| 2026-12-26 | Отображение версии из `BuildConfig` над изолированным `MetallicSappLabel` в `PoweredBySappFooter` | Единый источник правды без runtime IPC и без покадровой перекомпозиции текста версии при анимации блика |
| 2026-12-26 | Универсальная документация и RAG-индекс для ИИ-агентов (`AGENTS.md`, `docs/ARCHITECTURE.md`, `llms.txt`, `CLAUDE.md`, `.github/copilot-instructions.md`, `.cursor/rules/project.mdc`) | Единый источник правды (DRY) для Codex/Antigravity/Claude/Copilot/Cursor и структурированная карта репозитория для RAG без дублирования правил |
