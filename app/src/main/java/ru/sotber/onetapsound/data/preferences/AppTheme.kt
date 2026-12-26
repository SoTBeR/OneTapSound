package ru.sotber.onetapsound.data.preferences

import androidx.annotation.StringRes
import ru.sotber.onetapsound.R

enum class AppTheme(
    val storageKey: String,
    @param:StringRes val labelResId: Int,
    val isDark: Boolean?,
) {
    SYSTEM(
        storageKey = "system",
        labelResId = R.string.theme_system,
        isDark = null,
    ),
    LIGHT(
        storageKey = "light",
        labelResId = R.string.theme_light,
        isDark = false,
    ),
    DARK(
        storageKey = "dark",
        labelResId = R.string.theme_dark,
        isDark = true,
    ),
    MONOCHROME(
        storageKey = "monochrome",
        labelResId = R.string.theme_monochrome,
        isDark = null,
    );

    companion object {
        val DEFAULT = SYSTEM

        fun fromStorageKey(key: String?): AppTheme =
            entries.find { it.storageKey == key } ?: DEFAULT
    }
}
