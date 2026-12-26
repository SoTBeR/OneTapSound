package ru.sotber.onetapsound.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import ru.sotber.onetapsound.data.preferences.AppTheme

val LocalAppTheme = staticCompositionLocalOf { AppTheme.DEFAULT }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

private val MonochromeLightColorScheme = lightColorScheme(
    primary = MonochromeLightPrimary,
    onPrimary = MonochromeLightOnPrimary,
    primaryContainer = MonochromeLightPrimaryContainer,
    onPrimaryContainer = MonochromeLightOnPrimaryContainer,
    secondary = MonochromeLightSecondary,
    onSecondary = MonochromeLightOnSecondary,
    secondaryContainer = MonochromeLightSecondaryContainer,
    onSecondaryContainer = MonochromeLightOnSecondaryContainer,
    tertiary = MonochromeLightTertiary,
    onTertiary = MonochromeLightOnTertiary,
    tertiaryContainer = MonochromeLightTertiaryContainer,
    onTertiaryContainer = MonochromeLightOnTertiaryContainer,
    background = MonochromeLightBackground,
    onBackground = MonochromeLightOnBackground,
    surface = MonochromeLightSurface,
    onSurface = MonochromeLightOnSurface,
    surfaceVariant = MonochromeLightSurfaceVariant,
    onSurfaceVariant = MonochromeLightOnSurfaceVariant,
    outline = MonochromeLightOutline,
    outlineVariant = MonochromeLightOutlineVariant,
    error = MonochromeLightError,
    onError = MonochromeLightOnError,
    errorContainer = MonochromeLightErrorContainer,
    onErrorContainer = MonochromeLightOnErrorContainer,
)

private val MonochromeDarkColorScheme = darkColorScheme(
    primary = MonochromeDarkPrimary,
    onPrimary = MonochromeDarkOnPrimary,
    primaryContainer = MonochromeDarkPrimaryContainer,
    onPrimaryContainer = MonochromeDarkOnPrimaryContainer,
    secondary = MonochromeDarkSecondary,
    onSecondary = MonochromeDarkOnSecondary,
    secondaryContainer = MonochromeDarkSecondaryContainer,
    onSecondaryContainer = MonochromeDarkOnSecondaryContainer,
    tertiary = MonochromeDarkTertiary,
    onTertiary = MonochromeDarkOnTertiary,
    tertiaryContainer = MonochromeDarkTertiaryContainer,
    onTertiaryContainer = MonochromeDarkOnTertiaryContainer,
    background = MonochromeDarkBackground,
    onBackground = MonochromeDarkOnBackground,
    surface = MonochromeDarkSurface,
    onSurface = MonochromeDarkOnSurface,
    surfaceVariant = MonochromeDarkSurfaceVariant,
    onSurfaceVariant = MonochromeDarkOnSurfaceVariant,
    outline = MonochromeDarkOutline,
    outlineVariant = MonochromeDarkOutlineVariant,
    error = MonochromeDarkError,
    onError = MonochromeDarkOnError,
    errorContainer = MonochromeDarkErrorContainer,
    onErrorContainer = MonochromeDarkOnErrorContainer,
)

@Composable
fun OneTapSoundTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = appTheme.isDark ?: isSystemInDarkTheme()
    val colorScheme = when (appTheme) {
        AppTheme.MONOCHROME -> {
            if (useDarkTheme) MonochromeDarkColorScheme else MonochromeLightColorScheme
        }

        AppTheme.SYSTEM,
        AppTheme.LIGHT,
        AppTheme.DARK,
        -> if (useDarkTheme) DarkColorScheme else LightColorScheme
    }

    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalBlurRadius provides BlurRadius(),
        LocalAppTheme provides appTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
