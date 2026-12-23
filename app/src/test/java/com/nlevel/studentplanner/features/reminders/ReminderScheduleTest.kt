package com.nlevel.studentplanner.features.reminders

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderScheduleTest {
    @Test
    fun classReminderUsesTodayWhenUpcomingOrNextWeekWhenAlreadyPassed() {
        val today = LocalDate.of(2026, 12, 16)

        assertEquals(
            today,
            nextClassOccurrenceDate(
                weekday = today.dayOfWeek.value,
                startTime = "15:00",
                now = LocalDateTime.of(today, LocalTime.of(14, 0))
            )
        )
        assertEquals(
            today.plusWeeks(1),
            nextClassOccurrenceDate(
                weekday = today.dayOfWeek.value,
                startTime = "13:00",
                now = LocalDateTime.of(today, LocalTime.of(14, 0))
            )
        )
    }
}
