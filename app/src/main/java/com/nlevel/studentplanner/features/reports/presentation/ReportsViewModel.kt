package com.nlevel.studentplanner.features.reports.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlevel.studentplanner.core.database.TaskEntity
import com.nlevel.studentplanner.features.tasks.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate

enum class ReportPeriod {
    WEEKLY,
    MONTHLY,
    YEARLY
}

data class CategoryReport(
    val categoryName: String,
    val totalTasks: Int,
    val completedTasks: Int,
    val completionPercentage: Int
)

data class ReportsUiState(
    val period: ReportPeriod = ReportPeriod.WEEKLY,
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val overdueTasks: Int = 0,
    val completionPercentage: Int = 0,
    val categoryReports: List<CategoryReport> = emptyList(),
    val periodTasks: List<TaskEntity> = emptyList(),
    val isLoading: Boolean = false
)

class ReportsViewModel(
    taskRepository: TaskRepository
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(ReportPeriod.WEEKLY)

    val uiState: StateFlow<ReportsUiState> = combine(
        taskRepository.observeTasks(),
        _selectedPeriod
    ) { allTasks, period ->
        calculateReport(allTasks, period)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportsUiState(isLoading = true)
    )

    fun selectPeriod(period: ReportPeriod) {
        _selectedPeriod.value = period
    }

    private fun calculateReport(allTasks: List<TaskEntity>, period: ReportPeriod): ReportsUiState {
        val today = LocalDate.now()

        val periodTasks = allTasks.filter { task ->
            val taskDate = runCatching { LocalDate.parse(task.date) }.getOrDefault(today)
            when (period) {
                ReportPeriod.WEEKLY -> {
                    val startOfWeek = today.with(DayOfWeek.MONDAY)
                    val endOfWeek = today.with(DayOfWeek.SUNDAY)
                    !taskDate.isBefore(startOfWeek) && !taskDate.isAfter(endOfWeek)
                }
                ReportPeriod.MONTHLY -> {
                    taskDate.year == today.year && taskDate.month == today.month
                }
                ReportPeriod.YEARLY -> {
                    taskDate.year == today.year
                }
            }
        }

        val total = periodTasks.size
        val completed = periodTasks.count { it.isCompleted }
        val overdue = periodTasks.count { !it.isCompleted && runCatching { LocalDate.parse(it.date) }.getOrDefault(today).isBefore(today) }
        val pending = periodTasks.count { !it.isCompleted && !runCatching { LocalDate.parse(it.date) }.getOrDefault(today).isBefore(today) }

        val percentage = if (total > 0) ((completed.toDouble() / total) * 100).toInt() else 0

        val categoryGroups = periodTasks.groupBy { it.category.ifBlank { "Uncategorized" } }
        val categoryReports = categoryGroups.map { (cat, tasks) ->
            val catTotal = tasks.size
            val catCompleted = tasks.count { it.isCompleted }
            val catPct = if (catTotal > 0) ((catCompleted.toDouble() / catTotal) * 100).toInt() else 0
            CategoryReport(
                categoryName = cat,
                totalTasks = catTotal,
                completedTasks = catCompleted,
                completionPercentage = catPct
            )
        }.sortedByDescending { it.totalTasks }

        return ReportsUiState(
            period = period,
            totalTasks = total,
            completedTasks = completed,
            pendingTasks = pending,
            overdueTasks = overdue,
            completionPercentage = percentage,
            categoryReports = categoryReports,
            periodTasks = periodTasks,
            isLoading = false
        )
    }
}
