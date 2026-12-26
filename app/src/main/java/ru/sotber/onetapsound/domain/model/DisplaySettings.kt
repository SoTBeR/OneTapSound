package ru.sotber.onetapsound.domain.model

data class DisplaySettings(
    val isEnabled: Boolean = true,
    val autoBrightness: Boolean = true,
    val brightnessPercent: Int = DEFAULT_BRIGHTNESS_PERCENT,
    val screenTimeout: ScreenTimeoutOption = ScreenTimeoutOption.DEFAULT,
    val autoRotate: Boolean = false,
) {
    fun clamped(): DisplaySettings = copy(
        brightnessPercent = brightnessPercent.coerceIn(
            MIN_SAFE_BRIGHTNESS_PERCENT,
            MAX_BRIGHTNESS_PERCENT,
        ),
    )

    companion object {
        // Минимальный порог не даёт случайно погасить экран до полной нечитаемости.
        const val MIN_SAFE_BRIGHTNESS_PERCENT = 5
        const val MAX_BRIGHTNESS_PERCENT = 100
        const val DEFAULT_BRIGHTNESS_PERCENT = 75

        val DEFAULT = DisplaySettings()
    }
}
