package ru.sotber.onetapsound.domain.model

import kotlin.math.abs

enum class ScreenTimeoutOption(
    val storageKey: String,
    val durationMs: Long,
) {
    SEC_15("15s", 15_000L),
    SEC_30("30s", 30_000L),
    MIN_1("1m", 60_000L),
    MIN_2("2m", 120_000L),
    MIN_5("5m", 300_000L),
    MIN_10("10m", 600_000L),
    MIN_30("30m", 1_800_000L);

    companion object {
        val DEFAULT = MIN_2

        fun fromStorageKey(key: String?): ScreenTimeoutOption =
            entries.find { it.storageKey == key } ?: DEFAULT

        fun nearestTo(durationMs: Long): ScreenTimeoutOption =
            entries.minByOrNull { abs(it.durationMs - durationMs) } ?: DEFAULT
    }
}
