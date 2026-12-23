package com.nlevel.studentplanner.features.dashboard

import com.nlevel.studentplanner.core.database.TaskEntity
import java.time.DayOfWeek
import java.time.LocalDate

internal data class DashboardTaskSummary(
    val todayTotal: Int,
    val todayCompleted: Int,
    val todayPending: Int,
    val dailyCompletionPercentage: Int,
    val weeklyTotal: Int,
    val weeklyCompleted: Int,
    val weeklyProgressPercentage: Int
)

internal fun calculateDashboardTaskSummary(
    tasks: List<TaskEntity>,
    today: LocalDate
): DashboardTaskSummary {
    val todayTasks = tasks.filter { it.date == today.toString() }
    val weekStart = today.with(DayOfWeek.MONDAY)
    val nextWeekStart = weekStart.plusWeeks(1)
    val weeklyTasks = tasks.filter {
        it.date >= weekStart.toString() && it.date < nextWeekStart.toString()
    }

    val todayCompleted = todayTasks.count { it.isCompleted }
    val weeklyCompleted = weeklyTasks.count { it.isCompleted }

    return DashboardTaskSummary(
        todayTotal = todayTasks.size,
        todayCompleted = todayCompleted,
        todayPending = todayTasks.size - todayCompleted,
        dailyCompletionPercentage = percentage(todayCompleted, todayTasks.size),
        weeklyTotal = weeklyTasks.size,
        weeklyCompleted = weeklyCompleted,
        weeklyProgressPercentage = percentage(weeklyCompleted, weeklyTasks.size)
    )
}

internal fun upcomingPendingTasks(
    tasks: List<TaskEntity>,
    today: LocalDate,
    limit: Int = 3
): List<TaskEntity> =
    tasks.asSequence()
        .filter { !it.isCompleted && it.date >= today.toString() }
        .sortedWith(compareBy<TaskEntity> { it.date }.thenBy { it.startTime })
        .take(limit)
        .toList()

private fun percentage(completed: Int, total: Int): Int =
    if (total == 0) 0 else completed * 100 / total
