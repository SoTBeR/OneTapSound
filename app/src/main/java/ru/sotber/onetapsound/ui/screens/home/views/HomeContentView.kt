package ru.sotber.onetapsound.ui.screens.home.views

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.ui.screens.home.HomeFeedbackState
import ru.sotber.onetapsound.ui.screens.home.components.PrimaryActionButton
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.OneTapSoundTheme

private val STATUS_MIN_HEIGHT = 48.dp
private const val STATUS_ANIM_DURATION_MS = 220

@Composable
fun HomeContentView(
    customButtonLabel: String,
    feedbackState: HomeFeedbackState,
    onPrimaryButtonClick: () -> Unit,
    onPrimaryButtonPressStart: () -> Unit,
    onPrimaryButtonPressEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val buttonLabel = customButtonLabel.ifEmpty {
        stringResource(R.string.home_primary_button_default)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = MaterialThemeSpacing.extraLarge,
            alignment = Alignment.CenterVertically,
        ),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(MaterialThemeSpacing.large),
    ) {
        PrimaryActionButton(
            label = buttonLabel,
            feedbackState = feedbackState,
            onClick = onPrimaryButtonClick,
            onPressStart = onPrimaryButtonPressStart,
            onPressEnd = onPrimaryButtonPressEnd,
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.heightIn(min = STATUS_MIN_HEIGHT),
        ) {
            AnimatedContent(
                targetState = feedbackState,
                transitionSpec = {
                    fadeIn(tween(STATUS_ANIM_DURATION_MS)) togetherWith
                        fadeOut(tween(STATUS_ANIM_DURATION_MS))
                },
                label = "homeStatusMessage",
            ) { state ->
                val messageResId = when (state) {
                    HomeFeedbackState.IDLE -> null
                    HomeFeedbackState.APPLYING -> R.string.home_status_applying
                    HomeFeedbackState.APPLIED -> R.string.home_status_applied
                    HomeFeedbackState.PARTIAL_APPLIED -> R.string.home_status_partial
                    HomeFeedbackState.NO_ENABLED_SECTIONS -> R.string.home_status_no_sections
                    HomeFeedbackState.ERROR -> R.string.home_status_error
                }

                if (messageResId != null) {
                    val statusColor = when (state) {
                        HomeFeedbackState.APPLIED -> MaterialTheme.colorScheme.secondary
                        HomeFeedbackState.PARTIAL_APPLIED,
                        HomeFeedbackState.NO_ENABLED_SECTIONS,
                        -> MaterialTheme.colorScheme.tertiary

                        HomeFeedbackState.ERROR -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Text(
                        text = stringResource(messageResId),
                        style = MaterialTheme.typography.titleMedium,
                        color = statusColor,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentViewPreview() {
    OneTapSoundTheme {
        HomeContentView(
            customButtonLabel = "",
            feedbackState = HomeFeedbackState.APPLIED,
            onPrimaryButtonClick = {},
            onPrimaryButtonPressStart = {},
            onPrimaryButtonPressEnd = {},
        )
    }
}
