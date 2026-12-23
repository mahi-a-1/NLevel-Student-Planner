package com.nlevel.studentplanner.features.calendar

import java.time.DayOfWeek
import java.time.LocalDate

internal fun monthGridDates(month: LocalDate): List<LocalDate> {
    val firstDay = month.withDayOfMonth(1)
    val gridStart = firstDay.with(
        java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
    )
    return (0 until 42).map { gridStart.plusDays(it.toLong()) }
}
