package ru.sotber.onetapsound.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ButtonLabelSanitizerTest {

    @Test
    fun `trims blank and collapses whitespace and newlines`() {
        assertEquals("", ButtonLabelSanitizer.sanitize("   \n\t  "))
        assertEquals("Восстановить звук", ButtonLabelSanitizer.sanitize("  Восстановить\n\t  звук  "))
    }

    @Test
    fun `removes iso control characters`() {
        assertEquals("Звук", ButtonLabelSanitizer.sanitize("Зв\u0000у\u0007к"))
    }

    @Test
    fun `truncates labels longer than max length`() {
        val exact = "a".repeat(ButtonLabelSanitizer.MAX_BUTTON_LABEL_LENGTH)
        val tooLong = "a".repeat(ButtonLabelSanitizer.MAX_BUTTON_LABEL_LENGTH + 10)

        assertEquals(exact, ButtonLabelSanitizer.sanitize(exact))
        assertEquals(exact, ButtonLabelSanitizer.sanitize(tooLong))
    }
}
