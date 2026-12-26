package ru.sotber.onetapsound.domain.usecase

import javax.inject.Inject

/**
 * Потокобезопасный детектор скрытого жеста открытия настроек:
 * короткое нажатие, после которого нужно начать удержание в пределах 3 секунд
 * и непрерывно удерживать кнопку 9 секунд.
 */
class SecretTapDetector @Inject constructor(
    private val clockMs: () -> Long,
) {
    private var lastTapTimestampMs: Long = NO_TAP_TIMESTAMP
    private val lock = Any()

    fun registerTap() = synchronized(lock) {
        lastTapTimestampMs = clockMs()
    }

    fun tryStartSecretHold(): Boolean = synchronized(lock) {
        val tapTimestampMs = lastTapTimestampMs
        lastTapTimestampMs = NO_TAP_TIMESTAMP

        if (tapTimestampMs == NO_TAP_TIMESTAMP) return@synchronized false

        val nowMs = clockMs()
        // Если часы сдвинулись назад, отклоняем жест, чтобы не допустить ложного открытия.
        if (nowMs < tapTimestampMs) return@synchronized false

        nowMs - tapTimestampMs <= HOLD_START_WINDOW_MS
    }

    fun reset() = synchronized(lock) {
        lastTapTimestampMs = NO_TAP_TIMESTAMP
    }

    companion object {
        const val HOLD_START_WINDOW_MS = 3_000L
        const val REQUIRED_HOLD_DURATION_MS = 9_000L
        private const val NO_TAP_TIMESTAMP = -1L
    }
}
