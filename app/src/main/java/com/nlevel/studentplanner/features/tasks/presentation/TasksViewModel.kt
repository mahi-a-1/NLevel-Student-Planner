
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
}
