# План разработки — OneTapSound

> Единый источник правды о текущем этапе разработки, принятых решениях и прогрессе между чатами.

## Текущий статус (Handoff)

- **Активный этап**: Этап 5 — UI-экраны (`Home`, `SecretSettings`, `AppRoot`, `MainActivity`) — **ожидание иконок**
- **Активная ветка**: `feat/mvp-core`
- **Последнее выполненное**: Этапы 1–4 полностью реализованы, компиляция (`compileDebugKotlin`) и все 28 JVM unit-тестов (`testDebugUnitTest`) зелёные без предупреждений
- **Следующий шаг**: после добавления пользователем 13 векторных иконок `ic_*.xml` в `app/src/main/res/drawable/` реализовать Этап 5 (`Home`, `SecretSettings`, `AppRoot`, `MainActivity`), выполнить `assembleDebug`, `assembleRelease`, `lintDebug` и влить `feat/mvp-core` в `dev`
- **Блокеры / открытые вопросы**: в `app/src/main/res/drawable/` отсутствуют 13 пользовательских файлов `ic_*.xml` (список ниже)
- **Обновлено**: 2026-12-26

---

## Цели и границы

- **Цель**: Android-приложение `OneTapSound` (`ru.sotber.onetapsound`, `minSdk = 28` / Android 9+, целевое устройство OPPO Reno 8T / ColorOS Android 13+) для восстановления профиля звука, экрана и системных параметров по одному нажатию, со скрытым экраном настроек (9 нажатий за 5 секунд).
- **Вне рамок (YAGNI)**: виджет рабочего стола, плитка Quick Settings, несколько профилей, облачная синхронизация.

## Ключевые требования безопасности и оптимизации

- **Безопасность**: отсутствие разрешения `INTERNET`, `allowBackup="false"`, только минимальные права `ACCESS_NOTIFICATION_POLICY` и `WRITE_SETTINGS`, строгая валидация/clamping всех значений, санитизация подписи кнопки, скрытый экран недоступен через внешние Intent.
- **Оптимизация**: release-оптимизация R8 (`optimization.enable = true`, `isShrinkResources = true`), отсутствие тяжёлых операций на main thread, асинхронный `DataStore`, детерминированные unit-тесты, адаптивное ветвление по `Build.VERSION.SDK_INT`.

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

### Этап 5. Проверка иконок и UI-экраны (`Home`, `SecretSettings`, `AppRoot`, `MainActivity`)
**Критерий готовности**: все 13 пользовательских иконок добавлены, экраны реализованы, `testDebugUnitTest`, `assembleDebug`, `assembleRelease` и `lintDebug` зелёные.

- [!] Проверить наличие 13 файлов `ic_*.xml` в `app/src/main/res/drawable/` (ожидание добавления пользователем)
- [ ] Реализовать главный экран (`ui/screens/home/`)
- [ ] Реализовать скрытый экран настроек (`ui/screens/settings/`)
- [ ] Реализовать `navigation/AppRoot.kt` и обновить `MainActivity.kt`
- [ ] Выполнить полную проверку сборки и тестов, влить `feat/mvp-core` в `dev`

---

## Необходимые векторные иконки (для добавления пользователем)

Директория: `app/src/main/res/drawable/` (формат Android Vector Drawable, `24dp × 24dp`, цвет `#000000` под `tint`):

- `ic_sound_restore.xml` — основная иконка на главной кнопке (состояние ожидания)
- `ic_check.xml` — кнопка в состоянии «Готово» + статус выданного разрешения
- `ic_arrow_back.xml` — кнопка «Назад» в `TopAppBar` скрытого экрана
- `ic_warning.xml` — индикатор отсутствующего разрешения / частичного применения
- `ic_volume.xml` — секция «Громкость»
- `ic_ringer_mode.xml` — секция «Режим звука»
- `ic_dnd.xml` — секция «Не беспокоить»
- `ic_display.xml` — секция «Экран и яркость»
- `ic_vibration.xml` — секция «Вибрация и системные звуки»
- `ic_appearance.xml` — секция «Оформление и главная кнопка»
- `ic_download_device.xml` — кнопка «Считать текущие настройки с телефона»
- `ic_play_test.xml` — кнопка «Проверить профиль сейчас»
- `ic_reset.xml` — кнопка сброса профиля в `TopAppBar` скрытого экрана

---

## Принятые архитектурные решения (ADR)

| Дата | Решение | Почему выбрано (и что отклонили) |
| :--- | :--- | :--- |
| 2026-12-26 | Главный экран для пожилого родственника: 1 крупная кнопка, скрытый вход 9 нажатий / 5 сек, без перехода в системные настройки | Защита от случайного сбоя настроек; управление правами остаётся только на скрытом экране |
| 2026-12-26 | Максимально полный профиль (6 громкостей, режим звука, 4 уровня DND, яркость/автояркость, таймаут, автоповорот, вибро/системные звуки) с индивидуальными флагами `isEnabled` | Покрывает все настройки, которые пользователь может случайно сбить без root |
| 2026-12-26 | `minSdk = 28` (Android 9+) с адаптивным ветвлением по `Build.VERSION.SDK_INT` | Все нужные AudioManager/DND/Settings.System API и современные библиотеки AndroidX поддерживают API 28; ветвления сохраняют лучший UX на новых версиях |
| 2026-12-26 | AGP 9.3.3 built-in Kotlin + KSP2 + Hilt 2.61 + Navigation 3 (`1.2.2`) + DataStore (`1.3.0`) | Актуальный стабильный стек без устаревших `kapt`/`kotlin-android` и строковых роутов |
| 2026-12-26 | `kotlinx-serialization-json:1.9.0` вместо `1.13.0` | `1.13.0` транзитивно тянула `kotlin-stdlib:2.4.10` (метаданные 2.4.0), несовместимую с компилятором Kotlin `2.2.10` |
| 2026-12-26 | Оффлайн-типографика `FontFamily.SansSerif` без `ui-text-google-fonts` | Приложение работает без разрешения `INTERNET` и без внешних сертификатов Google Play Services; при желании можно подключить локальный `res/font/inter_variable.ttf` |
| 2026-12-26 | Строгий порядок применения: `DND Off` → `RingerMode` → `Volumes` (защита `VIBRATE`/`SILENT`) → `Display/Feedback` → `DND On` | Исключает сброс беззвучного режима и игнорирование громкости на ColorOS |
| 2026-12-26 | Автоопределение `config_screenBrightnessSettingMaximum` с fallback `255` и порогом `5%` | На OPPO ColorOS максимум яркости бывает `1023`/`2047`/`4095`; порог `5%` не даёт погасить экран |
| 2026-12-26 | 13 пользовательских иконок через `R.drawable.*` | Соблюдение запрета на генерацию и имитацию иконок кодом |
