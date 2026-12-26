package ru.sotber.onetapsound.ui.screens.settings

import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemPermissionsState

sealed interface SettingsBanner {
    data object CapturedCurrentSettings : SettingsBanner
    data class TestSuccess(val appliedCount: Int) : SettingsBanner
    data class TestPartial(val appliedCount: Int, val skippedCount: Int) : SettingsBanner
    data object TestNoSections : SettingsBanner
    data object TestFailure : SettingsBanner
    data object ResetDone : SettingsBanner
    data object OpenSettingsFailed : SettingsBanner
}

sealed interface SecretSettingsUiState {
    data object Loading : SecretSettingsUiState

    data class Content(
        val profile: SoundProfile,
        val appTheme: AppTheme,
        val customButtonLabel: String,
        val permissions: SystemPermissionsState,
        val banner: SettingsBanner? = null,
    ) : SecretSettingsUiState
}
