package ru.sotber.onetapsound.domain.usecase

import javax.inject.Inject

/**
 * Потокобезопасный детектор скрытого жеста открытия настроек:
 * 9 нажатий в пределах скользящего окна 5 секунд.
 */
class SecretTapDetector @Inject constructor(
    private val clockMs: () -> Long,
) {
    private val tapTimestampsMs = ArrayDeque<Long>(REQUIRED_TAP_COUNT)
    private val lock = Any()

    fun registerTap(): Boolean = synchronized(lock) {
        val nowMs = clockMs()
        val lastTimestampMs = tapTimestampsMs.lastOrNull()
        // Если часы сдвинулись назад, сбрасываем историю, чтобы не ломать окно.
        if (lastTimestampMs != null && nowMs < lastTimestampMs) {
            tapTimestampsMs.clear()
        }

        val windowStartMs = nowMs - WINDOW_DURATION_MS
        while (tapTimestampsMs.isNotEmpty() && tapTimestampsMs.first() < windowStartMs) {
            tapTimestampsMs.removeFirst()
        }

        tapTimestampsMs.addLast(nowMs)
        if (tapTimestampsMs.size >= REQUIRED_TAP_COUNT) {
            tapTimestampsMs.clear()
            return@synchronized true
        }
        false
    }

    fun reset() = synchronized(lock) {
        tapTimestampsMs.clear()
    }

    companion object {
        const val REQUIRED_TAP_COUNT = 9
        const val WINDOW_DURATION_MS = 5_000L
    }
}
