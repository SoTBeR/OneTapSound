package ru.sotber.onetapsound.ui.screens.settings.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.BuildConfig
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.ui.components.ConfirmAlertDialog
import ru.sotber.onetapsound.ui.screens.settings.SecretSettingsUiState
import ru.sotber.onetapsound.ui.screens.settings.SettingsBanner
import ru.sotber.onetapsound.ui.screens.settings.components.AppearanceSectionCard
import ru.sotber.onetapsound.ui.screens.settings.components.DisplaySectionCard
import ru.sotber.onetapsound.ui.screens.settings.components.DndSectionCard
import ru.sotber.onetapsound.ui.screens.settings.components.GrantedPermissionsCard
import ru.sotber.onetapsound.ui.screens.settings.components.MissingPermissionsCard
import ru.sotber.onetapsound.ui.screens.settings.components.PoweredBySappFooter
import ru.sotber.onetapsound.ui.screens.settings.components.QuickActionsRow
import ru.sotber.onetapsound.ui.screens.settings.components.RingerModeSectionCard
import ru.sotber.onetapsound.ui.screens.settings.components.SystemFeedbackSectionCard
import ru.sotber.onetapsound.ui.screens.settings.components.VolumeSectionCard
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.OneTapSoundTheme

private val BANNER_ICON_SIZE = 20.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretSettingsContentView(
    state: SecretSettingsUiState.Content,
    onNavigateBack: () -> Unit,
    onOpenDndSettings: () -> Unit,
    onOpenWriteSettings: () -> Unit,
    onCaptureCurrentSettings: () -> Unit,
    onTestApplyProfile: () -> Unit,
    onResetProfileConfirm: () -> Unit,
    onDismissBanner: () -> Unit,
    onVolumeEnabledChange: (Boolean) -> Unit,
    onVolumeChange: (AudioStreamType, Int) -> Unit,
    onRingerModeEnabledChange: (Boolean) -> Unit,
    onRingerModeSelect: (RingerModeOption) -> Unit,
    onDndEnabledChange: (Boolean) -> Unit,
    onDndModeSelect: (DndModeOption) -> Unit,
    onDisplayEnabledChange: (Boolean) -> Unit,
    onAutoBrightnessChange: (Boolean) -> Unit,
    onBrightnessPercentChange: (Int) -> Unit,
    onScreenTimeoutSelect: (ScreenTimeoutOption) -> Unit,
    onAutoRotateChange: (Boolean) -> Unit,
    onFeedbackEnabledChange: (Boolean) -> Unit,
    onVibrateWhenRingingChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    onTouchSoundsChange: (Boolean) -> Unit,
    onThemeSelect: (AppTheme) -> Unit,
    onButtonLabelChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isResetDialogExpanded by rememberSaveable { mutableStateOf(false) }
    var isCaptureDialogExpanded by rememberSaveable { mutableStateOf(false) }

    val hasMissingPermissions = !state.permissions.isDndAccessGranted ||
        !state.permissions.isWriteSettingsGranted
    val hasGrantedPermissions = state.permissions.isDndAccessGranted ||
        state.permissions.isWriteSettingsGranted

    if (isResetDialogExpanded) {
        ConfirmAlertDialog(
            titleResId = R.string.settings_reset_dialog_title,
            textResId = R.string.settings_reset_dialog_text,
            confirmButtonTextResId = R.string.settings_action_confirm_reset,
            dismissButtonTextResId = R.string.settings_action_cancel,
            isDestructive = true,
            onDismiss = { isResetDialogExpanded = false },
            onConfirm = {
                isResetDialogExpanded = false
                onResetProfileConfirm()
            },
        )
    }

    if (isCaptureDialogExpanded) {
        ConfirmAlertDialog(
            titleResId = R.string.settings_capture_dialog_title,
            textResId = R.string.settings_capture_dialog_text,
            confirmButtonTextResId = R.string.settings_action_confirm_capture,
            dismissButtonTextResId = R.string.settings_action_cancel,
            isDestructive = false,
            onDismiss = { isCaptureDialogExpanded = false },
            onConfirm = {
                isCaptureDialogExpanded = false
                onCaptureCurrentSettings()
            },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.settings_cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { isResetDialogExpanded = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_reset),
                            contentDescription = stringResource(R.string.settings_cd_reset),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = MaterialThemeSpacing.medium,
                end = MaterialThemeSpacing.medium,
                top = innerPadding.calculateTopPadding() + MaterialThemeSpacing.small,
                bottom = innerPadding.calculateBottomPadding() + MaterialThemeSpacing.large,
            ),
            verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.medium),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "banner") {
                AnimatedVisibility(visible = state.banner != null) {
                    state.banner?.let { banner ->
                        StatusBannerCard(
                            banner = banner,
                            onDismiss = onDismissBanner,
                        )
                    }
                }
            }

            if (hasMissingPermissions) {
                item(key = "missing_permissions") {
                    MissingPermissionsCard(
                        permissions = state.permissions,
                        onOpenDndSettings = onOpenDndSettings,
                        onOpenWriteSettings = onOpenWriteSettings,
                    )
                }
            }

            item(key = "quick_actions") {
                QuickActionsRow(
                    onCaptureCurrentClick = { isCaptureDialogExpanded = true },
                    onTestProfileClick = onTestApplyProfile,
                )
            }

            item(key = "volume") {
                VolumeSectionCard(
                    isEnabled = state.profile.isVolumeEnabled,
                    volumes = state.profile.volumes,
                    isRingerModeEnabled = state.profile.isRingerModeEnabled,
                    ringerMode = state.profile.ringerMode,
                    onEnabledChange = onVolumeEnabledChange,
                    onVolumeChange = onVolumeChange,
                )
            }

            item(key = "ringer_mode") {
                RingerModeSectionCard(
                    isEnabled = state.profile.isRingerModeEnabled,
                    selectedMode = state.profile.ringerMode,
                    onEnabledChange = onRingerModeEnabledChange,
                    onModeSelect = onRingerModeSelect,
                )
            }

            item(key = "dnd") {
                DndSectionCard(
                    isEnabled = state.profile.isDndEnabled,
                    selectedMode = state.profile.dndMode,
                    isDndAccessGranted = state.permissions.isDndAccessGranted,
                    onEnabledChange = onDndEnabledChange,
                    onModeSelect = onDndModeSelect,
                )
            }

            item(key = "display") {
                DisplaySectionCard(
                    display = state.profile.display,
                    isWriteSettingsGranted = state.permissions.isWriteSettingsGranted,
                    onEnabledChange = onDisplayEnabledChange,
                    onAutoBrightnessChange = onAutoBrightnessChange,
                    onBrightnessPercentChange = onBrightnessPercentChange,
                    onScreenTimeoutSelect = onScreenTimeoutSelect,
                    onAutoRotateChange = onAutoRotateChange,
                )
            }

            item(key = "system_feedback") {
                SystemFeedbackSectionCard(
                    feedback = state.profile.systemFeedback,
                    isWriteSettingsGranted = state.permissions.isWriteSettingsGranted,
                    onEnabledChange = onFeedbackEnabledChange,
                    onVibrateWhenRingingChange = onVibrateWhenRingingChange,
                    onHapticFeedbackChange = onHapticFeedbackChange,
                    onTouchSoundsChange = onTouchSoundsChange,
                )
            }

            item(key = "appearance") {
                AppearanceSectionCard(
                    appTheme = state.appTheme,
                    customButtonLabel = state.customButtonLabel,
                    onThemeSelect = onThemeSelect,
                    onButtonLabelChange = onButtonLabelChange,
                )
            }

            if (hasGrantedPermissions) {
                item(key = "granted_permissions") {
                    GrantedPermissionsCard(permissions = state.permissions)
                }
            }

            item(key = "powered_by_sapp") {
                PoweredBySappFooter(
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                )
            }
        }
    }
}

