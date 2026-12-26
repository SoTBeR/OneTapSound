package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.domain.model.ButtonLabelSanitizer

private const val SINGLE_LINE = 1

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSectionCard(
    appTheme: AppTheme,
    customButtonLabel: String,
    onThemeSelect: (AppTheme) -> Unit,
    onButtonLabelChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val themes = AppTheme.entries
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

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            themes.forEachIndexed { index, theme ->
                SegmentedButton(
                    selected = theme == appTheme,
                    onClick = { onThemeSelect(theme) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = themes.size,
                    ),
                    label = {
                        Text(
                            text = stringResource(theme.labelResId),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = SINGLE_LINE,
                            overflow = TextOverflow.Ellipsis,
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
