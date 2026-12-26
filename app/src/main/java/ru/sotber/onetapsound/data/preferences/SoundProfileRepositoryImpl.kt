package ru.sotber.onetapsound.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ru.sotber.onetapsound.domain.model.DisplaySettings
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.ScreenTimeoutOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemFeedbackSettings
import ru.sotber.onetapsound.domain.model.VolumeLevels
import ru.sotber.onetapsound.domain.repository.SoundProfileRepository

@Singleton
class SoundProfileRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SoundProfileRepository {

    private object Keys {
        val VOLUME_ENABLED = booleanPreferencesKey("profile_volume_enabled")
        val VOLUME_MEDIA = intPreferencesKey("profile_volume_media")
        val VOLUME_RING = intPreferencesKey("profile_volume_ring")
        val VOLUME_NOTIFICATION = intPreferencesKey("profile_volume_notification")
        val VOLUME_ALARM = intPreferencesKey("profile_volume_alarm")
        val VOLUME_VOICE_CALL = intPreferencesKey("profile_volume_voice_call")
        val VOLUME_SYSTEM = intPreferencesKey("profile_volume_system")

        val RINGER_MODE_ENABLED = booleanPreferencesKey("profile_ringer_mode_enabled")
        val RINGER_MODE = stringPreferencesKey("profile_ringer_mode")

        val DND_ENABLED = booleanPreferencesKey("profile_dnd_enabled")
        val DND_MODE = stringPreferencesKey("profile_dnd_mode")

        val DISPLAY_ENABLED = booleanPreferencesKey("profile_display_enabled")
        val DISPLAY_AUTO_BRIGHTNESS = booleanPreferencesKey("profile_display_auto_brightness")
        val DISPLAY_BRIGHTNESS_PERCENT = intPreferencesKey("profile_display_brightness_percent")
        val DISPLAY_SCREEN_TIMEOUT = stringPreferencesKey("profile_display_screen_timeout")
        val DISPLAY_AUTO_ROTATE = booleanPreferencesKey("profile_display_auto_rotate")

        val FEEDBACK_ENABLED = booleanPreferencesKey("profile_feedback_enabled")
        val FEEDBACK_VIBRATE_WHEN_RINGING = booleanPreferencesKey("profile_feedback_vibrate_ringing")
        val FEEDBACK_HAPTIC_ENABLED = booleanPreferencesKey("profile_feedback_haptic")
        val FEEDBACK_TOUCH_SOUNDS = booleanPreferencesKey("profile_feedback_touch_sounds")
        val FEEDBACK_LOCK_SCREEN_SOUNDS = booleanPreferencesKey("profile_feedback_lock_sounds")
    }

    override fun observeProfile(): Flow<SoundProfile> = dataStore.data.map(::readProfile)

    override suspend fun getProfile(): SoundProfile = readProfile(dataStore.data.first())

    override suspend fun saveProfile(profile: SoundProfile) {
        val safeProfile = profile.sanitized()
        dataStore.edit { prefs ->
            writeProfile(prefs, safeProfile)
        }
    }

    override suspend fun updateProfile(transform: (SoundProfile) -> SoundProfile) {
        dataStore.edit { prefs ->
            val current = readProfile(prefs)
            val updated = transform(current).sanitized()
            writeProfile(prefs, updated)
        }
    }

    override suspend fun resetToDefault() {
        dataStore.edit { prefs ->
            writeProfile(prefs, SoundProfile.DEFAULT)
        }
    }

