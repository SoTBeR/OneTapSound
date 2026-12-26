<div align="center">
  <img src="docs/assets/app-icon.svg" width="128" height="128" alt="OneTapSound" />
  <h1>OneTapSound</h1>
  <p><a href="README.md">English</a> | <strong>Русский</strong></p>
  <p>
    <a href="https://github.com/SoTBeR/OneTapSound/actions/workflows/ci.yml"><img src="https://github.com/SoTBeR/OneTapSound/actions/workflows/ci.yml/badge.svg" alt="CI" /></a>
    <a href="https://github.com/SoTBeR/OneTapSound/releases"><img src="https://img.shields.io/github/v/release/SoTBeR/OneTapSound" alt="Latest Release" /></a>
    <img src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  </p>
  <p>Минималистичное Android-приложение, которое по <strong>одному нажатию</strong> восстанавливает заранее настроенный профиль звука, экрана и системного отклика на телефоне.</p>
</div>

## О проекте

OneTapSound создано для сценариев, когда настройки телефона нужно защитить от случайных изменений — например, на устройстве пожилого родственника.

- На **главном экране** расположена только одна крупная контрастная кнопка.
- Нажатие сразу восстанавливает сохранённый профиль без перехода в системные настройки Android и лишних диалогов.
- Все параметры находятся на **скрытом экране настроек**, который открывается специальным жестом.

Поддерживается **Android 9+ (API 28–37)** с адаптивной логикой под разные версии ОС и учётом особенностей **ColorOS (OPPO Reno 8T, Android 13+)**.

## Возможности

### Минималистичный главный экран
- Одна крупная круглая кнопка с мягкой spring-анимацией, сменой цвета и иконки состояния (`Готово` / `Частично применено` / `Ошибка`) и адаптивным тактильным откликом (`CONFIRM`/`REJECT` на Android 11+ с безопасным fallback на Android 9–10).
- Настраиваемая подпись кнопки (до 40 символов, с санитизацией управляющих символов и переводов строк).
- Никаких меню, счётчиков и подсказок о скрытом экране настроек.

### Скрытый вход в настройки
- Чтобы открыть экран настроек профиля:
  1. Сделайте **короткое нажатие** на главную кнопку.
  2. В течение **3 секунд** нажмите и **непрерывно удерживайте кнопку 9 секунд**.
- Если отпустить раньше 9 секунд, таймер сбрасывается; стандартный `onLongPress` поглощается, чтобы при отпускании профиль не применялся повторно.

### Настраиваемый профиль (с автосохранением)
Каждый блок можно независимо включать и отключать:

- **Громкость (6 потоков, 0–100%)**: Медиа, Звонки, Уведомления, Будильник, Разговор (динамик при вызове) и Системные звуки.
  - Строгий порядок применения: `DND Выкл` → `Режим звука` → `Громкость` → `Экран / Отклик` → `DND Вкл`.
  - Внутри громкости соблюдается порядок `SYSTEM → NOTIFICATION → RING`, чтобы на Android 13 / ColorOS связанные потоки не перезаписывали громкость звонка.
  - В режимах `Вибрация` и `Без звука` потоки `RING`, `NOTIFICATION` и `SYSTEM` пропускаются, чтобы Android не сбрасывал телефон обратно в обычный режим.
- **Режим звука**: Со звуком, Вибрация или Без звука.
- **Режим «Не беспокоить» (DND)**: Выкл, Приоритетные, Только будильники или Полная тишина.
- **Экран и яркость**: автояркость, ручная яркость (`5–100%` с безопасным нижним порогом и автоопределением максимума устройства — в том числе `1023`/`2047`/`4095` на ColorOS), таймаут отключения экрана (`15 сек` – `30 мин`), автоповорот.
- **Вибрация и системные звуки**: вибрация при звонке (адаптивно для Android 9–12 и Android 13+), тактильный отклик, звуки касаний.

### Темы и локализация
- **4 темы**: Системная, Светлая, Тёмная и **Монохром** (высококонтрастная ахроматическая палитра, подстраивающаяся под светлую/тёмную системную тему).
- Полная локализация на **русском** и **английском** языках.
- Поддержка Edge-to-Edge, `SplashScreen` и анимированный футер `Powered by SAPP` с диагональным металлическим бликом снизу-слева вверх-вправо.

