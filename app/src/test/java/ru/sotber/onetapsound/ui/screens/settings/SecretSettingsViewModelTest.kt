package ru.sotber.onetapsound.ui.screens.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.sotber.onetapsound.data.preferences.AppTheme
import ru.sotber.onetapsound.data.preferences.UserPreferencesRepository
import ru.sotber.onetapsound.di.CoroutineDispatchers
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.ButtonLabelSanitizer
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.domain.usecase.ApplySoundProfileUseCase
import ru.sotber.onetapsound.domain.usecase.CaptureCurrentDeviceProfileUseCase
import ru.sotber.onetapsound.testing.FakeSoundProfileRepository
import ru.sotber.onetapsound.testing.FakeSystemPermissionChecker
import ru.sotber.onetapsound.testing.FakeSystemSettingsGateway
import ru.sotber.onetapsound.testing.InMemoryPreferencesDataStore

@OptIn(ExperimentalCoroutinesApi::class)
class SecretSettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `autosaves profile edits theme and sanitized button label`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.setStreamVolumePercent(AudioStreamType.ALARM, 35)
        viewModel.setRingerMode(RingerModeOption.VIBRATE)
        viewModel.setDndMode(DndModeOption.ALARMS_ONLY)
        viewModel.setScreenTimeout(ScreenTimeoutOption.MIN_10)
        viewModel.setAppTheme(AppTheme.DARK)
        viewModel.setPrimaryButtonLabel("  Настроить\nтелефон  " + "x".repeat(50))
        advanceUntilIdle()

        val state = viewModel.uiState.value as SecretSettingsUiState.Content
        assertEquals(35, state.profile.volumes.alarmPercent)
        assertEquals(RingerModeOption.VIBRATE, state.profile.ringerMode)
        assertEquals(DndModeOption.ALARMS_ONLY, state.profile.dndMode)
        assertEquals(ScreenTimeoutOption.MIN_10, state.profile.display.screenTimeout)
        assertEquals(AppTheme.DARK, state.appTheme)
        assertEquals(ButtonLabelSanitizer.MAX_BUTTON_LABEL_LENGTH, state.customButtonLabel.length)

        viewModel.setAppTheme(AppTheme.MONOCHROME)
        advanceUntilIdle()
        assertEquals(AppTheme.MONOCHROME, (viewModel.uiState.value as SecretSettingsUiState.Content).appTheme)
    }

    @Test
    fun `refreshes permissions and captures current device settings`() = runTest {
        val permissionChecker = FakeSystemPermissionChecker(
            SystemPermissionsState(isDndAccessGranted = false, isWriteSettingsGranted = false),
        )
        val viewModel = createViewModel(permissionChecker = permissionChecker)
        advanceUntilIdle()

        permissionChecker.current = SystemPermissionsState(
            isDndAccessGranted = true,
            isWriteSettingsGranted = true,
        )
        viewModel.refreshPermissions()
        viewModel.captureCurrentSettings()
        advanceUntilIdle()

        val state = viewModel.uiState.value as SecretSettingsUiState.Content
        assertTrue(state.permissions.isDndAccessGranted)
        assertTrue(state.permissions.isWriteSettingsGranted)
        assertEquals(55, state.profile.volumes.mediaPercent)
        assertEquals(SettingsBanner.CapturedCurrentSettings, state.banner)
    }

    @Test
    fun `test apply and reset emit expected banners`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.setStreamVolumePercent(AudioStreamType.MEDIA, 10)
        viewModel.testApplyProfile()
        advanceUntilIdle()

        val afterTest = viewModel.uiState.value as SecretSettingsUiState.Content
        assertTrue(afterTest.banner is SettingsBanner.TestSuccess)

        viewModel.resetProfileToDefault()
        advanceUntilIdle()

        val afterReset = viewModel.uiState.value as SecretSettingsUiState.Content
        assertEquals(SoundProfile.DEFAULT, afterReset.profile)
        assertEquals(SettingsBanner.ResetDone, afterReset.banner)
    }

    private fun createViewModel(
        permissionChecker: FakeSystemPermissionChecker = FakeSystemPermissionChecker(),
    ): SecretSettingsViewModel {
        val repository = FakeSoundProfileRepository()
        val gateway = FakeSystemSettingsGateway()
        val dispatchers = CoroutineDispatchers(
            io = testDispatcher,
            default = testDispatcher,
            main = testDispatcher,
        )
        return SecretSettingsViewModel(
            profileRepository = repository,
            userPreferencesRepository = UserPreferencesRepository(InMemoryPreferencesDataStore()),
            permissionChecker = permissionChecker,
            applySoundProfileUseCase = ApplySoundProfileUseCase(gateway, permissionChecker),
            captureCurrentDeviceProfileUseCase = CaptureCurrentDeviceProfileUseCase(gateway, repository),
            dispatchers = dispatchers,
        )
    }
}
