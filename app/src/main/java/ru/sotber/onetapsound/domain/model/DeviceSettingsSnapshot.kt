package ru.sotber.onetapsound.domain.model

data class DeviceSettingsSnapshot(
    val volumes: VolumeLevels?,
    val ringerMode: RingerModeOption?,
    val dndMode: DndModeOption?,
    val autoBrightness: Boolean?,
    val brightnessPercent: Int?,
    val screenTimeout: ScreenTimeoutOption?,
    val autoRotate: Boolean?,
    val vibrateWhenRinging: Boolean?,
    val hapticFeedbackEnabled: Boolean?,
    val touchSoundsEnabled: Boolean?,
    val lockScreenSoundsEnabled: Boolean?,
)
