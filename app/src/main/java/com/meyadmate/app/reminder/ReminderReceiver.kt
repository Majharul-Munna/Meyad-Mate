package com.meyadmate.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.meyadmate.app.R
import com.meyadmate.app.data.AppDatabase
import com.meyadmate.app.data.ItemType
import com.meyadmate.app.data.Prefs
import com.meyadmate.app.util.daysLeft
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val itemId = intent.getLongExtra(NotificationHelper.EXTRA_ITEM_ID, -1)
        val days = intent.getIntExtra(ReminderScheduler.EXTRA_DAYS, -1)
        if (itemId < 0 || days < 0) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { handle(context.applicationContext, itemId, days) } finally { pending.finish() }
        }
    }

    private suspend fun handle(context: Context, itemId: Long, days: Int) {
        val db = AppDatabase.get(context)
        val item = db.itemDao().get(itemId) ?: return                    // item still exists?
        if (item.isDeleted) return                                        // still active?
        val reminder = db.reminderDao().find(itemId, days) ?: return
        if (!reminder.enabled || reminder.lastFiredAt != null) return     // enabled, not already delivered?
        if (!Prefs(context).notificationsEnabled) return
        val left = daysLeft(item.targetDate)
        if (left < 0) return                                              // target date not in the past?

        val res = context.resources
        val expiry = item.type == ItemType.EXPIRY
        val title = res.getString(if (expiry) R.string.notif_title_expiry else R.string.notif_title_warranty)
        val body = if (left == 0) {
            res.getString(if (expiry) R.string.notif_body_expiry_today else R.string.notif_body_warranty_today, item.name)
        } else {
            res.getQuantityString(
                if (expiry) R.plurals.notif_body_expiry else R.plurals.notif_body_warranty, left, item.name, left,
            )
        }
        NotificationHelper.show(context, reminder.notificationId, item.id, title, body)
        db.reminderDao().update(reminder.copy(lastFiredAt = System.currentTimeMillis()))
    }
}
