package com.nlevel.studentplanner.features.reminders

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

internal fun nextClassOccurrenceDate(
    weekday: Int,
    startTime: String,
    now: LocalDateTime
): LocalDate {
    require(weekday in 1..7)
    val today = now.toLocalDate()
    val daysUntilClass = (weekday - today.dayOfWeek.value + 7) % 7
    val classTime = LocalTime.parse(startTime)
    val date = today.plusDays(daysUntilClass.toLong())
    return if (
        date == today &&
        !classTime.isAfter(now.toLocalTime())
    ) {
        date.plusWeeks(1)
    } else {
        date
    }
}
