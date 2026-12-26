package ru.sotber.onetapsound.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Адаптивный тактильный отклик:
 * - Android 11+ (API 30+): семантические эффекты CONFIRM / REJECT.
 * - Android 9–10 (API 28–29): безопасный fallback на VIRTUAL_KEY / LONG_PRESS.
 */
object PlatformHaptics {

    fun performConfirm(view: View) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        view.performHapticFeedback(constant)
    }

    fun performReject(view: View) {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }

    fun performTap(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}
