package ru.sotber.onetapsound.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.sotber.onetapsound.data.preferences.UserPreferencesRepository
import ru.sotber.onetapsound.di.CoroutineDispatchers
import ru.sotber.onetapsound.domain.model.ApplyProfileResult
import ru.sotber.onetapsound.domain.repository.SoundProfileRepository
import ru.sotber.onetapsound.domain.usecase.ApplySoundProfileUseCase
import ru.sotber.onetapsound.domain.usecase.SecretTapDetector

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val profileRepository: SoundProfileRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val applySoundProfileUseCase: ApplySoundProfileUseCase,
    private val secretTapDetector: SecretTapDetector,
    private val clockMs: () -> Long,
    private val dispatchers: CoroutineDispatchers,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val navigationChannel = Channel<HomeNavigationEvent>(Channel.BUFFERED)
    val navigationEvents: Flow<HomeNavigationEvent> = navigationChannel.receiveAsFlow()

    private var applyJob: Job? = null
    private var resetFeedbackJob: Job? = null
    private var secretHoldJob: Job? = null
    private var lastApplyTimestampMs: Long = INITIAL_TIMESTAMP_MS

    init {
        viewModelScope.launch {
            userPreferencesRepository.observePrimaryButtonLabel().collect { label ->
                _uiState.update { current ->
                    when (current) {
                        HomeUiState.Loading -> HomeUiState.Ready(customButtonLabel = label)
                        is HomeUiState.Ready -> current.copy(customButtonLabel = label)
                    }
                }
            }
        }
    }

    fun onPrimaryButtonClick() {
        secretHoldJob?.cancel()
        secretHoldJob = null
        secretTapDetector.registerTap()

        val nowMs = clockMs()
        // Защита от очереди системных вызовов при частых повторных нажатиях.
        if (lastApplyTimestampMs != INITIAL_TIMESTAMP_MS &&
            nowMs - lastApplyTimestampMs < APPLY_DEBOUNCE_MS
        ) {
            return
        }
        lastApplyTimestampMs = nowMs

        applyProfile()
    }

    fun onPrimaryButtonPressStart() {
        secretHoldJob?.cancel()
        secretHoldJob = null
        if (!secretTapDetector.tryStartSecretHold()) return

        secretHoldJob = viewModelScope.launch {
            delay(SecretTapDetector.REQUIRED_HOLD_DURATION_MS)
            openSecretSettings()
        }
    }

    fun onPrimaryButtonPressEnd() {
        secretHoldJob?.cancel()
        secretHoldJob = null
    }

    private fun openSecretSettings() {
        applyJob?.cancel()
        resetFeedbackJob?.cancel()
        secretHoldJob = null
        updateFeedback(HomeFeedbackState.IDLE)
        navigationChannel.trySend(HomeNavigationEvent.OpenSecretSettings)
    }

    private fun applyProfile() {
        applyJob?.cancel()
        resetFeedbackJob?.cancel()
        updateFeedback(HomeFeedbackState.APPLYING)

        applyJob = viewModelScope.launch {
            val result = withContext(dispatchers.io) {
                val profile = profileRepository.getProfile()
                applySoundProfileUseCase(profile)
            }
            val feedbackState = result.toFeedbackState()
            updateFeedback(feedbackState)
            scheduleFeedbackReset()
        }
    }

    private fun scheduleFeedbackReset() {
        resetFeedbackJob?.cancel()
        resetFeedbackJob = viewModelScope.launch {
            delay(FEEDBACK_DISPLAY_DURATION_MS)
            updateFeedback(HomeFeedbackState.IDLE)
        }
    }

    private fun updateFeedback(feedbackState: HomeFeedbackState) {
        _uiState.update { current ->
            when (current) {
                HomeUiState.Loading -> current
                is HomeUiState.Ready -> current.copy(feedbackState = feedbackState)
            }
        }
    }

    private fun ApplyProfileResult.toFeedbackState(): HomeFeedbackState = when (this) {
        is ApplyProfileResult.Success -> HomeFeedbackState.APPLIED
        is ApplyProfileResult.PartialSuccess -> HomeFeedbackState.PARTIAL_APPLIED
        ApplyProfileResult.NoEnabledSections -> HomeFeedbackState.NO_ENABLED_SECTIONS
        ApplyProfileResult.Failure -> HomeFeedbackState.ERROR
    }

    companion object {
        const val APPLY_DEBOUNCE_MS = 350L
        const val FEEDBACK_DISPLAY_DURATION_MS = 2_500L
        private const val INITIAL_TIMESTAMP_MS = -1L
    }
}
