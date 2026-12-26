package ru.sotber.onetapsound.ui.screens.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.sotber.onetapsound.data.preferences.UserPreferencesRepository
import ru.sotber.onetapsound.di.CoroutineDispatchers
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.domain.usecase.ApplySoundProfileUseCase
import ru.sotber.onetapsound.domain.usecase.SecretTapDetector
import ru.sotber.onetapsound.testing.FakeSoundProfileRepository
import ru.sotber.onetapsound.testing.FakeSystemPermissionChecker
import ru.sotber.onetapsound.testing.FakeSystemSettingsGateway
import ru.sotber.onetapsound.testing.InMemoryPreferencesDataStore

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private var currentClockMs = 0L

    @Before
    fun setUp() {
        currentClockMs = 0L
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `transitions from ready to applied and back to idle after feedback duration`() = runTest {
        val viewModel = createViewModel()
        runCurrent()

        val initial = viewModel.uiState.value as HomeUiState.Ready
        assertEquals(HomeFeedbackState.IDLE, initial.feedbackState)

        viewModel.onPrimaryButtonClick()
        runCurrent()

        val applied = viewModel.uiState.value as HomeUiState.Ready
        assertEquals(HomeFeedbackState.APPLIED, applied.feedbackState)

        advanceTimeBy(HomeViewModel.FEEDBACK_DISPLAY_DURATION_MS)
        runCurrent()

        val reset = viewModel.uiState.value as HomeUiState.Ready
        assertEquals(HomeFeedbackState.IDLE, reset.feedbackState)
    }

    @Test
    fun `reports partial applied when system permissions are missing`() = runTest {
        val viewModel = createViewModel(
            permissions = SystemPermissionsState(
                isDndAccessGranted = false,
                isWriteSettingsGranted = false,
            ),
        )
        runCurrent()

        viewModel.onPrimaryButtonClick()
        runCurrent()

        val state = viewModel.uiState.value as HomeUiState.Ready
        assertEquals(HomeFeedbackState.PARTIAL_APPLIED, state.feedbackState)
    }

    @Test
    fun `does not open secret settings when holding nine seconds without prior tap`() = runTest {
        val viewModel = createViewModel()
        runCurrent()

        viewModel.onPrimaryButtonPressStart()
        advanceTimeBy(SecretTapDetector.REQUIRED_HOLD_DURATION_MS)
        runCurrent()

        val emitted = withTimeoutOrNull(50L) {
            viewModel.navigationEvents.first()
        }
        assertNull(emitted)
    }

    @Test
    fun `does not open secret settings when released before nine seconds after tap`() = runTest {
        val viewModel = createViewModel()
        runCurrent()

        currentClockMs = 1_000L
        viewModel.onPrimaryButtonClick()
        runCurrent()

        currentClockMs = 2_000L
        viewModel.onPrimaryButtonPressStart()
        advanceTimeBy(SecretTapDetector.REQUIRED_HOLD_DURATION_MS - 1L)
        runCurrent()
        viewModel.onPrimaryButtonPressEnd()
        advanceUntilIdle()

        val emitted = withTimeoutOrNull(50L) {
            viewModel.navigationEvents.first()
        }
        assertNull(emitted)
    }

    @Test
    fun `emits open secret settings after holding nine seconds following initial tap`() = runTest {
        val viewModel = createViewModel()
        runCurrent()

        currentClockMs = 1_000L
        viewModel.onPrimaryButtonClick()
        runCurrent()

        currentClockMs = 2_200L
        viewModel.onPrimaryButtonPressStart()
        advanceTimeBy(SecretTapDetector.REQUIRED_HOLD_DURATION_MS)
        runCurrent()

        val event = viewModel.navigationEvents.first()
        assertEquals(HomeNavigationEvent.OpenSecretSettings, event)
        assertEquals(
            HomeFeedbackState.IDLE,
            (viewModel.uiState.value as HomeUiState.Ready).feedbackState,
        )
    }

    @Test
    fun `does not open secret settings when hold starts after window expires`() = runTest {
        val viewModel = createViewModel()
        runCurrent()

        currentClockMs = 1_000L
        viewModel.onPrimaryButtonClick()
        runCurrent()

        currentClockMs = 1_000L + SecretTapDetector.HOLD_START_WINDOW_MS + 100L
        viewModel.onPrimaryButtonPressStart()
        advanceTimeBy(SecretTapDetector.REQUIRED_HOLD_DURATION_MS)
        runCurrent()

        val emitted = withTimeoutOrNull(50L) {
            viewModel.navigationEvents.first()
        }
        assertNull(emitted)
    }

    @Test
    fun `debounces repeated apply calls during rapid tap burst`() = runTest {
        val gateway = FakeSystemSettingsGateway()
        val viewModel = createViewModel(gateway = gateway)
        runCurrent()

        viewModel.onPrimaryButtonClick()
        runCurrent()
        val callsAfterFirstTap = gateway.applyCallsCount
        assertTrue(callsAfterFirstTap > 0)

        currentClockMs = 100L
        viewModel.onPrimaryButtonClick()
        runCurrent()

        assertEquals(callsAfterFirstTap, gateway.applyCallsCount)
    }

    private fun createViewModel(
        gateway: FakeSystemSettingsGateway = FakeSystemSettingsGateway(),
        permissions: SystemPermissionsState = SystemPermissionsState(
            isDndAccessGranted = true,
            isWriteSettingsGranted = true,
        ),
    ): HomeViewModel {
        val permissionChecker = FakeSystemPermissionChecker(permissions)
        val dispatchers = CoroutineDispatchers(
            io = testDispatcher,
            default = testDispatcher,
            main = testDispatcher,
        )
        return HomeViewModel(
            profileRepository = FakeSoundProfileRepository(),
            userPreferencesRepository = UserPreferencesRepository(InMemoryPreferencesDataStore()),
            applySoundProfileUseCase = ApplySoundProfileUseCase(gateway, permissionChecker),
            secretTapDetector = SecretTapDetector(clockMs = { currentClockMs }),
            clockMs = { currentClockMs },
            dispatchers = dispatchers,
        )
    }
}
