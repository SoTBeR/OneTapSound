package ru.sotber.onetapsound.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sotber.onetapsound.data.system.SystemSettingsIntentFactory
import ru.sotber.onetapsound.ui.screens.settings.components.SettingsSkeleton
import ru.sotber.onetapsound.ui.screens.settings.views.SecretSettingsContentView

@Composable
fun SecretSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SecretSettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions()
    }

    when (val state = uiState) {
        SecretSettingsUiState.Loading -> SettingsSkeleton()
        is SecretSettingsUiState.Content -> SecretSettingsContentView(
            state = state,
            onNavigateBack = onNavigateBack,
            onOpenDndSettings = {
                if (!SystemSettingsIntentFactory.openDndAccessSettings(context)) {
                    viewModel.onOpenSettingsFailed()
                }
            },
            onOpenWriteSettings = {
                if (!SystemSettingsIntentFactory.openWriteSettings(context)) {
                    viewModel.onOpenSettingsFailed()
                }
            },
            onCaptureCurrentSettings = viewModel::captureCurrentSettings,
            onTestApplyProfile = viewModel::testApplyProfile,
            onResetProfileConfirm = viewModel::resetProfileToDefault,
            onDismissBanner = viewModel::dismissBanner,
            onVolumeEnabledChange = viewModel::setVolumeSectionEnabled,
            onVolumeChange = viewModel::setStreamVolumePercent,
            onRingerModeEnabledChange = viewModel::setRingerModeSectionEnabled,
            onRingerModeSelect = viewModel::setRingerMode,
            onDndEnabledChange = viewModel::setDndSectionEnabled,
            onDndModeSelect = viewModel::setDndMode,
            onDisplayEnabledChange = viewModel::setDisplaySectionEnabled,
            onAutoBrightnessChange = viewModel::setAutoBrightness,
            onBrightnessPercentChange = viewModel::setBrightnessPercent,
            onScreenTimeoutSelect = viewModel::setScreenTimeout,
            onAutoRotateChange = viewModel::setAutoRotate,
            onFeedbackEnabledChange = viewModel::setSystemFeedbackSectionEnabled,
            onVibrateWhenRingingChange = viewModel::setVibrateWhenRinging,
            onHapticFeedbackChange = viewModel::setHapticFeedbackEnabled,
            onTouchSoundsChange = viewModel::setTouchSoundsEnabled,
            onLockScreenSoundsChange = viewModel::setLockScreenSoundsEnabled,
            onThemeSelect = viewModel::setAppTheme,
            onButtonLabelChange = viewModel::setPrimaryButtonLabel,
        )
    }
}
