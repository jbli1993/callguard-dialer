package dev.alenajam.opendialer.feature.inCall.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.CallLog.Calls
import dev.alenajam.opendialer.core.common.CallLogNotificationState
import dev.alenajam.opendialer.feature.inCall.R

/**
 * AOSP-Dialer-style blocked-call notifications.
 *
 * Kept separate from [MissedCallNotifications] so a blocked call never inflates the missed
 * count. The call log is the source of truth; the same blocked call maps to the same stable
 * tag, and opening the call log or dismissing the notification marks it read.
 */
object BlockedCallNotifications {

    private const val GROUP_KEY = "com.callguard.dialer.BLOCKED_CALLS"
    private const val SUMMARY_TAG = CallLogNotificationState.BLOCKED_SUMMARY_TAG
    private const val CHILD_TAG_PREFIX = CallLogNotificationState.BLOCKED_CHILD_TAG_PREFIX

    const val ACTION_DISMISS = "com.callguard.dialer.BLOCKED_CALL_DISMISS"
    const val EXTRA_CALL_ID = "com.callguard.dialer.extra.BLOCKED_CALL_ID"

    private const val NOTIFICATION_ID = CallLogNotificationState.BLOCKED_NOTIFICATION_ID
    private const val CHANNEL_ID = CallNotificationManager.CHANNEL_ID_BLOCKED_CALLS
    private const val PREFS_NAME = "blocked_call_notifications"
    private const val KEY_SINCE = "since"

    private data class BlockedCall(
        val id: Long,
        val number: String,
        val name: String?,
        val date: Long,
        val blockReason: Int,
        val accountComponent: String?,
        val accountId: String?
    )

    @Synchronized
    fun refresh(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val calls = queryBlockedCalls(context) ?: return

        val visible = calls.filterNot {
            MissedCallNotifications.isSelfManaged(context, it.accountComponent, it.accountId)
        }
        if (visible.isEmpty()) {
            // No unread blocked calls: remove any stale stack left from a previous refresh.
            CallLogNotificationState.cancelBlocked(context)
            return
        }

        postSummary(context, nm, visible.size)
        val keepTags = HashSet<String>()
        visible.forEach { call ->
            val tag = childTag(call.id)
            keepTags.add(tag)
            postChild(context, nm, call, tag)
        }

        // A blocked call that was read/deleted elsewhere must not leave an orphan child.
        nm.activeNotifications
            .filter {
                it.tag?.startsWith(CHILD_TAG_PREFIX) == true && it.tag !in keepTags
            }
            .forEach { cancel(nm, it.tag, it.id) }
    }

    /** Clear all blocked notifications and mark every new blocked call as read. */
    @Synchronized
    fun clear(context: Context) {
        markAllBlockedCallsRead(context)
        CallLogNotificationState.cancelBlocked(context)
    }

