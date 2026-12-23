package com.nlevel.studentplanner.features.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlevel.studentplanner.core.database.TaskEntity
import com.nlevel.studentplanner.features.tasks.data.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TasksViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    val tasks: StateFlow<List<TaskEntity>> =
        repository.observeTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Add a new task.
    fun addTask(
        title: String,
        description: String,
        category: String = "Study",
        date: String = LocalDate.now().toString(),
        startTime: String = "",
        endTime: String = "",
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.addTask(
                title = title,
                description = description,
                category = category,
                date = date,
                startTime = startTime,
                endTime = endTime
            )

            onResult(result)
        }
    }

    // Edit an existing task.
    fun editTask(
        taskId: String,
        title: String,
        description: String,
        category: String,
        date: String,
        startTime: String,
        endTime: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.editTask(
                taskId = taskId,
                title = title,
                description = description,
                category = category,
                date = date,
                startTime = startTime,
                endTime = endTime
            )

            onResult(result)
        }
    }

    // Delete an existing task.
    fun deleteTask(
        taskId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.deleteTask(taskId)

            onResult(result)
        }
    }

    fun setTaskCompletion(
        taskId: String,
        isCompleted: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.setTaskCompletion(taskId, isCompleted)
            onResult(result)
        }
    }

    // Toggle completion status of a task.
    fun toggleTaskCompleted(
        taskId: String,
        isCompleted: Boolean,
        onResult: ((Result<Unit>) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val result = repository.setTaskCompletion(taskId, isCompleted)
            onResult?.invoke(result)
        }
    }
}
