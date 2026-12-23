package com.nlevel.studentplanner.features.tasks

import com.nlevel.studentplanner.core.database.TaskEntity
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskFiltersTest {
    private val today = LocalDate.of(2026, 12, 16)

    @Test
    fun categoryAndStatusFiltersUseTheSelectedDate() {
        val tasks = listOf(
            task("study-pending", today, category = "Study"),
            task("family-pending", today, category = "Family"),
            task("study-completed", today, category = "Study", isCompleted = true),
            task("study-other-date", today.plusDays(1), category = "Study")
        )

        assertEquals(
            listOf("study-pending"),
            filterTasks(
                tasks,
                today,
                TaskStatusFilter.PENDING,
                "Study",
                today
            ).map { it.id }
        )
        assertEquals(
            listOf("study-completed"),
            filterTasks(
                tasks,
                today,
                TaskStatusFilter.COMPLETED,
                "Study",
                today
            ).map { it.id }
        )
    }

    @Test
    fun overdueFilterIncludesPastPendingTasksAcrossDatesOnly() {
        val tasks = listOf(
            task("overdue", today.minusDays(8)),
            task("today", today),
            task("completed-overdue", today.minusDays(1), isCompleted = true)
        )

        assertEquals(
            listOf("overdue"),
            filterTasks(
                tasks,
                today,
                TaskStatusFilter.OVERDUE,
                "All",
                today
            ).map { it.id }
        )
    }

    private fun task(
        id: String,
        date: LocalDate,
        category: String = "Study",
        isCompleted: Boolean = false
    ) = TaskEntity(
        id = id,
        userId = "user",
        title = id,
        description = "",
        category = category,
        date = date.toString(),
        createdAt = 0L,
        updatedAt = 0L,
        isCompleted = isCompleted
    )
}
