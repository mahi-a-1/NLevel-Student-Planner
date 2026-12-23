package com.nlevel.studentplanner.features.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nlevel.studentplanner.core.database.AcademicEventEntity
import com.nlevel.studentplanner.core.database.CourseEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScheduleViewModel(
    private val repository: ScheduleRepository
) : ViewModel() {
    val courses: StateFlow<List<CourseEntity>> =
        repository.observeCourses().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val events: StateFlow<List<AcademicEventEntity>> =
        repository.observeEvents().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun saveCourse(
        courseId: String?,
        name: String,
        weekday: Int,
        startTime: String,
        endTime: String,
        classroom: String,
        lecturer: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.saveCourse(
                    courseId,
                    name,
                    weekday,
                    startTime,
                    endTime,
                    classroom,
                    lecturer
                )
            )
        }
    }

    fun deleteCourse(courseId: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.deleteCourse(courseId))
        }
    }

    fun saveEvent(
        eventId: String?,
        title: String,
        description: String,
        date: String,
        startTime: String,
        endTime: String,
        location: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.saveEvent(
                    eventId,
                    title,
                    description,
                    date,
                    startTime,
                    endTime,
                    location
                )
            )
        }
    }

    fun deleteEvent(eventId: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.deleteEvent(eventId))
        }
    }
}

class ScheduleViewModelFactory(
    private val repository: ScheduleRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScheduleViewModel::class.java)) {
            return ScheduleViewModel(repository) as T
        }
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
