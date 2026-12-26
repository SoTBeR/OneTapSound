package ru.sotber.onetapsound.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sotber.onetapsound.ui.components.PlatformHaptics
import ru.sotber.onetapsound.ui.screens.home.components.HomeSkeleton
import ru.sotber.onetapsound.ui.screens.home.views.HomeContentView

@Composable
fun HomeScreen(
    onOpenSecretSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                HomeNavigationEvent.OpenSecretSettings -> {
                    PlatformHaptics.performConfirm(view)
                    onOpenSecretSettings()
                }
            }
        }
    }

    val feedbackState = (uiState as? HomeUiState.Ready)?.feedbackState
    LaunchedEffect(feedbackState) {
        when (feedbackState) {
            HomeFeedbackState.APPLIED -> PlatformHaptics.performConfirm(view)
            HomeFeedbackState.PARTIAL_APPLIED,
            HomeFeedbackState.NO_ENABLED_SECTIONS,
            HomeFeedbackState.ERROR,
            -> PlatformHaptics.performReject(view)

            else -> Unit
        }
    }

    when (val state = uiState) {
        HomeUiState.Loading -> HomeSkeleton()
        is HomeUiState.Ready -> HomeContentView(
            customButtonLabel = state.customButtonLabel,
            feedbackState = state.feedbackState,
            onPrimaryButtonClick = {
                PlatformHaptics.performTap(view)
                viewModel.onPrimaryButtonClick()
            },
            onPrimaryButtonPressStart = viewModel::onPrimaryButtonPressStart,
            onPrimaryButtonPressEnd = viewModel::onPrimaryButtonPressEnd,
        )
    }
}
