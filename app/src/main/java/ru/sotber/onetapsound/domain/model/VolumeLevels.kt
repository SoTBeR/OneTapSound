package ru.sotber.onetapsound.domain.model

data class VolumeLevels(
    val mediaPercent: Int = DEFAULT_MEDIA_PERCENT,
    val ringPercent: Int = DEFAULT_RING_PERCENT,
    val notificationPercent: Int = DEFAULT_NOTIFICATION_PERCENT,
    val alarmPercent: Int = DEFAULT_ALARM_PERCENT,
    val voiceCallPercent: Int = DEFAULT_VOICE_CALL_PERCENT,
    val systemPercent: Int = DEFAULT_SYSTEM_PERCENT,
) {
    fun clamped(): VolumeLevels = VolumeLevels(
        mediaPercent = mediaPercent.coerceIn(MIN_PERCENT, MAX_PERCENT),
        ringPercent = ringPercent.coerceIn(MIN_PERCENT, MAX_PERCENT),
        notificationPercent = notificationPercent.coerceIn(MIN_PERCENT, MAX_PERCENT),
        alarmPercent = alarmPercent.coerceIn(MIN_PERCENT, MAX_PERCENT),
        voiceCallPercent = voiceCallPercent.coerceIn(MIN_PERCENT, MAX_PERCENT),
        systemPercent = systemPercent.coerceIn(MIN_PERCENT, MAX_PERCENT),
    )

    fun percentFor(stream: AudioStreamType): Int = when (stream) {
        AudioStreamType.MEDIA -> mediaPercent
        AudioStreamType.RING -> ringPercent
        AudioStreamType.NOTIFICATION -> notificationPercent
        AudioStreamType.ALARM -> alarmPercent
        AudioStreamType.VOICE_CALL -> voiceCallPercent
        AudioStreamType.SYSTEM -> systemPercent
    }

    fun withStreamPercent(stream: AudioStreamType, percent: Int): VolumeLevels {
        val safePercent = percent.coerceIn(MIN_PERCENT, MAX_PERCENT)
        return when (stream) {
            AudioStreamType.MEDIA -> copy(mediaPercent = safePercent)
            AudioStreamType.RING -> copy(ringPercent = safePercent)
            AudioStreamType.NOTIFICATION -> copy(notificationPercent = safePercent)
            AudioStreamType.ALARM -> copy(alarmPercent = safePercent)
            AudioStreamType.VOICE_CALL -> copy(voiceCallPercent = safePercent)
            AudioStreamType.SYSTEM -> copy(systemPercent = safePercent)
        }
    }

    companion object {
        const val MIN_PERCENT = 0
        const val MAX_PERCENT = 100

        const val DEFAULT_MEDIA_PERCENT = 75
        const val DEFAULT_RING_PERCENT = 90
        const val DEFAULT_NOTIFICATION_PERCENT = 80
        const val DEFAULT_ALARM_PERCENT = 90
        const val DEFAULT_VOICE_CALL_PERCENT = 90
        const val DEFAULT_SYSTEM_PERCENT = 60

        val DEFAULT = VolumeLevels()
    }
}
