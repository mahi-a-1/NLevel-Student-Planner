package com.nlevel.studentplanner.features.schedule

import java.time.LocalTime
import java.time.format.DateTimeParseException
import java.util.Locale

internal fun formatScheduleTime(hour: Int, minute: Int): String =
    String.format(Locale.ROOT, "%02d:%02d", hour, minute)

internal fun hasTimeOverlap(
    firstStart: String,
    firstEnd: String,
    secondStart: String,
    secondEnd: String
): Boolean {
    val firstStartTime = LocalTime.parse(firstStart)
    val firstEndTime = LocalTime.parse(firstEnd)
    val secondStartTime = LocalTime.parse(secondStart)
    val secondEndTime = LocalTime.parse(secondEnd)
    return firstStartTime < secondEndTime && secondStartTime < firstEndTime
}

internal fun isValidTimeRange(startTime: String, endTime: String): Boolean =
    try {
        LocalTime.parse(startTime).isBefore(LocalTime.parse(endTime))
    } catch (_: DateTimeParseException) {
        false
    }
