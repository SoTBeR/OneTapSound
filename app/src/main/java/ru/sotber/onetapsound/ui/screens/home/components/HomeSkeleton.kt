package ru.sotber.onetapsound.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sotber.onetapsound.ui.components.shimmerEffect
import ru.sotber.onetapsound.ui.theme.MaterialThemeSpacing
import ru.sotber.onetapsound.ui.theme.OneTapSoundTheme

private val SKELETON_BUTTON_SIZE = 236.dp
private val SKELETON_STATUS_WIDTH = 180.dp
private val SKELETON_STATUS_HEIGHT = 24.dp

@Composable
fun HomeSkeleton(
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = MaterialThemeSpacing.large,
            alignment = Alignment.CenterVertically,
        ),
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(MaterialThemeSpacing.large),
    ) {
        Box(
            modifier = Modifier
                .size(SKELETON_BUTTON_SIZE)
                .clip(CircleShape)
                .shimmerEffect(),
        )
        Box(
            modifier = Modifier
                .width(SKELETON_STATUS_WIDTH)
                .height(SKELETON_STATUS_HEIGHT)
                .clip(MaterialTheme.shapes.small)
                .shimmerEffect(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeSkeletonPreview() {
    OneTapSoundTheme {
        HomeSkeleton()
    }
}