@Composable
private fun StatusBannerCard(
    banner: SettingsBanner,
    onDismiss: () -> Unit,
) {
    val isPositive = banner is SettingsBanner.CapturedCurrentSettings ||
        banner is SettingsBanner.TestSuccess ||
        banner is SettingsBanner.ResetDone

    val containerColor = if (isPositive) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = if (isPositive) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    val message = when (banner) {
        SettingsBanner.CapturedCurrentSettings ->
            stringResource(R.string.settings_banner_captured)

        is SettingsBanner.TestSuccess ->
            stringResource(R.string.settings_banner_test_success, banner.appliedCount)

        is SettingsBanner.TestPartial ->
            stringResource(
                R.string.settings_banner_test_partial,
                banner.appliedCount,
                banner.skippedCount,
            )

        SettingsBanner.TestNoSections ->
            stringResource(R.string.settings_banner_test_no_sections)

        SettingsBanner.TestFailure ->
            stringResource(R.string.settings_banner_test_failure)

        SettingsBanner.ResetDone ->
            stringResource(R.string.settings_banner_reset_done)

        SettingsBanner.OpenSettingsFailed ->
            stringResource(R.string.settings_banner_open_settings_failed)
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDismiss),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
            modifier = Modifier.padding(MaterialThemeSpacing.medium),
        ) {
            Icon(
                painter = painterResource(
                    if (isPositive) R.drawable.ic_check else R.drawable.ic_warning,
                ),
                contentDescription = stringResource(R.string.settings_cd_dismiss_banner),
                modifier = Modifier.size(BANNER_ICON_SIZE),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SecretSettingsContentViewPreview() {
    OneTapSoundTheme {
        SecretSettingsContentView(
            state = SecretSettingsUiState.Content(
                profile = SoundProfile.DEFAULT,
                appTheme = AppTheme.SYSTEM,
                customButtonLabel = "",
                permissions = SystemPermissionsState(
                    isDndAccessGranted = true,
                    isWriteSettingsGranted = false,
                ),
                banner = SettingsBanner.TestSuccess(appliedCount = 12),
            ),
            onNavigateBack = {},
            onOpenDndSettings = {},
            onOpenWriteSettings = {},
            onCaptureCurrentSettings = {},
            onTestApplyProfile = {},
            onResetProfileConfirm = {},
            onDismissBanner = {},
            onVolumeEnabledChange = {},
            onVolumeChange = { _, _ -> },
            onRingerModeEnabledChange = {},
            onRingerModeSelect = {},
            onDndEnabledChange = {},
            onDndModeSelect = {},
            onDisplayEnabledChange = {},
            onAutoBrightnessChange = {},
            onBrightnessPercentChange = {},
            onScreenTimeoutSelect = {},
            onAutoRotateChange = {},
            onFeedbackEnabledChange = {},
            onVibrateWhenRingingChange = {},
            onHapticFeedbackChange = {},
            onTouchSoundsChange = {},
            onThemeSelect = {},
            onButtonLabelChange = {},
        )
    }
}
