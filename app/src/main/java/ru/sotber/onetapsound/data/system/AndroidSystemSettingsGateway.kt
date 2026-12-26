package ru.sotber.onetapsound.data.system

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Context
import android.content.res.Resources
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.DeviceSettingsSnapshot
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.domain.model.VolumeLevels
import ru.sotber.onetapsound.domain.repository.SystemSettingsGateway
import ru.sotber.onetapsound.domain.usecase.VolumePercentMapper

@Singleton
class AndroidSystemSettingsGateway @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val audioManager: AudioManager,
    private val notificationManager: NotificationManager,
) : SystemSettingsGateway {

    private val contentResolver get() = context.contentResolver

    private val brightnessBounds: Pair<Int, Int> by lazy { resolveBrightnessBounds() }

    override fun setDndMode(mode: DndModeOption): Boolean = runCatching {
        val filter = when (mode) {
            DndModeOption.OFF -> NotificationManager.INTERRUPTION_FILTER_ALL
            DndModeOption.PRIORITY -> NotificationManager.INTERRUPTION_FILTER_PRIORITY
            DndModeOption.ALARMS_ONLY -> NotificationManager.INTERRUPTION_FILTER_ALARMS
            DndModeOption.TOTAL_SILENCE -> NotificationManager.INTERRUPTION_FILTER_NONE
        }
        notificationManager.setInterruptionFilter(filter)
        true
    }.getOrDefault(false)

    override fun setRingerMode(mode: RingerModeOption): Boolean = runCatching {
        val androidMode = when (mode) {
            RingerModeOption.NORMAL -> AudioManager.RINGER_MODE_NORMAL
            RingerModeOption.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
            RingerModeOption.SILENT -> AudioManager.RINGER_MODE_SILENT
        }
        audioManager.ringerMode = androidMode
        true
    }.getOrDefault(false)

    override fun getCurrentRingerMode(): RingerModeOption = runCatching {
        when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_VIBRATE -> RingerModeOption.VIBRATE
            AudioManager.RINGER_MODE_SILENT -> RingerModeOption.SILENT
            else -> RingerModeOption.NORMAL
        }
    }.getOrDefault(RingerModeOption.NORMAL)

    @SuppressLint("WrongConstant")
    override fun setStreamVolumePercent(stream: AudioStreamType, percent: Int): Boolean =
        runCatching {
            val androidStream = stream.toAndroidStream()
            val minStep = audioManager.getStreamMinVolume(androidStream)
            val maxStep = audioManager.getStreamMaxVolume(androidStream)
            val targetStep = VolumePercentMapper.percentToStep(percent, minStep, maxStep)
            // 0 = применить громкость тихо, без системного диалога и тестового сигнала.
            audioManager.setStreamVolume(androidStream, targetStep, VOLUME_FLAG_NONE)
            true
        }.getOrDefault(false)

    override fun setAutoBrightness(enabled: Boolean): Boolean = runCatching {
        val mode = if (enabled) {
            Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } else {
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        }
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, mode)
    }.getOrDefault(false)

    override fun setBrightnessPercent(percent: Int): Boolean = runCatching {
        val (minRaw, maxRaw) = brightnessBounds
        val rawValue = VolumePercentMapper.brightnessPercentToRaw(percent, minRaw, maxRaw)
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, rawValue)
    }.getOrDefault(false)

    override fun setScreenTimeoutMs(durationMs: Long): Boolean = runCatching {
        val safeDuration = durationMs.coerceIn(MIN_TIMEOUT_MS, MAX_TIMEOUT_MS).toInt()
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, safeDuration)
    }.getOrDefault(false)

    override fun setAutoRotate(enabled: Boolean): Boolean = runCatching {
        Settings.System.putInt(
            contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            if (enabled) FLAG_ENABLED else FLAG_DISABLED,
        )
    }.getOrDefault(false)

    override fun setVibrateWhenRinging(enabled: Boolean): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // На Android 13+ основной настройкой выступает интенсивность вибрации звонка;
            // дополнительно синхронизируем старый ключ для совместимости с OEM (ColorOS).
            val intensity = if (enabled) DEFAULT_RING_VIBRATION_INTENSITY else FLAG_DISABLED
            val intensityApplied = putSystemIntSafely(KEY_RING_VIBRATION_INTENSITY, intensity)
            val legacyApplied = putSystemIntSafely(
                KEY_VIBRATE_WHEN_RINGING,
                if (enabled) FLAG_ENABLED else FLAG_DISABLED,
            )
            intensityApplied || legacyApplied
        } else {
            putSystemIntSafely(
                KEY_VIBRATE_WHEN_RINGING,
                if (enabled) FLAG_ENABLED else FLAG_DISABLED,
            )
        }
    }

    override fun setHapticFeedbackEnabled(enabled: Boolean): Boolean =
        putSystemIntSafely(
            KEY_HAPTIC_FEEDBACK_ENABLED,
            if (enabled) FLAG_ENABLED else FLAG_DISABLED,
        )

    override fun setTouchSoundsEnabled(enabled: Boolean): Boolean =
        putSystemIntSafely(
            Settings.System.SOUND_EFFECTS_ENABLED,
            if (enabled) FLAG_ENABLED else FLAG_DISABLED,
        )

    override fun setLockScreenSoundsEnabled(enabled: Boolean): Boolean =
        putSystemIntSafely(
            KEY_LOCKSCREEN_SOUNDS_ENABLED,
            if (enabled) FLAG_ENABLED else FLAG_DISABLED,
        )

    override fun captureCurrentSettings(): DeviceSettingsSnapshot = DeviceSettingsSnapshot(
        volumes = readCurrentVolumes(),
        ringerMode = runCatching { getCurrentRingerMode() }.getOrNull(),
        dndMode = readCurrentDndMode(),
        autoBrightness = readSystemBoolean(Settings.System.SCREEN_BRIGHTNESS_MODE) { mode ->
            mode == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        },
        brightnessPercent = readCurrentBrightnessPercent(),
        screenTimeout = readSystemInt(Settings.System.SCREEN_OFF_TIMEOUT)?.let { timeoutMs ->
            ScreenTimeoutOption.nearestTo(timeoutMs.toLong())
        },
        autoRotate = readSystemBoolean(Settings.System.ACCELEROMETER_ROTATION) { value ->
            value == FLAG_ENABLED
        },
        vibrateWhenRinging = readCurrentVibrateWhenRinging(),
        hapticFeedbackEnabled = readSystemBoolean(KEY_HAPTIC_FEEDBACK_ENABLED) { value ->
            value == FLAG_ENABLED
        },
        touchSoundsEnabled = readSystemBoolean(Settings.System.SOUND_EFFECTS_ENABLED) { value ->
            value == FLAG_ENABLED
        },
        lockScreenSoundsEnabled = readSystemBoolean(KEY_LOCKSCREEN_SOUNDS_ENABLED) { value ->
            value == FLAG_ENABLED
        },
    )

    private fun readCurrentVolumes(): VolumeLevels? = runCatching {
        VolumeLevels(
            mediaPercent = readStreamPercent(AudioStreamType.MEDIA),
            ringPercent = readStreamPercent(AudioStreamType.RING),
            notificationPercent = readStreamPercent(AudioStreamType.NOTIFICATION),
            alarmPercent = readStreamPercent(AudioStreamType.ALARM),
            voiceCallPercent = readStreamPercent(AudioStreamType.VOICE_CALL),
            systemPercent = readStreamPercent(AudioStreamType.SYSTEM),
        )
    }.getOrNull()

    private fun readStreamPercent(stream: AudioStreamType): Int {
        val androidStream = stream.toAndroidStream()
        val minStep = audioManager.getStreamMinVolume(androidStream)
        val maxStep = audioManager.getStreamMaxVolume(androidStream)
        val currentStep = audioManager.getStreamVolume(androidStream)
        return VolumePercentMapper.stepToPercent(currentStep, minStep, maxStep)
    }

    private fun readCurrentDndMode(): DndModeOption? = runCatching {
        when (notificationManager.currentInterruptionFilter) {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY -> DndModeOption.PRIORITY
            NotificationManager.INTERRUPTION_FILTER_ALARMS -> DndModeOption.ALARMS_ONLY
            NotificationManager.INTERRUPTION_FILTER_NONE -> DndModeOption.TOTAL_SILENCE
            NotificationManager.INTERRUPTION_FILTER_ALL -> DndModeOption.OFF
            else -> null
        }
    }.getOrNull()

    private fun readCurrentBrightnessPercent(): Int? {
        val raw = readSystemInt(Settings.System.SCREEN_BRIGHTNESS) ?: return null
        val (minRaw, maxRaw) = brightnessBounds
        return VolumePercentMapper.rawBrightnessToPercent(raw, minRaw, maxRaw)
    }

    private fun readCurrentVibrateWhenRinging(): Boolean? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            readSystemInt(KEY_RING_VIBRATION_INTENSITY)?.let { intensity ->
                return intensity > FLAG_DISABLED
            }
        }
        return readSystemBoolean(KEY_VIBRATE_WHEN_RINGING) { value -> value == FLAG_ENABLED }
    }

    private fun resolveBrightnessBounds(): Pair<Int, Int> {
        val systemResources = Resources.getSystem()
        val minRaw = readSystemIntegerResource(
            resources = systemResources,
            name = RES_BRIGHTNESS_MIN,
            fallback = DEFAULT_BRIGHTNESS_MIN,
        )
        // На OPPO ColorOS потолок яркости может быть 1023/2047/4095 вместо стандартных 255.
        val maxRaw = readSystemIntegerResource(
            resources = systemResources,
            name = RES_BRIGHTNESS_MAX,
            fallback = DEFAULT_BRIGHTNESS_MAX,
        )
        return if (maxRaw > minRaw) minRaw to maxRaw else DEFAULT_BRIGHTNESS_MIN to DEFAULT_BRIGHTNESS_MAX
    }

    @SuppressLint("DiscouragedApi")
    private fun readSystemIntegerResource(
        resources: Resources,
        name: String,
        fallback: Int,
    ): Int = runCatching {
        val resId = resources.getIdentifier(name, RES_TYPE_INTEGER, RES_PACKAGE_ANDROID)
        if (resId != 0) resources.getInteger(resId) else fallback
    }.getOrDefault(fallback)

    private fun putSystemIntSafely(key: String, value: Int): Boolean = runCatching {
        Settings.System.putInt(contentResolver, key, value)
    }.getOrDefault(false)

    private fun readSystemInt(key: String): Int? = runCatching {
        Settings.System.getInt(contentResolver, key)
    }.getOrNull()

    private fun readSystemBoolean(key: String, mapper: (Int) -> Boolean): Boolean? =
        readSystemInt(key)?.let(mapper)

    private fun AudioStreamType.toAndroidStream(): Int = when (this) {
        AudioStreamType.MEDIA -> AudioManager.STREAM_MUSIC
        AudioStreamType.RING -> AudioManager.STREAM_RING
        AudioStreamType.NOTIFICATION -> AudioManager.STREAM_NOTIFICATION
        AudioStreamType.ALARM -> AudioManager.STREAM_ALARM
        AudioStreamType.VOICE_CALL -> AudioManager.STREAM_VOICE_CALL
        AudioStreamType.SYSTEM -> AudioManager.STREAM_SYSTEM
    }

    companion object {
        private const val VOLUME_FLAG_NONE = 0
        private const val FLAG_DISABLED = 0
        private const val FLAG_ENABLED = 1
        private const val DEFAULT_RING_VIBRATION_INTENSITY = 2

        private const val MIN_TIMEOUT_MS = 15_000L
        private const val MAX_TIMEOUT_MS = 1_800_000L

        private const val DEFAULT_BRIGHTNESS_MIN = 0
        private const val DEFAULT_BRIGHTNESS_MAX = 255
        private const val RES_BRIGHTNESS_MIN = "config_screenBrightnessSettingMinimum"
        private const val RES_BRIGHTNESS_MAX = "config_screenBrightnessSettingMaximum"
        private const val RES_TYPE_INTEGER = "integer"
        private const val RES_PACKAGE_ANDROID = "android"

        private const val KEY_RING_VIBRATION_INTENSITY = "ring_vibration_intensity"
        private const val KEY_VIBRATE_WHEN_RINGING = "vibrate_when_ringing"
        private const val KEY_HAPTIC_FEEDBACK_ENABLED = "haptic_feedback_enabled"
        private const val KEY_LOCKSCREEN_SOUNDS_ENABLED = "lockscreen_sounds_enabled"
    }
}
