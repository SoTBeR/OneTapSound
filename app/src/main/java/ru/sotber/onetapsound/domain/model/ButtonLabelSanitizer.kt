package ru.sotber.onetapsound.domain.model

object ButtonLabelSanitizer {
    const val MAX_BUTTON_LABEL_LENGTH = 40

    fun sanitize(rawLabel: String): String {
        val cleaned = buildString(rawLabel.length) {
            for (character in rawLabel) {
                if (character == '\n' || character == '\r' || character == '\t') {
                    append(' ')
                } else if (!character.isISOControl()) {
                    append(character)
                }
            }
        }
        return cleaned
            .replace(MULTIPLE_SPACES_REGEX, " ")
            .trim()
            .take(MAX_BUTTON_LABEL_LENGTH)
    }

    private val MULTIPLE_SPACES_REGEX = Regex(" {2,}")
}
