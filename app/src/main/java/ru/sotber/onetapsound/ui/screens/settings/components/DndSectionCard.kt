package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DndSectionCard(
    isEnabled: Boolean,
    selectedMode: DndModeOption,
    isDndAccessGranted: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onModeSelect: (DndModeOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(
        iconResId = R.drawable.ic_dnd,
        titleResId = R.string.settings_dnd_title,
        isToggleable = true,
        isEnabled = isEnabled,
        onEnabledChange = onEnabledChange,
        modifier = modifier,
    ) {
        if (!isDndAccessGranted) {
            SectionHintBanner(textResId = R.string.settings_dnd_permission_hint)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.extraSmall),
            modifier = Modifier.fillMaxWidth(),
        ) {
            DndModeOption.entries.forEach { option ->
                FilterChip(
                    selected = option == selectedMode,
                    onClick = { onModeSelect(option) },
                    label = {
                        Text(
                            text = stringResource(option.labelResId()),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        }
    }
}

@StringRes
private fun DndModeOption.labelResId(): Int = when (this) {
    DndModeOption.OFF -> R.string.settings_dnd_off
    DndModeOption.PRIORITY -> R.string.settings_dnd_priority
    DndModeOption.ALARMS_ONLY -> R.string.settings_dnd_alarms_only
    DndModeOption.TOTAL_SILENCE -> R.string.settings_dnd_total_silence
}
