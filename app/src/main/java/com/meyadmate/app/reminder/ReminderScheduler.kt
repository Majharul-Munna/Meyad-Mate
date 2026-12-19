package com.meyadmate.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.meyadmate.app.data.Item
import com.meyadmate.app.data.Reminder
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    const val ACTION = "com.meyadmate.app.REMINDER"
    const val EXTRA_DAYS = "days"

    /** Deterministic ID per item + interval, so re-scheduling replaces instead of duplicating. */
    fun notificationId(itemId: Long, daysBefore: Int): Int = (itemId * 1000 + daysBefore).toInt()

    private fun pending(context: Context, itemId: Long, days: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION)
            .putExtra(NotificationHelper.EXTRA_ITEM_ID, itemId)
            .putExtra(EXTRA_DAYS, days)
        return PendingIntent.getBroadcast(
            context, notificationId(itemId, days), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    /** 9:00 AM local time, in the device's current time zone. */
    fun triggerMillis(targetEpochDay: Long, daysBefore: Int, time: LocalTime = LocalTime.of(9, 0)): Long =
        LocalDate.ofEpochDay(targetEpochDay - daysBefore).atTime(time)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    /** Returns the scheduled instant, or null when disabled or already in the past. */
    fun schedule(context: Context, item: Item, reminder: Reminder): Long? {
        cancel(context, item.id, reminder.daysBefore)
        if (!reminder.enabled) return null
        val at = triggerMillis(item.targetDate, reminder.daysBefore)
        if (at <= System.currentTimeMillis()) return null
        // Inexact alarm: no exact-alarm permission needed, as the spec recommends.
        context.getSystemService(AlarmManager::class.java)
            .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(context, item.id, reminder.daysBefore))
        return at
    }

    fun cancel(context: Context, itemId: Long, daysBefore: Int) {
        context.getSystemService(AlarmManager::class.java).cancel(pending(context, itemId, daysBefore))
    }
}
