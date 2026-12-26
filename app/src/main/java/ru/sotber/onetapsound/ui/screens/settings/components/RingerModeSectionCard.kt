package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.domain.model.RingerModeOption

private const val SINGLE_LINE = 1

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RingerModeSectionCard(
    isEnabled: Boolean,
    selectedMode: RingerModeOption,
    onEnabledChange: (Boolean) -> Unit,
    onModeSelect: (RingerModeOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = RingerModeOption.entries

    SectionCard(
        iconResId = R.drawable.ic_ringer_mode,
        titleResId = R.string.settings_ringer_title,
        isToggleable = true,
        isEnabled = isEnabled,
        onEnabledChange = onEnabledChange,
        modifier = modifier,
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selectedMode,
                    onClick = { onModeSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size,
                    ),
                    label = {
                        Text(
                            text = stringResource(option.labelResId()),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = SINGLE_LINE,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
    }
}

@StringRes
private fun RingerModeOption.labelResId(): Int = when (this) {
    RingerModeOption.NORMAL -> R.string.settings_ringer_normal
    RingerModeOption.VIBRATE -> R.string.settings_ringer_vibrate
    RingerModeOption.SILENT -> R.string.settings_ringer_silent
}
