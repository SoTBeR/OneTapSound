package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing

private val SECTION_ICON_SIZE = 24.dp
private const val DISABLED_SECTION_ALPHA = 0.55f
private const val ENABLED_SECTION_ALPHA = 1f

@Composable
fun SectionCard(
    @DrawableRes iconResId: Int,
    @StringRes titleResId: Int,
    modifier: Modifier = Modifier,
    isToggleable: Boolean = false,
    isEnabled: Boolean = true,
    onEnabledChange: ((Boolean) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val titleText = stringResource(titleResId)
    val toggleCd = stringResource(R.string.settings_cd_section_toggle, titleText)

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.medium),
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .padding(MaterialThemeSpacing.medium),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painter = painterResource(iconResId),
                    contentDescription = null,
                    tint = if (isEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(SECTION_ICON_SIZE),
                )

                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )

                if (isToggleable && onEnabledChange != null) {
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = onEnabledChange,
                        modifier = Modifier.semantics { contentDescription = toggleCd },
                    )
                }
            }

            if (!isToggleable || isEnabled) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isEnabled) ENABLED_SECTION_ALPHA else DISABLED_SECTION_ALPHA),
                    content = content,
                )
            }
        }
    }
}

@Composable
fun SectionHintBanner(
    @StringRes textResId: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
        modifier = modifier.fillMaxWidth(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_warning),
            contentDescription = stringResource(R.string.settings_cd_warning_icon),
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = stringResource(textResId),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
