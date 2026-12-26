package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import kotlin.math.roundToInt
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.VolumeLevels
import ru.sotber.onetapsound.ui.theme.labelLargeBold

@Composable
fun VolumeSectionCard(
    isEnabled: Boolean,
    volumes: VolumeLevels,
    isRingerModeEnabled: Boolean,
    ringerMode: RingerModeOption,
    onEnabledChange: (Boolean) -> Unit,
    onVolumeChange: (AudioStreamType, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showSilentHint = isRingerModeEnabled && ringerMode != RingerModeOption.NORMAL

    SectionCard(
        iconResId = R.drawable.ic_volume,
        titleResId = R.string.settings_volume_title,
        isToggleable = true,
        isEnabled = isEnabled,
        onEnabledChange = onEnabledChange,
        modifier = modifier,
    ) {
        if (showSilentHint) {
            SectionHintBanner(textResId = R.string.settings_volume_silent_hint)
        }

        VolumeSliderRow(
            labelResId = R.string.settings_volume_ring,
            percent = volumes.ringPercent,
            onPercentChange = { onVolumeChange(AudioStreamType.RING, it) },
        )
        VolumeSliderRow(
            labelResId = R.string.settings_volume_notification,
            percent = volumes.notificationPercent,
            onPercentChange = { onVolumeChange(AudioStreamType.NOTIFICATION, it) },
        )
        VolumeSliderRow(
            labelResId = R.string.settings_volume_media,
            percent = volumes.mediaPercent,
            onPercentChange = { onVolumeChange(AudioStreamType.MEDIA, it) },
        )
        VolumeSliderRow(
            labelResId = R.string.settings_volume_alarm,
            percent = volumes.alarmPercent,
            onPercentChange = { onVolumeChange(AudioStreamType.ALARM, it) },
        )
        VolumeSliderRow(
            labelResId = R.string.settings_volume_voice_call,
            percent = volumes.voiceCallPercent,
            onPercentChange = { onVolumeChange(AudioStreamType.VOICE_CALL, it) },
        )
        VolumeSliderRow(
            labelResId = R.string.settings_volume_system,
            percent = volumes.systemPercent,
            onPercentChange = { onVolumeChange(AudioStreamType.SYSTEM, it) },
        )
    }
}

@Composable
private fun VolumeSliderRow(
    @StringRes labelResId: Int,
    percent: Int,
    onPercentChange: (Int) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(labelResId),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.settings_volume_percent_value, percent),
                style = MaterialTheme.typography.labelLargeBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = percent.toFloat(),
            onValueChange = { value -> onPercentChange(value.roundToInt()) },
            valueRange = VolumeLevels.MIN_PERCENT.toFloat()..VolumeLevels.MAX_PERCENT.toFloat(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
