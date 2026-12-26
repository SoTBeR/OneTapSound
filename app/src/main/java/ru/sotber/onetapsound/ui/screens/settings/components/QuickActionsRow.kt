package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing

private val ACTION_ICON_SIZE = 18.dp
private const val SINGLE_LINE = 1

@Composable
fun QuickActionsRow(
    onCaptureCurrentClick: () -> Unit,
    onTestProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentPadding = PaddingValues(
        horizontal = MaterialThemeSpacing.small,
        vertical = MaterialThemeSpacing.small,
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
        modifier = modifier.fillMaxWidth(),
    ) {
        FilledTonalButton(
            onClick = onCaptureCurrentClick,
            shape = MaterialTheme.shapes.small,
            contentPadding = contentPadding,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_download_device),
                contentDescription = null,
                modifier = Modifier.size(ACTION_ICON_SIZE),
            )
            Spacer(modifier = Modifier.width(MaterialThemeSpacing.extraSmall))
            Text(
                text = stringResource(R.string.settings_action_capture_current),
                style = MaterialTheme.typography.labelLarge,
                maxLines = SINGLE_LINE,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Button(
            onClick = onTestProfileClick,
            shape = MaterialTheme.shapes.small,
            contentPadding = contentPadding,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play_test),
                contentDescription = null,
                modifier = Modifier.size(ACTION_ICON_SIZE),
            )
            Spacer(modifier = Modifier.width(MaterialThemeSpacing.extraSmall))
            Text(
                text = stringResource(R.string.settings_action_test_profile),
                style = MaterialTheme.typography.labelLarge,
                maxLines = SINGLE_LINE,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
