package dev.alenajam.opendialer.core.common

import android.app.Notification
import android.app.NotificationManager
import android.content.Context

/**
 * Shared identity of the call-log notification stacks (missed calls and blocked calls).
 *
 * Lives in core:common so the call-log screen can dismiss both stacks when the user opens
 * the call log, without feature:calls depending on feature:inCall.
 */
object CallLogNotificationState {
    const val MISSED_NOTIFICATION_ID = 1002
    const val MISSED_SUMMARY_TAG = "missed-calls-summary"
    const val MISSED_CHILD_TAG_PREFIX = "missed-call-"

    const val BLOCKED_NOTIFICATION_ID = 1003
    const val BLOCKED_SUMMARY_TAG = "blocked-calls-summary"
    const val BLOCKED_CHILD_TAG_PREFIX = "blocked-call-"

    fun cancelMissed(context: Context) {
        cancelStack(
            context = context,
            summaryTag = MISSED_SUMMARY_TAG,
            notificationId = MISSED_NOTIFICATION_ID,
            childTagPrefix = MISSED_CHILD_TAG_PREFIX,
            category = Notification.CATEGORY_MISSED_CALL,
        )
    }

    fun cancelBlocked(context: Context) {
        cancelStack(
            context = context,
            summaryTag = BLOCKED_SUMMARY_TAG,
            notificationId = BLOCKED_NOTIFICATION_ID,
            childTagPrefix = BLOCKED_CHILD_TAG_PREFIX,
            category = null,
        )
    }

    fun cancelAll(context: Context) {
        cancelMissed(context)
        cancelBlocked(context)
    }

    private fun cancelStack(
        context: Context,
        summaryTag: String,
        notificationId: Int,
        childTagPrefix: String,
        category: String?
    ) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.cancel(summaryTag, notificationId)
        nm.activeNotifications
            .filter {
                (category != null && it.notification.category == category) ||
                    it.tag?.startsWith(childTagPrefix) == true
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
