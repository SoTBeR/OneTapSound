package ru.sotber.onetapsound.ui.screens.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.ui.components.shimmerEffect
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.OneTapSoundTheme

private val HEADER_SKELETON_HEIGHT = 48.dp
private val LARGE_CARD_SKELETON_HEIGHT = 160.dp
private val MEDIUM_CARD_SKELETON_HEIGHT = 120.dp

@Composable
fun SettingsSkeleton(
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialThemeSpacing.medium),
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(MaterialThemeSpacing.medium),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(HEADER_SKELETON_HEIGHT)
                .clip(MaterialTheme.shapes.small)
                .shimmerEffect(),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(LARGE_CARD_SKELETON_HEIGHT)
                .clip(MaterialTheme.shapes.medium)
                .shimmerEffect(),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(LARGE_CARD_SKELETON_HEIGHT)
                .clip(MaterialTheme.shapes.medium)
                .shimmerEffect(),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(MEDIUM_CARD_SKELETON_HEIGHT)
                .clip(MaterialTheme.shapes.medium)
                .shimmerEffect(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsSkeletonPreview() {
    OneTapSoundTheme {
        SettingsSkeleton()
    }
}
