package com.nlevel.studentplanner.features.tasks

import com.nlevel.studentplanner.core.database.TaskEntity
import java.time.LocalDate

internal enum class TaskStatusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    OVERDUE("Overdue")
}

internal fun filterTasks(
    tasks: List<TaskEntity>,
    selectedDate: LocalDate,
    status: TaskStatusFilter,
    category: String,
    today: LocalDate
): List<TaskEntity> {
    val selectedDateString = selectedDate.toString()
    val todayString = today.toString()
    val statusFilteredTasks = when (status) {
        TaskStatusFilter.ALL ->
            tasks.filter { it.date == selectedDateString }
        TaskStatusFilter.PENDING ->
            tasks.filter { it.date == selectedDateString && !it.isCompleted }
        TaskStatusFilter.COMPLETED ->
            tasks.filter { it.date == selectedDateString && it.isCompleted }
        TaskStatusFilter.OVERDUE ->
            tasks.filter { it.date < todayString && !it.isCompleted }
    }

    return statusFilteredTasks
        .filter { category == "All" || it.category == category }
        .sortedWith(compareBy<TaskEntity> { it.date }.thenBy { it.startTime })
}
