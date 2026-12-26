package ru.sotber.onetapsound.testing

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.DeviceSettingsSnapshot
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.domain.model.VolumeLevels
import ru.sotber.onetapsound.domain.repository.SoundProfileRepository
import ru.sotber.onetapsound.domain.repository.SystemPermissionChecker
import ru.sotber.onetapsound.domain.repository.SystemSettingsGateway

class InMemoryPreferencesDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences,
    ): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

class FakeSoundProfileRepository(
    initial: SoundProfile = SoundProfile.DEFAULT,
) : SoundProfileRepository {
    private val state = MutableStateFlow(initial)

    override fun observeProfile(): Flow<SoundProfile> = state

    override suspend fun getProfile(): SoundProfile = state.value

    override suspend fun saveProfile(profile: SoundProfile) {
        state.value = profile.sanitized()
    }

    override suspend fun updateProfile(transform: (SoundProfile) -> SoundProfile) {
        state.value = transform(state.value).sanitized()
    }

    override suspend fun resetToDefault() {
        state.value = SoundProfile.DEFAULT
    }
}

class FakeSystemPermissionChecker(
    var current: SystemPermissionsState = SystemPermissionsState(
        isDndAccessGranted = true,
        isWriteSettingsGranted = true,
    ),
) : SystemPermissionChecker {
    override fun getPermissionsState(): SystemPermissionsState = current
}

class FakeSystemSettingsGateway(
    var snapshot: DeviceSettingsSnapshot = DeviceSettingsSnapshot(
        volumes = VolumeLevels(mediaPercent = 55),
        ringerMode = RingerModeOption.NORMAL,
        dndMode = DndModeOption.OFF,
        autoBrightness = false,
        brightnessPercent = 80,
        screenTimeout = ScreenTimeoutOption.MIN_5,
        autoRotate = true,
        vibrateWhenRinging = true,
        hapticFeedbackEnabled = false,
        touchSoundsEnabled = true,
        lockScreenSoundsEnabled = true,
    ),
) : SystemSettingsGateway {
    var applyCallsCount: Int = 0

    override fun setDndMode(mode: DndModeOption): Boolean {
        applyCallsCount++
        return true
    }

    override fun setRingerMode(mode: RingerModeOption): Boolean {
        applyCallsCount++
        return true
    }

    override fun getCurrentRingerMode(): RingerModeOption = RingerModeOption.NORMAL

    override fun setStreamVolumePercent(stream: AudioStreamType, percent: Int): Boolean {
        applyCallsCount++
        return true
    }

    override fun setAutoBrightness(enabled: Boolean): Boolean {
        applyCallsCount++
        return true
    }

    override fun setBrightnessPercent(percent: Int): Boolean {
        applyCallsCount++
        return true
    }

    override fun setScreenTimeoutMs(durationMs: Long): Boolean {
        applyCallsCount++
        return true
    }

    override fun setAutoRotate(enabled: Boolean): Boolean {
        applyCallsCount++
        return true
    }

    override fun setVibrateWhenRinging(enabled: Boolean): Boolean {
        applyCallsCount++
        return true
    }

    override fun setHapticFeedbackEnabled(enabled: Boolean): Boolean {
        applyCallsCount++
        return true
    }

    override fun setTouchSoundsEnabled(enabled: Boolean): Boolean {
        applyCallsCount++
        return true
    }

    override fun setLockScreenSoundsEnabled(enabled: Boolean): Boolean {
        applyCallsCount++
        return true
    }

    override fun captureCurrentSettings(): DeviceSettingsSnapshot = snapshot
}
