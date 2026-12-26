package ru.sotber.onetapsound.domain.model

data class SoundProfile(
    val isVolumeEnabled: Boolean = true,
    val volumes: VolumeLevels = VolumeLevels.DEFAULT,
    val isRingerModeEnabled: Boolean = true,
    val ringerMode: RingerModeOption = RingerModeOption.DEFAULT,
    val isDndEnabled: Boolean = true,
    val dndMode: DndModeOption = DndModeOption.DEFAULT,
    val display: DisplaySettings = DisplaySettings.DEFAULT,
    val systemFeedback: SystemFeedbackSettings = SystemFeedbackSettings.DEFAULT,
) {
    fun sanitized(): SoundProfile = copy(
        volumes = volumes.clamped(),
        display = display.clamped(),
    )

    fun hasEnabledSections(): Boolean =
        isVolumeEnabled ||
            isRingerModeEnabled ||
            isDndEnabled ||
            display.isEnabled ||
            systemFeedback.isEnabled

    companion object {
        val DEFAULT = SoundProfile()
    }
}
