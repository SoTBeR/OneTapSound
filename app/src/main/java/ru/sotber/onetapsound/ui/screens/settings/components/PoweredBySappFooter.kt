package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import ru.sotber.onetapsound.R
import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.OneTapSoundTheme

private const val SHEEN_CYCLE_DURATION_MS = 3_400
private const val SHEEN_SWEEP_DURATION_MS = 1_500
private const val START_PROGRESS = -0.5f
private const val END_PROGRESS = 1.5f
private const val DARK_BACKGROUND_LUMINANCE_THRESHOLD = 0.5f
private const val BASE_ALPHA_DARK = 0.52f
private const val MID_ALPHA_DARK = 0.78f
private const val BASE_ALPHA_LIGHT = 0.45f
private const val HIGHLIGHT_ALPHA_LIGHT = 0.92f
private const val SHEEN_BAND_WIDTH_RATIO = 0.45f
private val FOOTER_LETTER_SPACING = 1.2.sp
private const val PREVIEW_VERSION_NAME = "1.0.0"
private const val PREVIEW_VERSION_CODE = 1

/**
 * Футер настроек: версия приложения над подписью "Powered by SAPP"
 * с диагональным металлическим бликом из нижнего левого угла в правый верхний угол.
 */
@Composable
fun PoweredBySappFooter(
    versionName: String,
    versionCode: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.extraSmall),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MaterialThemeSpacing.small),
    ) {
        Text(
            text = stringResource(
                R.string.settings_app_version,
                versionName,
                versionCode,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        MetallicSappLabel()
    }
}

@Composable
private fun MetallicSappLabel() {
    var textSize by remember { mutableStateOf(IntSize.Zero) }
    val transition = rememberInfiniteTransition(label = "poweredBySappSheen")

    val progress by transition.animateFloat(
        initialValue = START_PROGRESS,
        targetValue = END_PROGRESS,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = SHEEN_CYCLE_DURATION_MS
                START_PROGRESS at 0 using LinearEasing
                END_PROGRESS at SHEEN_SWEEP_DURATION_MS using LinearEasing
                END_PROGRESS at SHEEN_CYCLE_DURATION_MS
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "poweredBySappSheenProgress",
    )

    val isDarkSurface = MaterialTheme.colorScheme.background.luminance() <
        DARK_BACKGROUND_LUMINANCE_THRESHOLD
    val baseColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(
        alpha = if (isDarkSurface) BASE_ALPHA_DARK else BASE_ALPHA_LIGHT,
    )
    val midColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(
        alpha = if (isDarkSurface) MID_ALPHA_DARK else BASE_ALPHA_LIGHT,
    )
    val highlightColor = if (isDarkSurface) {
        MaterialTheme.colorScheme.onBackground
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = HIGHLIGHT_ALPHA_LIGHT)
    }

    val width = textSize.width.toFloat().coerceAtLeast(1f)
    val height = textSize.height.toFloat().coerceAtLeast(1f)
    val bandWidth = width * SHEEN_BAND_WIDTH_RATIO
    val sweepX = width * progress

    // Вектор (+bandWidth, -height) задаёт движение блика строго снизу-слева вверх-вправо.
    val metallicBrush = Brush.linearGradient(
        colors = listOf(
            baseColor,
            midColor,
            highlightColor,
            midColor,
            baseColor,
        ),
        start = Offset(x = sweepX, y = height),
        end = Offset(x = sweepX + bandWidth, y = 0f),
    )

    Text(
        text = stringResource(R.string.settings_powered_by_sapp),
        style = MaterialTheme.typography.labelLarge.copy(
            brush = metallicBrush,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = FOOTER_LETTER_SPACING,
        ),
        modifier = Modifier.onGloballyPositioned { coordinates ->
            textSize = coordinates.size
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun PoweredBySappFooterLightPreview() {
    OneTapSoundTheme(appTheme = AppTheme.LIGHT) {
        PoweredBySappFooter(
            versionName = PREVIEW_VERSION_NAME,
            versionCode = PREVIEW_VERSION_CODE,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PoweredBySappFooterDarkPreview() {
    OneTapSoundTheme(appTheme = AppTheme.DARK) {
        PoweredBySappFooter(
            versionName = PREVIEW_VERSION_NAME,
            versionCode = PREVIEW_VERSION_CODE,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PoweredBySappFooterMonochromePreview() {
    OneTapSoundTheme(appTheme = AppTheme.MONOCHROME) {
        PoweredBySappFooter(
            versionName = PREVIEW_VERSION_NAME,
            versionCode = PREVIEW_VERSION_CODE,
        )
    }
}
