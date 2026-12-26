package ru.sotber.onetapsound.ui.components

import androidx.annotation.StringRes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource

@Composable
fun ConfirmAlertDialog(
    @StringRes titleResId: Int,
    @StringRes textResId: Int,
    @StringRes confirmButtonTextResId: Int,
    @StringRes dismissButtonTextResId: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isDestructive: Boolean = false,
) {
    val confirmContainerColor = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }
    val confirmContentColor = if (isDestructive) {
        MaterialTheme.colorScheme.onError
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(titleResId),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(textResId),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            DialogActionButton(
                textResId = confirmButtonTextResId,
                containerColor = confirmContainerColor,
                contentColor = confirmContentColor,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            DialogActionButton(
                textResId = dismissButtonTextResId,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onDismiss,
            )
        },
    )
}

@Composable
private fun DialogActionButton(
    @StringRes textResId: Int,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Text(
            text = stringResource(textResId),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
