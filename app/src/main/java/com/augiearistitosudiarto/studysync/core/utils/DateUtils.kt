package com.augiearistitosudiarto.studysync.core.utils

import com.google.firebase.Timestamp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val displayDateFormatter = DateTimeFormatter
    .ofPattern("d MMM yyyy", Locale("id", "ID"))
    .withZone(ZoneId.systemDefault())

fun Timestamp.toRelativeString(): String {
    val now = System.currentTimeMillis()
    val then = toDate().time
    val diffDays = TimeUnit.MILLISECONDS.toDays(now - then)

    return when {
        diffDays <= 0 -> "Hari ini"
        diffDays == 1L -> "Kemarin"
        diffDays < 7 -> "$diffDays hari lalu"
        diffDays < 30 -> "${diffDays / 7} minggu lalu"
        else -> toDisplayDate()
    }
}

fun Timestamp.toDisplayDate(): String =
    displayDateFormatter.format(Instant.ofEpochMilli(toDate().time))

fun Timestamp.isOverdue(): Boolean {
    val deadlineEnd = Calendar.getInstance().apply {
        time = toDate()
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
    }.timeInMillis
    return deadlineEnd < System.currentTimeMillis()
}

fun Date.toDisplayDate(): String =
    displayDateFormatter.format(Instant.ofEpochMilli(time))