### Инструменты администратора (скрытый экран)
- **Разделённые карточки разрешений**: отсутствующие права показываются **сверху** с кнопками перехода в системные настройки; полученные — **внизу**, статусы автоматически обновляются по `ON_RESUME`.
- **Считать с телефона**: переносит текущие параметры устройства в профиль после подтверждения через `AlertDialog`.
- **Проверить профиль**: сразу применяет профиль и показывает, сколько параметров применено или пропущено.
- **Сброс**: возвращает профиль к значениям по умолчанию с подтверждением.

## Безопасность и приватность

- **Нет доступа в интернет**: разрешение `INTERNET` отсутствует.
- **Минимальные права**: только `ACCESS_NOTIFICATION_POLICY` (Без звука / DND) и `WRITE_SETTINGS` (экран, автоповорот, таймаут, вибрация, звуки касаний).
- **Ограниченная видимость пакетов**: `<queries>` содержит только системные экраны настроек, которые открывает приложение.
- **Запрет бэкапа и переноса данных**: `android:allowBackup="false"` и явные исключения в `data_extraction_rules.xml` и `backup_rules.xml`.
- **Запрет cleartext-трафика**: `android:usesCleartextTraffic="false"`.
- **Оптимизация релизной сборки**: включены R8 (`optimization.enable = true`) и `isShrinkResources = true`.
- **Оффлайн-ресурсы**: встроенные начертания шрифта **Inter** и официальные векторные иконки **Material Symbols Rounded**.

## Стек и архитектура

- **Архитектура**: Clean Architecture (`domain` / `data` / `ui`) + MVVM + UDF (`sealed interface UiState`, `StateFlow`).
- **Язык и сборка**: Kotlin `2.2.10`, AGP `9.3.3` (built-in Kotlin), KSP2 `2.3.16`, Gradle Version Catalog.
- **UI**: Jetpack Compose (Material 3), система дизайн-токенов (`Spacing`, `Blur`, `Shape`, `Color`, `Type`, `Theme`), шиммер-скелетоны.
- **DI и навигация**: Dagger Hilt `2.61`, Jetpack Navigation 3 (`1.2.2`), `kotlinx-serialization-json` `1.9.0`.
- **Хранилище**: Jetpack DataStore Preferences `1.3.0`.
- **Тесты**: JUnit 4 + `kotlinx-coroutines-test` с детерминированными in-memory фейками (use cases, детектор тапа/удержания, маппер громкости/яркости, санитизация подписи и ViewModels).

## Сборка и тесты

Требуются **JDK 25** (`gradle/gradle-daemon-jvm.properties`) и Android SDK (`compileSdk 37`).

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleRelease
```

На Linux / macOS:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

### Локальная подпись release APK

1. Скопируйте `keystore.properties.example` в `keystore.properties` (файл игнорируется Git).
2. Укажите путь `storeFile` к вашему ключу внутри игнорируемой папки `keystore/` и заполните `storePassword`, `keyAlias` и `keyPassword`.
3. Запустите `.\gradlew.bat assembleRelease` — готовый подписанный APK появится в `app\build\outputs\apk\release\app-release.apk`.

Переменные окружения `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` и `ANDROID_KEY_PASSWORD` имеют приоритет над `keystore.properties` (используются в CI).

## CI/CD и релизы

- **[`.github/workflows/ci.yml`](.github/workflows/ci.yml)** (на push/PR в `main` и `dev`): проверка секретов через Gitleaks → unit-тесты → Android Lint → сборки Debug и Release → сохранение отчётов и `mapping.txt`.
- **[`.github/workflows/release.yml`](.github/workflows/release.yml)** (на push SemVer-тегов `v*.*.*`): проверка формата тега и принадлежности коммита ветке `main` → Gitleaks → тесты и lint → опциональная подпись из GitHub Secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`) с гарантированным удалением временного keystore → публикация **GitHub Release** с APK, R8 `mapping.txt` и `SHA256SUMS.txt`.
- **[`.github/dependabot.yml`](.github/dependabot.yml)**: еженедельное обновление зависимостей Gradle и GitHub Actions.
