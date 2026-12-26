package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.domain.model.ButtonLabelSanitizer
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceSectionCard(
    appTheme: AppTheme,
    customButtonLabel: String,
    onThemeSelect: (AppTheme) -> Unit,
    onButtonLabelChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draftLabel by remember { mutableStateOf(customButtonLabel) }

    LaunchedEffect(customButtonLabel) {
        if (ButtonLabelSanitizer.sanitize(draftLabel) != customButtonLabel) {
            draftLabel = customButtonLabel
        }
    }

    SectionCard(
        iconResId = R.drawable.ic_appearance,
        titleResId = R.string.settings_appearance_title,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.settings_appearance_theme_label),
            style = MaterialTheme.typography.bodyMedium,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.extraSmall),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AppTheme.entries.forEach { theme ->
                FilterChip(
                    selected = theme == appTheme,
                    onClick = { onThemeSelect(theme) },
                    label = {
                        Text(
                            text = stringResource(theme.labelResId),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        }

        OutlinedTextField(
            value = draftLabel,
            onValueChange = { rawValue ->
                val limited = rawValue.take(ButtonLabelSanitizer.MAX_BUTTON_LABEL_LENGTH)
                draftLabel = limited
                onButtonLabelChange(limited)
            },
            label = {
                Text(text = stringResource(R.string.settings_appearance_button_label))
            },
            placeholder = {
                Text(text = stringResource(R.string.settings_appearance_button_placeholder))
            },
            supportingText = {
                Text(
                    text = stringResource(
                        R.string.settings_appearance_counter,
                        draftLabel.length,
                        ButtonLabelSanitizer.MAX_BUTTON_LABEL_LENGTH,
                    ),
                )
            },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
