package ru.sotber.onetapsound.domain.usecase

import javax.inject.Inject
import ru.sotber.onetapsound.domain.repository.SoundProfileRepository
import ru.sotber.onetapsound.domain.repository.SystemSettingsGateway

class CaptureCurrentDeviceProfileUseCase @Inject constructor(
    private val settingsGateway: SystemSettingsGateway,
    private val profileRepository: SoundProfileRepository,
) {
    suspend operator fun invoke() {
        val snapshot = settingsGateway.captureCurrentSettings()
        profileRepository.updateProfile { current ->
            current.copy(
                volumes = snapshot.volumes ?: current.volumes,
                ringerMode = snapshot.ringerMode ?: current.ringerMode,
                dndMode = snapshot.dndMode ?: current.dndMode,
                display = current.display.copy(
                    autoBrightness = snapshot.autoBrightness ?: current.display.autoBrightness,
                    brightnessPercent = snapshot.brightnessPercent ?: current.display.brightnessPercent,
                    screenTimeout = snapshot.screenTimeout ?: current.display.screenTimeout,
                    autoRotate = snapshot.autoRotate ?: current.display.autoRotate,
                ),
                systemFeedback = current.systemFeedback.copy(
                    vibrateWhenRinging = snapshot.vibrateWhenRinging
                        ?: current.systemFeedback.vibrateWhenRinging,
                    hapticFeedbackEnabled = snapshot.hapticFeedbackEnabled
                        ?: current.systemFeedback.hapticFeedbackEnabled,
                    touchSoundsEnabled = snapshot.touchSoundsEnabled
                        ?: current.systemFeedback.touchSoundsEnabled,
                    lockScreenSoundsEnabled = snapshot.lockScreenSoundsEnabled
                        ?: current.systemFeedback.lockScreenSoundsEnabled,
                ),
            ).sanitized()
        }
    }
}
