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
import org.junit.After
import org.junit.Assert.assertEquals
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
    fun `emits open secret settings event on ninth tap within five seconds`() = runTest {
        val gateway = FakeSystemSettingsGateway()
        val viewModel = createViewModel(gateway = gateway)
        runCurrent()

        repeat(9) { index ->
            currentClockMs = index * 100L
            viewModel.onPrimaryButtonClick()
        }
        advanceUntilIdle()

        val event = viewModel.navigationEvents.first()
        assertEquals(HomeNavigationEvent.OpenSecretSettings, event)
        assertEquals(HomeFeedbackState.IDLE, (viewModel.uiState.value as HomeUiState.Ready).feedbackState)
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
