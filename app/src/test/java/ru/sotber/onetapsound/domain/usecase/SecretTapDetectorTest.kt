package ru.sotber.onetapsound.domain.usecase

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecretTapDetectorTest {

    @Test
    fun `does not allow secret hold without prior tap`() {
        val detector = SecretTapDetector(clockMs = { 1_000L })

        assertFalse(detector.tryStartSecretHold())
    }

    @Test
    fun `allows secret hold within window boundary and consumes tap`() {
        var nowMs = 1_000L
        val detector = SecretTapDetector(clockMs = { nowMs })

        detector.registerTap()
        nowMs = 1_000L + SecretTapDetector.HOLD_START_WINDOW_MS

        assertTrue(detector.tryStartSecretHold())
        // Повторный старт удержания без нового короткого тапа запрещён.
        assertFalse(detector.tryStartSecretHold())

        detector.registerTap()
        nowMs += 500L
        assertTrue(detector.tryStartSecretHold())
    }

    @Test
    fun `rejects secret hold after window expires`() {
        var nowMs = 1_000L
        val detector = SecretTapDetector(clockMs = { nowMs })

        detector.registerTap()
        nowMs = 1_000L + SecretTapDetector.HOLD_START_WINDOW_MS + 1L

        assertFalse(detector.tryStartSecretHold())
    }

    @Test
    fun `rejects secret hold when clock moves backwards`() {
        var nowMs = 10_000L
        val detector = SecretTapDetector(clockMs = { nowMs })

        detector.registerTap()
        nowMs = 9_500L

        assertFalse(detector.tryStartSecretHold())
    }
}
