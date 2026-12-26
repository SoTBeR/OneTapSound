package ru.sotber.onetapsound.domain.usecase

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecretTapDetectorTest {

    @Test
    fun `does not trigger on eight taps within window`() {
        var nowMs = 1_000L
        val detector = SecretTapDetector(clockMs = { nowMs })

        repeat(8) { index ->
            nowMs = 1_000L + index * 200L
            assertFalse(detector.registerTap())
        }
    }

    @Test
    fun `triggers on ninth tap at exact window boundary and resets`() {
        var nowMs = 0L
        val detector = SecretTapDetector(clockMs = { nowMs })

        repeat(8) {
            assertFalse(detector.registerTap())
            nowMs += 625L
        }
        assertTrue(nowMs == 5_000L)
        assertTrue(detector.registerTap())

        // После срабатывания серия должна начинаться заново.
        repeat(8) {
            nowMs += 100L
            assertFalse(detector.registerTap())
        }
        nowMs += 100L
        assertTrue(detector.registerTap())
    }

    @Test
    fun `drops oldest tap outside five second window`() {
        var nowMs = 0L
        val detector = SecretTapDetector(clockMs = { nowMs })

        // 1-е нажатие в 0 мс, 2..8 в 1000..1600 мс.
        assertFalse(detector.registerTap())
        for (i in 0 until 7) {
            nowMs = 1_000L + i * 100L
            assertFalse(detector.registerTap())
        }

        // 9-е нажатие в 5001 мс: 1-е выпало из окна.
        nowMs = 5_001L
        assertFalse(detector.registerTap())

        // 10-е нажатие в 5100 мс: в окне [100..5100] уже 9 нажатий.
        nowMs = 5_100L
        assertTrue(detector.registerTap())
    }

    @Test
    fun `resets history when clock moves backwards`() {
        var nowMs = 10_000L
        val detector = SecretTapDetector(clockMs = { nowMs })

        repeat(8) {
            nowMs += 100L
            assertFalse(detector.registerTap())
        }

        // Сдвиг часов назад не должен вызывать ложное срабатывание.
        nowMs = 5_000L
        assertFalse(detector.registerTap())
    }
}
