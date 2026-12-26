package ru.sotber.onetapsound.data.system

import android.app.NotificationManager
import android.content.Context
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import ru.sotber.onetapsound.domain.model.SystemPermissionsState
import ru.sotber.onetapsound.domain.repository.SystemPermissionChecker

@Singleton
class AndroidSystemPermissionChecker @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val notificationManager: NotificationManager,
) : SystemPermissionChecker {

    override fun getPermissionsState(): SystemPermissionsState = SystemPermissionsState(
        isDndAccessGranted = runCatching {
            notificationManager.isNotificationPolicyAccessGranted
        }.getOrDefault(false),
        isWriteSettingsGranted = runCatching {
            Settings.System.canWrite(context)
        }.getOrDefault(false),
    )
}
