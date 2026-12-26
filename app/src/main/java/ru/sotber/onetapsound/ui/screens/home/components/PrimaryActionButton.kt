package ru.sotber.onetapsound.ui.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.ui.screens.home.HomeFeedbackState
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.OneTapSoundTheme

private val PRIMARY_BUTTON_SIZE = 236.dp
private val PRIMARY_ICON_SIZE = 72.dp
private val PRIMARY_BUTTON_ELEVATION = 8.dp
private const val PRESSED_SCALE = 0.94f
private const val DEFAULT_SCALE = 1f
private const val COLOR_ANIM_DURATION_MS = 280
private const val CONTENT_ANIM_DURATION_MS = 220
private const val MAX_BUTTON_LABEL_LINES = 2

@Composable
fun PrimaryActionButton(
    label: String,
    feedbackState: HomeFeedbackState,
    onClick: () -> Unit,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnPressStart by rememberUpdatedState(onPressStart)
    val currentOnPressEnd by rememberUpdatedState(onPressEnd)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) PRESSED_SCALE else DEFAULT_SCALE,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "primaryButtonScale",
    )

    val containerColor by animateColorAsState(
        targetValue = when (feedbackState) {
            HomeFeedbackState.IDLE,
            HomeFeedbackState.APPLYING,
            -> MaterialTheme.colorScheme.primary

            HomeFeedbackState.APPLIED -> MaterialTheme.colorScheme.secondary

            HomeFeedbackState.PARTIAL_APPLIED,
            HomeFeedbackState.NO_ENABLED_SECTIONS,
            -> MaterialTheme.colorScheme.tertiary

            HomeFeedbackState.ERROR -> MaterialTheme.colorScheme.error
        },
        animationSpec = tween(durationMillis = COLOR_ANIM_DURATION_MS),
        label = "primaryButtonContainerColor",
    )

    val contentColor by animateColorAsState(
        targetValue = when (feedbackState) {
            HomeFeedbackState.IDLE,
            HomeFeedbackState.APPLYING,
            -> MaterialTheme.colorScheme.onPrimary

            HomeFeedbackState.APPLIED -> MaterialTheme.colorScheme.onSecondary

            HomeFeedbackState.PARTIAL_APPLIED,
            HomeFeedbackState.NO_ENABLED_SECTIONS,
            -> MaterialTheme.colorScheme.onTertiary

            HomeFeedbackState.ERROR -> MaterialTheme.colorScheme.onError
        },
        animationSpec = tween(durationMillis = COLOR_ANIM_DURATION_MS),
        label = "primaryButtonContentColor",
    )

    val iconResId = when (feedbackState) {
        HomeFeedbackState.APPLIED -> R.drawable.ic_check
        HomeFeedbackState.PARTIAL_APPLIED,
        HomeFeedbackState.NO_ENABLED_SECTIONS,
        HomeFeedbackState.ERROR,
        -> R.drawable.ic_warning

        HomeFeedbackState.IDLE,
        HomeFeedbackState.APPLYING,
        -> R.drawable.ic_sound_restore
    }

    val accessibilityText = if (feedbackState == HomeFeedbackState.APPLIED) {
        stringResource(R.string.home_cd_settings_applied)
    } else {
        stringResource(R.string.home_cd_restore_action)
    }

    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = PRIMARY_BUTTON_ELEVATION,
        modifier = modifier
            .size(PRIMARY_BUTTON_SIZE)
            .scale(scale)
            .clip(CircleShape)
            .indication(interactionSource = interactionSource, indication = ripple())
            .semantics {
                role = Role.Button
                contentDescription = accessibilityText
                onClick {
                    currentOnClick()
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        val press = PressInteraction.Press(offset)
                        interactionSource.tryEmit(press)
                        currentOnPressStart()
                        val released = tryAwaitRelease()
                        currentOnPressEnd()
                        interactionSource.tryEmit(
                            if (released) {
                                PressInteraction.Release(press)
                            } else {
                                PressInteraction.Cancel(press)
                            },
                        )
                    },
                    onLongPress = {
                        // Поглощаем стандартный ~400 мс long-press, чтобы после длинного
                        // удержания при отпускании не срабатывал обычный onTap.
                    },
                    onTap = {
                        currentOnClick()
                    },
                )
            },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = MaterialThemeSpacing.small,
                alignment = Alignment.CenterVertically,
            ),
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialThemeSpacing.large),
        ) {
            AnimatedContent(
                targetState = iconResId,
                transitionSpec = {
                    fadeIn(tween(CONTENT_ANIM_DURATION_MS)) togetherWith
                        fadeOut(tween(CONTENT_ANIM_DURATION_MS))
                },
                label = "primaryButtonIcon",
            ) { targetIconResId ->
                Icon(
                    painter = painterResource(targetIconResId),
                    contentDescription = null,
                    modifier = Modifier.size(PRIMARY_ICON_SIZE),
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = MAX_BUTTON_LABEL_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryActionButtonIdlePreview() {
    OneTapSoundTheme {
        PrimaryActionButton(
            label = "Восстановить звук",
            feedbackState = HomeFeedbackState.IDLE,
            onClick = {},
            onPressStart = {},
            onPressEnd = {},
            modifier = Modifier.padding(MaterialThemeSpacing.large),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryActionButtonAppliedPreview() {
    OneTapSoundTheme {
        PrimaryActionButton(
            label = "Восстановить звук",
            feedbackState = HomeFeedbackState.APPLIED,
            onClick = {},
            onPressStart = {},
            onPressEnd = {},
            modifier = Modifier.padding(MaterialThemeSpacing.large),
        )
    }
}
