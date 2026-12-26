package ru.sotber.onetapsound.domain.model

enum class DndModeOption(val storageKey: String) {
    OFF("off"),
    PRIORITY("priority"),
    ALARMS_ONLY("alarms_only"),
    TOTAL_SILENCE("total_silence");

    companion object {
        val DEFAULT = OFF

        fun fromStorageKey(key: String?): DndModeOption =
            entries.find { it.storageKey == key } ?: DEFAULT
    }
}
