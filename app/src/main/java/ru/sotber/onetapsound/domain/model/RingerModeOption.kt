package ru.sotber.onetapsound.domain.model

enum class RingerModeOption(val storageKey: String) {
    NORMAL("normal"),
    VIBRATE("vibrate"),
    SILENT("silent");

    companion object {
        val DEFAULT = NORMAL

        fun fromStorageKey(key: String?): RingerModeOption =
            entries.find { it.storageKey == key } ?: DEFAULT
    }
}
