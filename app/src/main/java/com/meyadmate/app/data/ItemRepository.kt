package com.meyadmate.app.data

import android.content.Context
import androidx.room.withTransaction
import com.meyadmate.app.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class ItemRepository(private val context: Context) {
    private val db = AppDatabase.get(context)
    private val items = db.itemDao()
    private val reminders = db.reminderDao()

    val allItems: Flow<List<Item>> = items.observeAll()
    fun observeItem(id: Long): Flow<Item?> = items.observe(id)
    fun observeReminders(id: Long): Flow<List<Reminder>> = reminders.observeForItem(id)
    suspend fun get(id: Long): Item? = items.get(id)
    suspend fun remindersFor(id: Long): List<Reminder> = reminders.forItem(id)

    /** Saves the item and rebuilds its reminders in one transaction, then (re)schedules alarms. */
    suspend fun save(item: Item, days: Set<Int>): Long {
        val now = System.currentTimeMillis()
        var oldDays = emptyList<Int>()
        val id = db.withTransaction {
            val saved = if (item.id == 0L) {
                items.insert(item.copy(createdAt = now, updatedAt = now))
            } else {
                items.update(item.copy(updatedAt = now)); item.id
            }
            oldDays = reminders.forItem(saved).map { it.daysBefore }
            reminders.deleteForItem(saved)
            reminders.insertAll(days.map {
                Reminder(itemId = saved, daysBefore = it, notificationId = ReminderScheduler.notificationId(saved, it))
            })
            saved
        }
        oldDays.forEach { ReminderScheduler.cancel(context, id, it) }
        val stored = items.get(id) ?: return id
        reminders.forItem(id).forEach { r ->
            reminders.update(r.copy(scheduledAt = ReminderScheduler.schedule(context, stored, r)))
        }
        return id
    }

    suspend fun delete(id: Long) {
        reminders.forItem(id).forEach { ReminderScheduler.cancel(context, id, it.daysBefore) }
        items.delete(id) // reminders and photo rows are removed by ON DELETE CASCADE
    }
}
