package com.meyadmate.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE is_deleted = 0 ORDER BY target_date ASC")
    fun observeAll(): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun observe(id: Long): Flow<Item?>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun get(id: Long): Item?

    @Query("SELECT * FROM items WHERE is_deleted = 0")
    suspend fun getAllActive(): List<Item>

    @Insert suspend fun insert(item: Item): Long
    @Update suspend fun update(item: Item)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE item_id = :itemId ORDER BY days_before DESC")
    suspend fun forItem(itemId: Long): List<Reminder>

    @Query("SELECT * FROM reminders WHERE item_id = :itemId ORDER BY days_before DESC")
    fun observeForItem(itemId: Long): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE item_id = :itemId AND days_before = :days LIMIT 1")
    suspend fun find(itemId: Long, days: Int): Reminder?

    @Insert suspend fun insertAll(list: List<Reminder>)
    @Update suspend fun update(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE item_id = :itemId")
    suspend fun deleteForItem(itemId: Long)
}
