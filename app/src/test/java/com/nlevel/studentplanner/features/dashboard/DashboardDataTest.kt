package com.nlevel.studentplanner.features.dashboard

import com.nlevel.studentplanner.core.database.TaskEntity
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardDataTest {
    private val today = LocalDate.of(2026, 12, 16)

    @Test
    fun summaryCountsTodayAndCalculatesDailyAndWeeklyProgress() {
        val tasks = listOf(
            task("today-done", today, isCompleted = true),
            task("today-pending", today),
            task("week-done", today.minusDays(1), isCompleted = true),
            task("next-week", today.plusDays(6))
        )

        assertEquals(
            DashboardTaskSummary(
                todayTotal = 2,
                todayCompleted = 1,
                todayPending = 1,
                dailyCompletionPercentage = 50,
                weeklyTotal = 3,
                weeklyCompleted = 2,
                weeklyProgressPercentage = 66
            ),
            calculateDashboardTaskSummary(tasks, today)
        )
    }

    @Test
    fun emptySummaryHasZeroPercentages() {
        val summary = calculateDashboardTaskSummary(emptyList(), today)

        assertEquals(0, summary.todayTotal)
        assertEquals(0, summary.todayPending)
        assertEquals(0, summary.dailyCompletionPercentage)
        assertEquals(0, summary.weeklyProgressPercentage)
    }

    @Test
    fun upcomingTasksExcludesCompletedAndPastTasksAndSortsByDueDate() {
        val tasks = listOf(
            task("tomorrow", today.plusDays(1)),
            task("past", today.minusDays(1)),
            task("today", today),
            task("completed", today, isCompleted = true)
        )

        assertEquals(
            listOf("today", "tomorrow"),
            upcomingPendingTasks(tasks, today).map { it.id }
        )
    }

    private fun task(
        id: String,
        date: LocalDate,
        isCompleted: Boolean = false
    ) = TaskEntity(
        id = id,
        userId = "user",
        title = id,
        description = "",
        date = date.toString(),
        createdAt = 0L,
        updatedAt = 0L,
        isCompleted = isCompleted
    )
}
