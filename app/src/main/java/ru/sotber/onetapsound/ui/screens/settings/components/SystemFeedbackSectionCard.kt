package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.domain.model.SystemFeedbackSettings

@Composable
fun SystemFeedbackSectionCard(
    feedback: SystemFeedbackSettings,
    isWriteSettingsGranted: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onVibrateWhenRingingChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    onTouchSoundsChange: (Boolean) -> Unit,
    onLockScreenSoundsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(
        iconResId = R.drawable.ic_vibration,
        titleResId = R.string.settings_feedback_title,
        isToggleable = true,
        isEnabled = feedback.isEnabled,
        onEnabledChange = onEnabledChange,
        modifier = modifier,
    ) {
        if (!isWriteSettingsGranted) {
            SectionHintBanner(textResId = R.string.settings_feedback_permission_hint)
        }

        SettingsSwitchRow(
            labelResId = R.string.settings_feedback_vibrate_ring,
            checked = feedback.vibrateWhenRinging,
            onCheckedChange = onVibrateWhenRingingChange,
        )
        SettingsSwitchRow(
            labelResId = R.string.settings_feedback_haptic,
            checked = feedback.hapticFeedbackEnabled,
            onCheckedChange = onHapticFeedbackChange,
        )
        SettingsSwitchRow(
            labelResId = R.string.settings_feedback_touch_sounds,
            checked = feedback.touchSoundsEnabled,
            onCheckedChange = onTouchSoundsChange,
        )
        SettingsSwitchRow(
            labelResId = R.string.settings_feedback_lock_sounds,
            checked = feedback.lockScreenSoundsEnabled,
            onCheckedChange = onLockScreenSoundsChange,
        )
    }
}