    private fun readProfile(prefs: Preferences): SoundProfile {
        val default = SoundProfile.DEFAULT
        return SoundProfile(
            isVolumeEnabled = prefs[Keys.VOLUME_ENABLED] ?: default.isVolumeEnabled,
            volumes = VolumeLevels(
                mediaPercent = prefs[Keys.VOLUME_MEDIA] ?: default.volumes.mediaPercent,
                ringPercent = prefs[Keys.VOLUME_RING] ?: default.volumes.ringPercent,
                notificationPercent = prefs[Keys.VOLUME_NOTIFICATION]
                    ?: default.volumes.notificationPercent,
                alarmPercent = prefs[Keys.VOLUME_ALARM] ?: default.volumes.alarmPercent,
                voiceCallPercent = prefs[Keys.VOLUME_VOICE_CALL]
                    ?: default.volumes.voiceCallPercent,
                systemPercent = prefs[Keys.VOLUME_SYSTEM] ?: default.volumes.systemPercent,
            ),
            isRingerModeEnabled = prefs[Keys.RINGER_MODE_ENABLED] ?: default.isRingerModeEnabled,
            ringerMode = RingerModeOption.fromStorageKey(prefs[Keys.RINGER_MODE]),
            isDndEnabled = prefs[Keys.DND_ENABLED] ?: default.isDndEnabled,
            dndMode = DndModeOption.fromStorageKey(prefs[Keys.DND_MODE]),
            display = DisplaySettings(
                isEnabled = prefs[Keys.DISPLAY_ENABLED] ?: default.display.isEnabled,
                autoBrightness = prefs[Keys.DISPLAY_AUTO_BRIGHTNESS]
                    ?: default.display.autoBrightness,
                brightnessPercent = prefs[Keys.DISPLAY_BRIGHTNESS_PERCENT]
                    ?: default.display.brightnessPercent,
                screenTimeout = ScreenTimeoutOption.fromStorageKey(
                    prefs[Keys.DISPLAY_SCREEN_TIMEOUT],
                ),
                autoRotate = prefs[Keys.DISPLAY_AUTO_ROTATE] ?: default.display.autoRotate,
            ),
            systemFeedback = SystemFeedbackSettings(
                isEnabled = prefs[Keys.FEEDBACK_ENABLED] ?: default.systemFeedback.isEnabled,
                vibrateWhenRinging = prefs[Keys.FEEDBACK_VIBRATE_WHEN_RINGING]
                    ?: default.systemFeedback.vibrateWhenRinging,
                hapticFeedbackEnabled = prefs[Keys.FEEDBACK_HAPTIC_ENABLED]
                    ?: default.systemFeedback.hapticFeedbackEnabled,
                touchSoundsEnabled = prefs[Keys.FEEDBACK_TOUCH_SOUNDS]
                    ?: default.systemFeedback.touchSoundsEnabled,
                lockScreenSoundsEnabled = prefs[Keys.FEEDBACK_LOCK_SCREEN_SOUNDS]
                    ?: default.systemFeedback.lockScreenSoundsEnabled,
            ),
        ).sanitized()
    }

    private fun writeProfile(prefs: MutablePreferences, profile: SoundProfile) {
        prefs[Keys.VOLUME_ENABLED] = profile.isVolumeEnabled
        prefs[Keys.VOLUME_MEDIA] = profile.volumes.mediaPercent
        prefs[Keys.VOLUME_RING] = profile.volumes.ringPercent
        prefs[Keys.VOLUME_NOTIFICATION] = profile.volumes.notificationPercent
        prefs[Keys.VOLUME_ALARM] = profile.volumes.alarmPercent
        prefs[Keys.VOLUME_VOICE_CALL] = profile.volumes.voiceCallPercent
        prefs[Keys.VOLUME_SYSTEM] = profile.volumes.systemPercent

        prefs[Keys.RINGER_MODE_ENABLED] = profile.isRingerModeEnabled
        prefs[Keys.RINGER_MODE] = profile.ringerMode.storageKey

        prefs[Keys.DND_ENABLED] = profile.isDndEnabled
        prefs[Keys.DND_MODE] = profile.dndMode.storageKey

        prefs[Keys.DISPLAY_ENABLED] = profile.display.isEnabled
        prefs[Keys.DISPLAY_AUTO_BRIGHTNESS] = profile.display.autoBrightness
        prefs[Keys.DISPLAY_BRIGHTNESS_PERCENT] = profile.display.brightnessPercent
        prefs[Keys.DISPLAY_SCREEN_TIMEOUT] = profile.display.screenTimeout.storageKey
        prefs[Keys.DISPLAY_AUTO_ROTATE] = profile.display.autoRotate

        prefs[Keys.FEEDBACK_ENABLED] = profile.systemFeedback.isEnabled
        prefs[Keys.FEEDBACK_VIBRATE_WHEN_RINGING] = profile.systemFeedback.vibrateWhenRinging
        prefs[Keys.FEEDBACK_HAPTIC_ENABLED] = profile.systemFeedback.hapticFeedbackEnabled
        prefs[Keys.FEEDBACK_TOUCH_SOUNDS] = profile.systemFeedback.touchSoundsEnabled
        prefs[Keys.FEEDBACK_LOCK_SCREEN_SOUNDS] = profile.systemFeedback.lockScreenSoundsEnabled
    }
}
