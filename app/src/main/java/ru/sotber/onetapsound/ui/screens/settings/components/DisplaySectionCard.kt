package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import kotlin.math.roundToInt
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.domain.model.DisplaySettings
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.labelLargeBold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisplaySectionCard(
    display: DisplaySettings,
    isWriteSettingsGranted: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onAutoBrightnessChange: (Boolean) -> Unit,
    onBrightnessPercentChange: (Int) -> Unit,
    onScreenTimeoutSelect: (ScreenTimeoutOption) -> Unit,
    onAutoRotateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(
        iconResId = R.drawable.ic_display,
        titleResId = R.string.settings_display_title,
        isToggleable = true,
        isEnabled = display.isEnabled,
        onEnabledChange = onEnabledChange,
        modifier = modifier,
    ) {
        if (!isWriteSettingsGranted) {
            SectionHintBanner(textResId = R.string.settings_display_permission_hint)
        }

        SettingsSwitchRow(
            labelResId = R.string.settings_display_auto_brightness,
            checked = display.autoBrightness,
            onCheckedChange = onAutoBrightnessChange,
        )

        if (!display.autoBrightness) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.settings_display_brightness_level),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(
                            R.string.settings_volume_percent_value,
                            display.brightnessPercent,
                        ),
                        style = MaterialTheme.typography.labelLargeBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = display.brightnessPercent.toFloat(),
                    onValueChange = { value -> onBrightnessPercentChange(value.roundToInt()) },
                    valueRange = DisplaySettings.MIN_SAFE_BRIGHTNESS_PERCENT.toFloat()..
                        DisplaySettings.MAX_BRIGHTNESS_PERCENT.toFloat(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Text(
            text = stringResource(R.string.settings_display_timeout),
            style = MaterialTheme.typography.bodyMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.extraSmall),
            modifier = Modifier.fillMaxWidth(),
        ) {
            ScreenTimeoutOption.entries.forEach { option ->
                FilterChip(
                    selected = option == display.screenTimeout,
                    onClick = { onScreenTimeoutSelect(option) },
                    label = {
                        Text(
                            text = stringResource(option.labelResId()),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        }

        SettingsSwitchRow(
            labelResId = R.string.settings_display_auto_rotate,
            checked = display.autoRotate,
            onCheckedChange = onAutoRotateChange,
        )
    }
}

@Composable
fun SettingsSwitchRow(
    @StringRes labelResId: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(labelResId),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@StringRes
private fun ScreenTimeoutOption.labelResId(): Int = when (this) {
    ScreenTimeoutOption.SEC_15 -> R.string.settings_timeout_15s
    ScreenTimeoutOption.SEC_30 -> R.string.settings_timeout_30s
    ScreenTimeoutOption.MIN_1 -> R.string.settings_timeout_1m
    ScreenTimeoutOption.MIN_2 -> R.string.settings_timeout_2m
    ScreenTimeoutOption.MIN_5 -> R.string.settings_timeout_5m
    ScreenTimeoutOption.MIN_10 -> R.string.settings_timeout_10m
    ScreenTimeoutOption.MIN_30 -> R.string.settings_timeout_30m
}
