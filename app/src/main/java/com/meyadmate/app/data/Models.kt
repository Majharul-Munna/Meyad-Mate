package com.meyadmate.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object ItemType {
    const val EXPIRY = "EXPIRY"
    const val WARRANTY = "WARRANTY"
}

/** Dates are stored as epoch-days (LocalDate.toEpochDay) so time zones can never shift them. */
@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val category: String,
    @ColumnInfo(name = "target_date") val targetDate: Long,
    @ColumnInfo(name = "purchase_date") val purchaseDate: Long? = null,
    val price: Double? = null,
    val notes: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
)

/** Table is ready for phase 3 (photo support); no UI uses it yet. */
@Entity(
    tableName = "item_photos",
    foreignKeys = [ForeignKey(Item::class, ["id"], ["item_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("item_id")],
)
data class ItemPhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "item_id") val itemId: Long,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "photo_type") val photoType: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "reminders",
    foreignKeys = [ForeignKey(Item::class, ["id"], ["item_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("item_id")],
)
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "item_id") val itemId: Long,
    @ColumnInfo(name = "days_before") val daysBefore: Int,
    @ColumnInfo(name = "reminder_time") val reminderTime: String = "09:00",
    val enabled: Boolean = true,
    @ColumnInfo(name = "scheduled_at") val scheduledAt: Long? = null,
    @ColumnInfo(name = "notification_id") val notificationId: Int,
    /** Delivery marker that prevents duplicate notifications. */
    @ColumnInfo(name = "last_fired_at") val lastFiredAt: Long? = null,
)
