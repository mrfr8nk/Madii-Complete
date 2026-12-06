package com.madii.app.ui.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Int.compact(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000f).replace(".0", "")
    this >= 1_000 -> "%.1fK".format(this / 1_000f).replace(".0", "")
    else -> toString()
}

private val dayFormat = DateTimeFormatter.ofPattern("MMM d")
private val yearFormat = DateTimeFormatter.ofPattern("MMM d, yyyy")

fun relativeTime(millis: Long, now: Long = System.currentTimeMillis()): String {
    val s = ((now - millis) / 1000).coerceAtLeast(0)
    return when {
        s < 60 -> "now"
        s < 3_600 -> "${s / 60}m"
        s < 86_400 -> "${s / 3_600}h"
        s < 7 * 86_400 -> "${s / 86_400}d"
        else -> {
            val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
            val sameYear = date.year == Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).year
            date.format(if (sameYear) dayFormat else yearFormat)
        }
    }
}
