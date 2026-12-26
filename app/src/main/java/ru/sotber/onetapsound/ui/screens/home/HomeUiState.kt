package ru.sotber.onetapsound.ui.screens.home

enum class HomeFeedbackState {
    IDLE,
    APPLYING,
    APPLIED,
    PARTIAL_APPLIED,
    NO_ENABLED_SECTIONS,
    ERROR,
}

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Ready(
        val customButtonLabel: String,
        val feedbackState: HomeFeedbackState = HomeFeedbackState.IDLE,
    ) : HomeUiState
}

sealed interface HomeNavigationEvent {
    data object OpenSecretSettings : HomeNavigationEvent
}
