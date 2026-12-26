package ru.sotber.onetapsound.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.data.preferences.UserPreferencesRepository
import ru.sotber.onetapsound.di.CoroutineDispatchers
import ru.sotber.onetapsound.domain.model.ApplyProfileResult
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.ButtonLabelSanitizer
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.domain.repository.SoundProfileRepository
import ru.sotber.onetapsound.domain.repository.SystemPermissionChecker
import ru.sotber.onetapsound.domain.usecase.ApplySoundProfileUseCase
import ru.sotber.onetapsound.domain.usecase.CaptureCurrentDeviceProfileUseCase

@HiltViewModel
class SecretSettingsViewModel @Inject constructor(
    private val profileRepository: SoundProfileRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val permissionChecker: SystemPermissionChecker,
    private val applySoundProfileUseCase: ApplySoundProfileUseCase,
    private val captureCurrentDeviceProfileUseCase: CaptureCurrentDeviceProfileUseCase,
    private val dispatchers: CoroutineDispatchers,
) : ViewModel() {

    private val permissionsFlow = MutableStateFlow(permissionChecker.getPermissionsState())
    private val bannerFlow = MutableStateFlow<SettingsBanner?>(null)
    private val _uiState = MutableStateFlow<SecretSettingsUiState>(SecretSettingsUiState.Loading)
    val uiState: StateFlow<SecretSettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                profileRepository.observeProfile(),
                userPreferencesRepository.observeAppTheme(),
                userPreferencesRepository.observePrimaryButtonLabel(),
                permissionsFlow,
                bannerFlow,
            ) { profile, theme, label, permissions, banner ->
                SecretSettingsUiState.Content(
                    profile = profile,
                    appTheme = theme,
                    customButtonLabel = label,
                    permissions = permissions,
                    banner = banner,
                )
            }.collect { content ->
                _uiState.value = content
            }
        }
    }

    fun refreshPermissions() {
        permissionsFlow.value = permissionChecker.getPermissionsState()
    }

    fun dismissBanner() {
        bannerFlow.value = null
    }

    fun onOpenSettingsFailed() {
        bannerFlow.value = SettingsBanner.OpenSettingsFailed
    }

    fun setVolumeSectionEnabled(enabled: Boolean) {
        updateProfile { it.copy(isVolumeEnabled = enabled) }
    }

    fun setStreamVolumePercent(stream: AudioStreamType, percent: Int) {
        updateProfile { profile ->
            profile.copy(volumes = profile.volumes.withStreamPercent(stream, percent))
        }
    }

    fun setRingerModeSectionEnabled(enabled: Boolean) {
        updateProfile { it.copy(isRingerModeEnabled = enabled) }
    }

    fun setRingerMode(mode: RingerModeOption) {
        updateProfile { it.copy(ringerMode = mode) }
    }

    fun setDndSectionEnabled(enabled: Boolean) {
        updateProfile { it.copy(isDndEnabled = enabled) }
    }

    fun setDndMode(mode: DndModeOption) {
        updateProfile { it.copy(dndMode = mode) }
    }

    fun setDisplaySectionEnabled(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(display = profile.display.copy(isEnabled = enabled))
        }
    }

    fun setAutoBrightness(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(display = profile.display.copy(autoBrightness = enabled))
        }
    }

    fun setBrightnessPercent(percent: Int) {
        updateProfile { profile ->
            profile.copy(display = profile.display.copy(brightnessPercent = percent))
        }
    }

    fun setScreenTimeout(timeout: ScreenTimeoutOption) {
        updateProfile { profile ->
            profile.copy(display = profile.display.copy(screenTimeout = timeout))
        }
    }

    fun setAutoRotate(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(display = profile.display.copy(autoRotate = enabled))
        }
    }

    fun setSystemFeedbackSectionEnabled(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(systemFeedback = profile.systemFeedback.copy(isEnabled = enabled))
        }
    }

    fun setVibrateWhenRinging(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(systemFeedback = profile.systemFeedback.copy(vibrateWhenRinging = enabled))
        }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(
                systemFeedback = profile.systemFeedback.copy(hapticFeedbackEnabled = enabled),
            )
        }
    }

    fun setTouchSoundsEnabled(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(systemFeedback = profile.systemFeedback.copy(touchSoundsEnabled = enabled))
        }
    }

    fun setLockScreenSoundsEnabled(enabled: Boolean) {
        updateProfile { profile ->
            profile.copy(
                systemFeedback = profile.systemFeedback.copy(lockScreenSoundsEnabled = enabled),
            )
        }
    }

    fun setAppTheme(theme: AppTheme) {
        viewModelScope.launch(dispatchers.io) {
            userPreferencesRepository.setAppTheme(theme)
        }
    }

    fun setPrimaryButtonLabel(rawLabel: String) {
        val sanitized = ButtonLabelSanitizer.sanitize(rawLabel)
        viewModelScope.launch(dispatchers.io) {
            userPreferencesRepository.setPrimaryButtonLabel(sanitized)
        }
    }

    fun captureCurrentSettings() {
        viewModelScope.launch {
            withContext(dispatchers.io) {
                captureCurrentDeviceProfileUseCase()
            }
            bannerFlow.value = SettingsBanner.CapturedCurrentSettings
        }
    }

    fun testApplyProfile() {
        viewModelScope.launch {
            val result = withContext(dispatchers.io) {
                val profile = profileRepository.getProfile()
                applySoundProfileUseCase(profile)
            }
            permissionsFlow.value = permissionChecker.getPermissionsState()
            bannerFlow.value = when (result) {
                is ApplyProfileResult.Success -> SettingsBanner.TestSuccess(
                    appliedCount = result.appliedParametersCount,
                )

                is ApplyProfileResult.PartialSuccess -> SettingsBanner.TestPartial(
                    appliedCount = result.appliedParametersCount,
                    skippedCount = result.failedParametersCount + result.missingPermissions.size,
                )

                ApplyProfileResult.NoEnabledSections -> SettingsBanner.TestNoSections
                ApplyProfileResult.Failure -> SettingsBanner.TestFailure
            }
        }
    }

    fun resetProfileToDefault() {
        viewModelScope.launch {
            withContext(dispatchers.io) {
                profileRepository.resetToDefault()
            }
            bannerFlow.value = SettingsBanner.ResetDone
        }
    }

    private fun updateProfile(transform: (SoundProfile) -> SoundProfile) {
        viewModelScope.launch(dispatchers.io) {
            profileRepository.updateProfile(transform)
        }
    }
}
