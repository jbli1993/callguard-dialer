package dev.alenajam.opendialer.feature.inCall.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Receives delete intents from the missed-call and blocked-call notification stacks. */
class MissedCallDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            MissedCallNotifications.ACTION_DISMISS -> MissedCallNotifications.dismiss(
                context,
                intent.getLongExtra(MissedCallNotifications.EXTRA_CALL_ID, -1)
            )
            BlockedCallNotifications.ACTION_DISMISS -> BlockedCallNotifications.dismiss(
                context,
                intent.getLongExtra(BlockedCallNotifications.EXTRA_CALL_ID, -1)
            )
        }
    }
}
