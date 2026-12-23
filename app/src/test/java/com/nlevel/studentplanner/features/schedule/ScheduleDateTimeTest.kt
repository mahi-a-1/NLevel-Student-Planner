package com.nlevel.studentplanner.features.schedule

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleDateTimeTest {
    @Test
    fun overlappingIntervalsAreDetectedButAdjacentClassesAreAllowed() {
        assertTrue(hasTimeOverlap("09:00", "10:00", "09:30", "10:30"))
        assertFalse(hasTimeOverlap("09:00", "10:00", "10:00", "11:00"))
    }

    @Test
    fun onlyForwardValidTimeRangesAreAccepted() {
        assertTrue(isValidTimeRange("09:00", "10:00"))
        assertFalse(isValidTimeRange("10:00", "10:00"))
        assertFalse(isValidTimeRange("11:00", "10:00"))
        assertFalse(isValidTimeRange("invalid", "10:00"))
    }
}
