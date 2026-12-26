package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.bodyMediumBold

private val STATUS_ICON_SIZE = 22.dp

private data class PermissionItem(
    @param:StringRes val titleResId: Int,
    @param:StringRes val descriptionResId: Int,
    val isGranted: Boolean,
    val onGrantClick: () -> Unit,
)

@Composable
fun MissingPermissionsCard(
    permissions: SystemPermissionsState,
    onOpenDndSettings: () -> Unit,
    onOpenWriteSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val missingItems = buildList {
        if (!permissions.isDndAccessGranted) {
            add(
                PermissionItem(
                    titleResId = R.string.settings_permission_dnd_title,
                    descriptionResId = R.string.settings_permission_dnd_desc,
                    isGranted = false,
                    onGrantClick = onOpenDndSettings,
                ),
            )
        }
        if (!permissions.isWriteSettingsGranted) {
            add(
                PermissionItem(
                    titleResId = R.string.settings_permission_write_title,
                    descriptionResId = R.string.settings_permission_write_desc,
                    isGranted = false,
                    onGrantClick = onOpenWriteSettings,
                ),
            )
        }
    }
    if (missingItems.isEmpty()) return

    PermissionsGroupCard(
        titleResId = R.string.settings_permissions_missing_title,
        accentColor = MaterialTheme.colorScheme.tertiary,
        items = missingItems,
        modifier = modifier,
    )
}

@Composable
fun GrantedPermissionsCard(
    permissions: SystemPermissionsState,
    modifier: Modifier = Modifier,
) {
    val grantedItems = buildList {
        if (permissions.isDndAccessGranted) {
            add(
                PermissionItem(
                    titleResId = R.string.settings_permission_dnd_title,
                    descriptionResId = R.string.settings_permission_dnd_desc,
                    isGranted = true,
                    onGrantClick = {},
                ),
            )
        }
        if (permissions.isWriteSettingsGranted) {
            add(
                PermissionItem(
                    titleResId = R.string.settings_permission_write_title,
                    descriptionResId = R.string.settings_permission_write_desc,
                    isGranted = true,
                    onGrantClick = {},
                ),
            )
        }
    }
    if (grantedItems.isEmpty()) return

    PermissionsGroupCard(
        titleResId = R.string.settings_permissions_granted_title,
        accentColor = MaterialTheme.colorScheme.secondary,
        items = grantedItems,
        modifier = modifier,
    )
}

@Composable
private fun PermissionsGroupCard(
    @StringRes titleResId: Int,
    accentColor: Color,
    items: List<PermissionItem>,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(MaterialThemeSpacing.small)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.medium),
                modifier = Modifier
                    .weight(1f)
                    .padding(MaterialThemeSpacing.medium),
            ) {
                Text(
                    text = stringResource(titleResId),
                    style = MaterialTheme.typography.titleMedium,
                )

                items.forEachIndexed { index, item ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    PermissionRow(item = item)
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    item: PermissionItem,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.small),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            painter = painterResource(
                if (item.isGranted) R.drawable.ic_check else R.drawable.ic_warning,
            ),
            contentDescription = stringResource(
                if (item.isGranted) {
                    R.string.settings_cd_permission_granted
                } else {
                    R.string.settings_cd_permission_missing
                },
            ),
            tint = if (item.isGranted) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.tertiary
            },
            modifier = Modifier.size(STATUS_ICON_SIZE),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.extraSmall),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = stringResource(item.titleResId),
                style = MaterialTheme.typography.bodyMediumBold,
            )
            Text(
                text = stringResource(item.descriptionResId),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (item.isGranted) {
            Text(
                text = stringResource(R.string.settings_permission_granted),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        } else {
            FilledTonalButton(
                onClick = item.onGrantClick,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = stringResource(R.string.settings_permission_open_action),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
