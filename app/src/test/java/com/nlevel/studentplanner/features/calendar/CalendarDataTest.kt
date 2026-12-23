package com.nlevel.studentplanner.features.calendar

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarDataTest {
    @Test
    fun monthGridContainsSixCompleteWeeksIncludingMonthBoundaries() {
        val dates = monthGridDates(LocalDate.of(2028, 2, 15))

        assertEquals(42, dates.size)
        assertEquals(LocalDate.of(2028, 1, 31), dates.first())
        assertEquals(LocalDate.of(2028, 3, 12), dates.last())
        assertTrue(dates.contains(LocalDate.of(2028, 2, 29)))
    }
}
