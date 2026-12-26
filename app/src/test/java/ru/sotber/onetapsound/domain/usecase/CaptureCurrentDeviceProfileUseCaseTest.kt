package ru.sotber.onetapsound.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.DeviceSettingsSnapshot
import ru.sotber.onetapsound.domain.model.DisplaySettings
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemFeedbackSettings
import ru.sotber.onetapsound.domain.model.VolumeLevels
import ru.sotber.onetapsound.domain.repository.SoundProfileRepository
import ru.sotber.onetapsound.domain.repository.SystemSettingsGateway

class CaptureCurrentDeviceProfileUseCaseTest {

    @Test
    fun `updates profile values while preserving enabled flags and falling back on nulls`() = runTest {
        val initial = SoundProfile(
            isVolumeEnabled = false,
            isRingerModeEnabled = true,
            isDndEnabled = false,
            display = DisplaySettings(isEnabled = false, autoRotate = true),
            systemFeedback = SystemFeedbackSettings(isEnabled = true, touchSoundsEnabled = true),
        )
        val repository = FakeSoundProfileRepository(initial)
        val snapshot = DeviceSettingsSnapshot(
            volumes = VolumeLevels(mediaPercent = 40, ringPercent = 100),
            ringerMode = RingerModeOption.VIBRATE,
            dndMode = null,
            autoBrightness = false,
            brightnessPercent = 2, // должен зажаться до MIN_SAFE_BRIGHTNESS_PERCENT (5)
            screenTimeout = ScreenTimeoutOption.MIN_5,
            autoRotate = null,
            vibrateWhenRinging = false,
            hapticFeedbackEnabled = null,
            touchSoundsEnabled = false,
            lockScreenSoundsEnabled = true,
        )
        val useCase = CaptureCurrentDeviceProfileUseCase(
            settingsGateway = SnapshotOnlyGateway(snapshot),
            profileRepository = repository,
        )

        useCase()

        val saved = repository.getProfile()
        assertFalse(saved.isVolumeEnabled)
        assertFalse(saved.isDndEnabled)
        assertFalse(saved.display.isEnabled)
        assertTrue(saved.systemFeedback.isEnabled)
        assertEquals(40, saved.volumes.mediaPercent)
        assertEquals(100, saved.volumes.ringPercent)
        assertEquals(RingerModeOption.VIBRATE, saved.ringerMode)
        assertEquals(DndModeOption.OFF, saved.dndMode)
        assertEquals(DisplaySettings.MIN_SAFE_BRIGHTNESS_PERCENT, saved.display.brightnessPercent)
        assertEquals(ScreenTimeoutOption.MIN_5, saved.display.screenTimeout)
        assertTrue(saved.display.autoRotate)
        assertFalse(saved.systemFeedback.vibrateWhenRinging)
        assertTrue(saved.systemFeedback.hapticFeedbackEnabled)
        assertFalse(saved.systemFeedback.touchSoundsEnabled)
        assertTrue(saved.systemFeedback.lockScreenSoundsEnabled)
    }

    private class FakeSoundProfileRepository(initial: SoundProfile) : SoundProfileRepository {
        private val state = MutableStateFlow(initial)

        override fun observeProfile(): Flow<SoundProfile> = state

        override suspend fun getProfile(): SoundProfile = state.value

        override suspend fun saveProfile(profile: SoundProfile) {
            state.value = profile
        }

        override suspend fun updateProfile(transform: (SoundProfile) -> SoundProfile) {
            state.value = transform(state.value)
        }

        override suspend fun resetToDefault() {
            state.value = SoundProfile.DEFAULT
        }
    }

    private class SnapshotOnlyGateway(
        private val snapshot: DeviceSettingsSnapshot,
    ) : SystemSettingsGateway {
        override fun setDndMode(mode: DndModeOption) = false
        override fun setRingerMode(mode: RingerModeOption) = false
        override fun getCurrentRingerMode() = RingerModeOption.NORMAL
        override fun setStreamVolumePercent(stream: AudioStreamType, percent: Int) = false
        override fun setAutoBrightness(enabled: Boolean) = false
        override fun setBrightnessPercent(percent: Int) = false
        override fun setScreenTimeoutMs(durationMs: Long) = false
        override fun setAutoRotate(enabled: Boolean) = false
        override fun setVibrateWhenRinging(enabled: Boolean) = false
        override fun setHapticFeedbackEnabled(enabled: Boolean) = false
        override fun setTouchSoundsEnabled(enabled: Boolean) = false
        override fun setLockScreenSoundsEnabled(enabled: Boolean) = false
        override fun captureCurrentSettings(): DeviceSettingsSnapshot = snapshot
    }
}