    /** Dismiss one blocked call (id < 0 means all). */
    @Synchronized
    fun dismiss(context: Context, callId: Long) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (callId < 0) {
            clear(context)
            return
        }
        markBlockedCallRead(context, callId)
        val tag = childTag(callId)
        val hasOtherChildren = nm.activeNotifications.any {
            it.tag?.startsWith(CHILD_TAG_PREFIX) == true && it.tag != tag
        }
        cancel(nm, tag, NOTIFICATION_ID)
        if (!hasOtherChildren) {
            cancel(nm, SUMMARY_TAG, NOTIFICATION_ID)
        }
        // Rebuild the summary/children so the remaining count is immediately correct.
        refresh(context)
    }

    private fun queryBlockedCalls(context: Context): List<BlockedCall>? {
        val projection = arrayOf(
            Calls._ID,
            Calls.NUMBER,
            Calls.CACHED_NAME,
            Calls.DATE,
            Calls.BLOCK_REASON,
            Calls.PHONE_ACCOUNT_COMPONENT_NAME,
            Calls.PHONE_ACCOUNT_ID
        )
        // Only consider calls that arrived after this feature first initialized. Older
        // blocked rows were never marked read (the dialer had no blocked notification
        // before), so without this watermark the first refresh would surface the whole
        // blocked history as one huge unread stack. The watermark is persisted so app
        // updates do not drop unread blocked calls from the previous version.
        val selection = "${Calls.NEW} = 1 AND ${Calls.IS_READ} IS NOT 1 AND " +
            "${Calls.DATE} > ? AND (" +
            "${Calls.TYPE} = ? OR (${Calls.BLOCK_REASON} IS NOT NULL AND ${Calls.BLOCK_REASON} != 0))"
        return try {
            context.contentResolver.query(
                Calls.CONTENT_URI,
                projection,
                selection,
                arrayOf(blockedSince(context).toString(), Calls.BLOCKED_TYPE.toString()),
                Calls.DEFAULT_SORT_ORDER
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(Calls._ID)
                val numberIndex = cursor.getColumnIndexOrThrow(Calls.NUMBER)
                val nameIndex = cursor.getColumnIndexOrThrow(Calls.CACHED_NAME)
                val dateIndex = cursor.getColumnIndexOrThrow(Calls.DATE)
                val reasonIndex = cursor.getColumnIndexOrThrow(Calls.BLOCK_REASON)
                val accountComponentIndex =
                    cursor.getColumnIndexOrThrow(Calls.PHONE_ACCOUNT_COMPONENT_NAME)
                val accountIdIndex = cursor.getColumnIndexOrThrow(Calls.PHONE_ACCOUNT_ID)
                buildList {
                    while (cursor.moveToNext()) {
                        add(
                            BlockedCall(
                                id = cursor.getLong(idIndex),
                                number = cursor.getString(numberIndex).orEmpty(),
                                name = cursor.getString(nameIndex),
                                date = cursor.getLong(dateIndex),
                                blockReason = cursor.getInt(reasonIndex),
                                accountComponent = cursor.getString(accountComponentIndex),
                                accountId = cursor.getString(accountIdIndex)
                            )
                        )
                    }
                }
            }
        } catch (_: SecurityException) {
            null
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun postSummary(context: Context, nm: NotificationManager, count: Int) {
        val builder = notificationBuilder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_call)
            .setContentTitle(context.getString(R.string.notification_blocked_calls_title))
            .setContentText(context.getString(R.string.notification_blocked_calls_count, count))
            .setContentIntent(openDialerPendingIntent(context, 2000))
            .setDeleteIntent(deleteIntent(context, -1))
            .setCategory(Notification.CATEGORY_CALL)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setGroup(GROUP_KEY)
            .setGroupSummary(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setPriority(Notification.PRIORITY_LOW)
            .setSound(null)
        nm.notify(SUMMARY_TAG, NOTIFICATION_ID, builder.build())
    }

    private fun postChild(
        context: Context,
        nm: NotificationManager,
        call: BlockedCall,
        tag: String
    ) {
        val caller = callerLabel(context, call.name, call.number)
        val reason = blockReasonLabel(context, call.blockReason)
        val number = call.number.trim()
        val text = if (call.name?.isNotBlank() == true && number.isNotEmpty()) {
            "$number · $reason"
        } else {
            reason
        }
        val builder = notificationBuilder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_call)
            .setContentTitle(context.getString(R.string.notification_blocked_call_title, caller))
            .setContentText(text)
            .setContentIntent(openDialerPendingIntent(context, (200000 + call.id).toInt()))
            .setDeleteIntent(deleteIntent(context, call.id))
            .setCategory(Notification.CATEGORY_CALL)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setGroup(GROUP_KEY)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .setWhen(call.date)
            .setPriority(Notification.PRIORITY_LOW)
            .setSound(null)
        nm.notify(tag, NOTIFICATION_ID, builder.build())
    }

    private fun notificationBuilder(context: Context, channelId: String): Notification.Builder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

    private fun blockReasonLabel(context: Context, reason: Int): String = when (reason) {
        1 -> context.getString(R.string.notification_blocked_reason_number)
        2 -> context.getString(R.string.notification_blocked_reason_screening)
        3 -> context.getString(R.string.notification_blocked_reason_system)
        else -> context.getString(R.string.notification_blocked_reason_generic)
    }

    /** Install/update timestamp used to ignore blocked history from before this feature. */
    private fun appUpdatedAt(context: Context): Long = try {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        info.lastUpdateTime.takeIf { it > 0 } ?: info.firstInstallTime
    } catch (_: Exception) {
        0L
    }

    /**
     * First-seen watermark. Initialized to the install/update time the first time this
     * feature runs, then persisted so later refreshes and app updates keep unread blocked
     * calls from the version that introduced them.
     */
    private fun blockedSince(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getLong(KEY_SINCE, 0L)
        if (existing > 0L) return existing
        val initial = appUpdatedAt(context).takeIf { it > 0L } ?: System.currentTimeMillis()
        prefs.edit().putLong(KEY_SINCE, initial).apply()
        return initial
    }

    private fun openDialerPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val launch = (
            context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setPackage(context.packageName)
            ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            launch,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun deleteIntent(context: Context, callId: Long): PendingIntent {
        val intent = Intent(context, MissedCallDismissReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_CALL_ID, callId)
        }
        return PendingIntent.getBroadcast(
            context,
            if (callId < 0) 2001 else callId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun callerLabel(context: Context, name: String?, number: String): String =
        name?.trim()?.takeIf(String::isNotEmpty)
            ?: number.trim().takeIf(String::isNotEmpty)
            ?: context.getString(R.string.anonymous)

    private fun childTag(callId: Long): String = "$CHILD_TAG_PREFIX$callId"

    private fun cancel(nm: NotificationManager, tag: String?, id: Int) {
        if (tag == null) nm.cancel(id) else nm.cancel(tag, id)
    }

    private fun markBlockedCallRead(context: Context, callId: Long) {
        updateRead(context, "${Calls._ID} = ?", arrayOf(callId.toString()))
    }

    private fun markAllBlockedCallsRead(context: Context) {
        updateRead(
            context,
            "${Calls.NEW} = 1 AND (" +
                "${Calls.TYPE} = ? OR (${Calls.BLOCK_REASON} IS NOT NULL AND ${Calls.BLOCK_REASON} != 0))",
            arrayOf(Calls.BLOCKED_TYPE.toString())
        )
    }

    private fun updateRead(context: Context, where: String, args: Array<String>) {
        try {
            val values = ContentValues().apply {
                put(Calls.NEW, 0)
                put(Calls.IS_READ, 1)
            }
            context.contentResolver.update(Calls.CONTENT_URI, values, where, args)
        } catch (_: SecurityException) {
            // Call-log write permission can be revoked outside the dialer role.
        } catch (_: RuntimeException) {
        }
    }
}
