package ru.sotber.onetapsound.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.sotber.onetapsound.domain.model.ApplyProfileResult
import ru.sotber.onetapsound.domain.model.AudioStreamType
import ru.sotber.onetapsound.domain.model.DeviceSettingsSnapshot
import ru.sotber.onetapsound.domain.model.DisplaySettings
import ru.sotber.onetapsound.domain.model.DndModeOption
import ru.sotber.onetapsound.domain.model.MissingPermission
import ru.sotber.onetapsound.domain.model.RingerModeOption
import ru.sotber.onetapsound.domain.model.SoundProfile
import ru.sotber.onetapsound.domain.model.SystemFeedbackSettings
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.domain.repository.SystemPermissionChecker
import ru.sotber.onetapsound.domain.repository.SystemSettingsGateway

class ApplySoundProfileUseCaseTest {

    @Test
    fun `applies dnd off before ringer mode and volumes then display and feedback`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = true, writeSettings = true),
        )
        val profile = SoundProfile(
            dndMode = DndModeOption.OFF,
            ringerMode = RingerModeOption.NORMAL,
            display = DisplaySettings(isEnabled = true, autoBrightness = false, brightnessPercent = 70),
            systemFeedback = SystemFeedbackSettings(isEnabled = true),
        )

        val result = useCase(profile)

        assertTrue(result is ApplyProfileResult.Success)
        assertEquals("dnd:OFF", gateway.calls.first())
        assertEquals("ringer:NORMAL", gateway.calls[1])
        assertTrue(gateway.calls.contains("volume:RING:90"))
        assertTrue(gateway.calls.contains("volume:NOTIFICATION:80"))
        assertTrue(gateway.calls.contains("volume:SYSTEM:60"))
        assertTrue(gateway.calls.contains("brightness:70"))
    }

    @Test
    fun `applies dnd on as the very last step`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = true, writeSettings = true),
        )
        val profile = SoundProfile(
            dndMode = DndModeOption.PRIORITY,
            ringerMode = RingerModeOption.NORMAL,
        )

        val result = useCase(profile)

        assertTrue(result is ApplyProfileResult.Success)
        assertEquals("ringer:NORMAL", gateway.calls.first())
        assertEquals("dnd:PRIORITY", gateway.calls.last())
    }

    @Test
    fun `skips ring notification and system volumes in vibrate and silent modes`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = true, writeSettings = true),
        )

        useCase(
            SoundProfile(
                isDndEnabled = false,
                display = DisplaySettings(isEnabled = false),
                systemFeedback = SystemFeedbackSettings(isEnabled = false),
                ringerMode = RingerModeOption.VIBRATE,
            ),
        )

        assertTrue(gateway.calls.contains("volume:MEDIA:75"))
        assertTrue(gateway.calls.contains("volume:ALARM:90"))
        assertTrue(gateway.calls.contains("volume:VOICE_CALL:90"))
        assertFalse(gateway.calls.any { it.startsWith("volume:RING") })
        assertFalse(gateway.calls.any { it.startsWith("volume:NOTIFICATION") })
        assertFalse(gateway.calls.any { it.startsWith("volume:SYSTEM") })
    }

    @Test
    fun `returns partial success when dnd permission is missing`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = false, writeSettings = true),
        )

        val result = useCase(SoundProfile(dndMode = DndModeOption.OFF, ringerMode = RingerModeOption.NORMAL))

        assertTrue(result is ApplyProfileResult.PartialSuccess)
        val partial = result as ApplyProfileResult.PartialSuccess
        assertEquals(setOf(MissingPermission.DND_ACCESS), partial.missingPermissions)
        assertEquals(0, partial.failedParametersCount)
        assertFalse(gateway.calls.any { it.startsWith("dnd:") })
        assertTrue(gateway.calls.contains("ringer:NORMAL"))
    }

    @Test
    fun `returns partial success when write settings permission is missing`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = true, writeSettings = false),
        )

        val result = useCase(SoundProfile())

        assertTrue(result is ApplyProfileResult.PartialSuccess)
        val partial = result as ApplyProfileResult.PartialSuccess
        assertEquals(setOf(MissingPermission.WRITE_SETTINGS), partial.missingPermissions)
        assertFalse(gateway.calls.any { it.startsWith("brightness:") || it.startsWith("autoBrightness:") })
        assertTrue(gateway.calls.contains("volume:MEDIA:75"))
    }

    @Test
    fun `applies system and notification before ring to protect ring volume on aliased devices`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = true, writeSettings = true),
        )

        useCase(SoundProfile(dndMode = DndModeOption.OFF, ringerMode = RingerModeOption.NORMAL))

        val systemIndex = gateway.calls.indexOf("volume:SYSTEM:60")
        val notificationIndex = gateway.calls.indexOf("volume:NOTIFICATION:80")
        val ringIndex = gateway.calls.indexOf("volume:RING:90")
        assertTrue(systemIndex in 0 until notificationIndex)
        assertTrue(notificationIndex < ringIndex)
    }

    @Test
    fun `continues applying remaining settings when one call fails`() {
        val gateway = RecordingSystemSettingsGateway(failOnTouchSounds = true)
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = true, writeSettings = true),
        )

        val result = useCase(SoundProfile(display = DisplaySettings(isEnabled = false)))

        assertTrue(result is ApplyProfileResult.PartialSuccess)
        val partial = result as ApplyProfileResult.PartialSuccess
        assertEquals(1, partial.failedParametersCount)
        assertTrue(gateway.calls.contains("haptic:true"))
    }

    @Test
    fun `returns no enabled sections when all sections are disabled`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = true, writeSettings = true),
        )

        val result = useCase(
            SoundProfile(
                isVolumeEnabled = false,
                isRingerModeEnabled = false,
                isDndEnabled = false,
                display = DisplaySettings(isEnabled = false),
                systemFeedback = SystemFeedbackSettings(isEnabled = false),
            ),
        )

        assertEquals(ApplyProfileResult.NoEnabledSections, result)
        assertTrue(gateway.calls.isEmpty())
    }

    @Test
    fun `returns failure when all attempted settings fail or lack permission`() {
        val gateway = RecordingSystemSettingsGateway()
        val useCase = ApplySoundProfileUseCase(
            settingsGateway = gateway,
            permissionChecker = fixedPermissions(dnd = false, writeSettings = false),
        )

        val result = useCase(
            SoundProfile(
                isVolumeEnabled = false,
                isRingerModeEnabled = false,
                isDndEnabled = true,
                dndMode = DndModeOption.OFF,
                display = DisplaySettings(isEnabled = true),
                systemFeedback = SystemFeedbackSettings(isEnabled = false),
            ),
        )

        assertEquals(ApplyProfileResult.Failure, result)
    }

    private fun fixedPermissions(dnd: Boolean, writeSettings: Boolean): SystemPermissionChecker =
        object : SystemPermissionChecker {
            override fun getPermissionsState() = SystemPermissionsState(
                isDndAccessGranted = dnd,
                isWriteSettingsGranted = writeSettings,
            )
        }

    private class RecordingSystemSettingsGateway(
        private val currentRingerMode: RingerModeOption = RingerModeOption.NORMAL,
        private val failOnTouchSounds: Boolean = false,
    ) : SystemSettingsGateway {
        val calls = mutableListOf<String>()

        override fun setDndMode(mode: DndModeOption): Boolean {
            calls += "dnd:$mode"
            return true
        }

        override fun setRingerMode(mode: RingerModeOption): Boolean {
            calls += "ringer:$mode"
            return true
        }

        override fun getCurrentRingerMode(): RingerModeOption = currentRingerMode

        override fun setStreamVolumePercent(stream: AudioStreamType, percent: Int): Boolean {
            calls += "volume:$stream:$percent"
            return true
        }

        override fun setAutoBrightness(enabled: Boolean): Boolean {
            calls += "autoBrightness:$enabled"
            return true
        }

        override fun setBrightnessPercent(percent: Int): Boolean {
            calls += "brightness:$percent"
            return true
        }

        override fun setScreenTimeoutMs(durationMs: Long): Boolean {
            calls += "timeout:$durationMs"
            return true
        }

        override fun setAutoRotate(enabled: Boolean): Boolean {
            calls += "autoRotate:$enabled"
            return true
        }

        override fun setVibrateWhenRinging(enabled: Boolean): Boolean {
            calls += "vibrateRing:$enabled"
            return true
        }

        override fun setHapticFeedbackEnabled(enabled: Boolean): Boolean {
            calls += "haptic:$enabled"
            return true
        }

        override fun setTouchSoundsEnabled(enabled: Boolean): Boolean {
            calls += "touchSounds:$enabled"
            return !failOnTouchSounds
        }

        override fun captureCurrentSettings(): DeviceSettingsSnapshot =
            throw UnsupportedOperationException("Not used in ApplySoundProfileUseCaseTest")
    }
}
