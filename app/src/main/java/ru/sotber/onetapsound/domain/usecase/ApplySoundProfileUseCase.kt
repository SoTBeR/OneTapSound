package ru.sotber.onetapsound.domain.usecase

import javax.inject.Inject
import ru.sotber.onetapsound.domain.model.ApplyProfileResult
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.MissingPermission
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.domain.repository.SystemPermissionChecker
import ru.sotber.onetapsound.domain.repository.SystemSettingsGateway

/**
 * Применяет профиль в строгом порядке, чтобы ColorOS / Android не сбрасывали
 * беззвучный режим и не игнорировали изменение громкости при активном DND:
 * 1. Выключение DND (если выбрано OFF)
 * 2. Режим звука
 * 3. Громкость потоков (RING/NOTIFICATION/SYSTEM только при режиме NORMAL)
 * 4. Экран и системные звуки/вибрация (при наличии WRITE_SETTINGS)
 * 5. Включение DND (если выбран один из активных уровней)
 */
class ApplySoundProfileUseCase @Inject constructor(
    private val settingsGateway: SystemSettingsGateway,
    private val permissionChecker: SystemPermissionChecker,
) {
    operator fun invoke(rawProfile: SoundProfile): ApplyProfileResult {
        val profile = rawProfile.sanitized()
        if (!profile.hasEnabledSections()) {
            return ApplyProfileResult.NoEnabledSections
        }

        val permissions = permissionChecker.getPermissionsState()
        val tracker = ApplyTracker()

        applyDndDisableIfNeeded(profile, permissions, tracker)
        val effectiveRingerMode = applyRingerModeIfNeeded(profile, permissions, tracker)
        applyVolumesIfNeeded(profile, effectiveRingerMode, tracker)
        applyDisplayIfNeeded(profile, permissions, tracker)
        applySystemFeedbackIfNeeded(profile, permissions, tracker)
        applyDndEnableIfNeeded(profile, permissions, tracker)

        return tracker.toResult()
    }

    private fun applyDndDisableIfNeeded(
        profile: SoundProfile,
        permissions: SystemPermissionsState,
        tracker: ApplyTracker,
    ) {
        if (!profile.isDndEnabled || profile.dndMode != DndModeOption.OFF) return
        if (!permissions.isDndAccessGranted) {
            tracker.missingPermissions += MissingPermission.DND_ACCESS
            return
        }
        tracker.record(settingsGateway.setDndMode(DndModeOption.OFF))
    }

    private fun applyRingerModeIfNeeded(
        profile: SoundProfile,
        permissions: SystemPermissionsState,
        tracker: ApplyTracker,
    ): RingerModeOption {
        if (!profile.isRingerModeEnabled) {
            return settingsGateway.getCurrentRingerMode()
        }
        // На Android переключение в SILENT требует разрешения на политику уведомлений.
        if (profile.ringerMode == RingerModeOption.SILENT && !permissions.isDndAccessGranted) {
            tracker.missingPermissions += MissingPermission.DND_ACCESS
            return settingsGateway.getCurrentRingerMode()
        }
        val applied = settingsGateway.setRingerMode(profile.ringerMode)
        tracker.record(applied)
        return if (applied) profile.ringerMode else settingsGateway.getCurrentRingerMode()
    }

    private fun applyVolumesIfNeeded(
        profile: SoundProfile,
        effectiveRingerMode: RingerModeOption,
        tracker: ApplyTracker,
    ) {
        if (!profile.isVolumeEnabled) return

        for (stream in ALWAYS_APPLIED_STREAMS) {
            val percent = profile.volumes.percentFor(stream)
            tracker.record(settingsGateway.setStreamVolumePercent(stream, percent))
        }

        // Изменение RING/NOTIFICATION/SYSTEM в режиме VIBRATE или SILENT
        // автоматически возвращает Android обратно в режим NORMAL.
        if (effectiveRingerMode == RingerModeOption.NORMAL) {
            for (stream in NORMAL_MODE_ONLY_STREAMS) {
                val percent = profile.volumes.percentFor(stream)
                tracker.record(settingsGateway.setStreamVolumePercent(stream, percent))
            }
        }
    }

    private fun applyDisplayIfNeeded(
        profile: SoundProfile,
        permissions: SystemPermissionsState,
        tracker: ApplyTracker,
    ) {
        val display = profile.display
        if (!display.isEnabled) return
        if (!permissions.isWriteSettingsGranted) {
            tracker.missingPermissions += MissingPermission.WRITE_SETTINGS
            return
        }

        tracker.record(settingsGateway.setAutoBrightness(display.autoBrightness))
        if (!display.autoBrightness) {
            tracker.record(settingsGateway.setBrightnessPercent(display.brightnessPercent))
        }
        tracker.record(settingsGateway.setScreenTimeoutMs(display.screenTimeout.durationMs))
        tracker.record(settingsGateway.setAutoRotate(display.autoRotate))
    }

    private fun applySystemFeedbackIfNeeded(
        profile: SoundProfile,
        permissions: SystemPermissionsState,
        tracker: ApplyTracker,
    ) {
        val feedback = profile.systemFeedback
        if (!feedback.isEnabled) return
        if (!permissions.isWriteSettingsGranted) {
            tracker.missingPermissions += MissingPermission.WRITE_SETTINGS
            return
        }

        tracker.record(settingsGateway.setVibrateWhenRinging(feedback.vibrateWhenRinging))
        tracker.record(settingsGateway.setHapticFeedbackEnabled(feedback.hapticFeedbackEnabled))
        tracker.record(settingsGateway.setTouchSoundsEnabled(feedback.touchSoundsEnabled))
    }

    private fun applyDndEnableIfNeeded(
        profile: SoundProfile,
        permissions: SystemPermissionsState,
        tracker: ApplyTracker,
    ) {
        if (!profile.isDndEnabled || profile.dndMode == DndModeOption.OFF) return
        if (!permissions.isDndAccessGranted) {
            tracker.missingPermissions += MissingPermission.DND_ACCESS
            return
        }
        tracker.record(settingsGateway.setDndMode(profile.dndMode))
    }

    private class ApplyTracker {
        var appliedCount: Int = 0
        var failedCount: Int = 0
        val missingPermissions = linkedSetOf<MissingPermission>()

        fun record(succeeded: Boolean) {
            if (succeeded) {
                appliedCount++
            } else {
                failedCount++
            }
        }

        fun toResult(): ApplyProfileResult = when {
            appliedCount == 0 && (failedCount > 0 || missingPermissions.isNotEmpty()) ->
                ApplyProfileResult.Failure

            missingPermissions.isNotEmpty() || failedCount > 0 ->
                ApplyProfileResult.PartialSuccess(
                    appliedParametersCount = appliedCount,
                    missingPermissions = missingPermissions.toSet(),
                    failedParametersCount = failedCount,
                )

            else -> ApplyProfileResult.Success(appliedParametersCount = appliedCount)
        }
    }

    companion object {
        private val ALWAYS_APPLIED_STREAMS = listOf(
            AudioStreamType.MEDIA,
            AudioStreamType.ALARM,
            AudioStreamType.VOICE_CALL,
        )

        // На Android 13 и ColorOS потоки SYSTEM/NOTIFICATION/RING могут делить один канал,
        // поэтому выставляем RING последним, чтобы звонок всегда имел наивысший приоритет.
        private val NORMAL_MODE_ONLY_STREAMS = listOf(
            AudioStreamType.SYSTEM,
            AudioStreamType.NOTIFICATION,
            AudioStreamType.RING,
        )
    }
}
