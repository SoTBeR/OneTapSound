package ru.sotber.onetapsound.domain.model

data class SystemFeedbackSettings(
    val isEnabled: Boolean = true,
    val vibrateWhenRinging: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val touchSoundsEnabled: Boolean = false,
    val lockScreenSoundsEnabled: Boolean = false,
) {
    companion object {
        val DEFAULT = SystemFeedbackSettings()
    }
}
