package ru.sotber.onetapsound.data.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Создаёт безопасные Intent для перехода в системные экраны выдачи разрешений
 * с fallback на общий экран настроек для прошивок ColorOS / Android 9.
 */
object SystemSettingsIntentFactory {

    private const val PACKAGE_URI_SCHEME = "package"

    fun openDndAccessSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        return launchFirstResolvable(context, candidates)
    }

    fun openWriteSettings(context: Context): Boolean {
        val packageUri = Uri.fromParts(PACKAGE_URI_SCHEME, context.packageName, null)
        val candidates = listOf(
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, packageUri),
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri),
            Intent(Settings.ACTION_SETTINGS),
        )
        return launchFirstResolvable(context, candidates)
    }

    private fun launchFirstResolvable(context: Context, intents: List<Intent>): Boolean {
        val packageManager = context.packageManager
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(packageManager) != null) {
                val started = runCatching { context.startActivity(intent) }.isSuccess
                if (started) return true
            }
        }
        return false
    }
}
