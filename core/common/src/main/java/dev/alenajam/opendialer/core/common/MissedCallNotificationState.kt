package dev.alenajam.opendialer.core.common

import android.app.Notification
import android.app.NotificationManager
import android.content.Context

/**
 * Shared identity of the missed-call notification stack.
 *
 * Lives in core:common so the call-log screen can dismiss the stack when the user opens the
 * call log, without feature:calls depending on feature:inCall.
 */
object MissedCallNotificationState {
    const val NOTIFICATION_ID = 1002
    const val SUMMARY_TAG = "missed-calls-summary"
    const val CHILD_TAG_PREFIX = "missed-call-"

    fun cancelAll(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.cancel(SUMMARY_TAG, NOTIFICATION_ID)
        nm.activeNotifications
            .filter {
                it.notification.category == Notification.CATEGORY_MISSED_CALL ||
                    it.tag?.startsWith(CHILD_TAG_PREFIX) == true
            }
            .forEach { record ->
                val tag = record.tag
                if (tag == null) {
                    nm.cancel(record.id)
                } else {
                    nm.cancel(tag, record.id)
                }
            }
    }
}
