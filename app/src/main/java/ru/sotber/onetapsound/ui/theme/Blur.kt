package ru.sotber.onetapsound.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class BlurRadius(
    val level0: Dp = 0.dp,
    val level1: Dp = 5.dp,
    val level2: Dp = 10.dp,
    val level3: Dp = 15.dp,
    val level4: Dp = 20.dp,
    val level5: Dp = 25.dp,
)

val LocalBlurRadius = staticCompositionLocalOf { BlurRadius() }

val MaterialThemeBlurRadius: BlurRadius
    @Composable get() = LocalBlurRadius.current
