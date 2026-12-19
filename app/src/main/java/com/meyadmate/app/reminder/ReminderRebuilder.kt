package com.meyadmate.app.reminder

import android.content.Context
import com.meyadmate.app.data.AppDatabase

object ReminderRebuilder {
    /** Re-schedules every reminder from the database (boot, time change, app update, app start). */
    suspend fun rebuildAll(context: Context) {
        val db = AppDatabase.get(context)
        db.itemDao().getAllActive().forEach { item ->
            db.reminderDao().forItem(item.id).forEach { r ->
                val at = ReminderScheduler.schedule(context, item, r)
                if (at != r.scheduledAt) db.reminderDao().update(r.copy(scheduledAt = at))
            }
        }
    }
}
