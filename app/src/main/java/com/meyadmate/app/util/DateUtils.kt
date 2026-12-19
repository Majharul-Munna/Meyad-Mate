package com.meyadmate.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ItemStatus { SAFE, EXPIRING_SOON, EXPIRED }

const val SOON_DAYS = 30

fun todayEpoch(): Long = LocalDate.now().toEpochDay()

fun daysLeft(target: Long, today: Long = todayEpoch()): Int = (target - today).toInt()

fun statusOf(target: Long): ItemStatus {
    val d = daysLeft(target)
    return when {
        d < 0 -> ItemStatus.EXPIRED
        d <= SOON_DAYS -> ItemStatus.EXPIRING_SOON
        else -> ItemStatus.SAFE
    }
}

fun formatDate(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
