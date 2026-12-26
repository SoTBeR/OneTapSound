package ru.sotber.onetapsound.domain.repository

import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.DeviceSettingsSnapshot
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption

interface SystemSettingsGateway {
    fun setDndMode(mode: DndModeOption): Boolean

    fun setRingerMode(mode: RingerModeOption): Boolean

    fun getCurrentRingerMode(): RingerModeOption

    fun setStreamVolumePercent(stream: AudioStreamType, percent: Int): Boolean

    fun setAutoBrightness(enabled: Boolean): Boolean

    fun setBrightnessPercent(percent: Int): Boolean

    fun setScreenTimeoutMs(durationMs: Long): Boolean

    fun setAutoRotate(enabled: Boolean): Boolean

    fun setVibrateWhenRinging(enabled: Boolean): Boolean

    fun setHapticFeedbackEnabled(enabled: Boolean): Boolean

    fun setTouchSoundsEnabled(enabled: Boolean): Boolean

    fun setLockScreenSoundsEnabled(enabled: Boolean): Boolean

    fun captureCurrentSettings(): DeviceSettingsSnapshot
}
