package com.nlevel.studentplanner.features.study_planner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nlevel.studentplanner.core.database.StudySessionEntity
import com.nlevel.studentplanner.features.study_planner.data.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyViewModel(
    private val repository: StudyRepository
) : ViewModel() {
    val sessions: StateFlow<List<StudySessionEntity>> =
        repository.observeSessions().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun saveSession(
        sessionId: String?,
        subject: String,
        date: String,
        startTime: String,
        durationMinutes: Int,
        goal: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.saveSession(
                    sessionId,
                    subject,
                    date,
                    startTime,
                    durationMinutes,
                    goal
                )
            )
        }
    }

    fun setCompleted(
        sessionId: String,
        isCompleted: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.setCompleted(sessionId, isCompleted))
        }
    }

    fun deleteSession(sessionId: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.deleteSession(sessionId))
        }
    }
}

class StudyViewModelFactory(
    private val repository: StudyRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudyViewModel::class.java)) {
            return StudyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
