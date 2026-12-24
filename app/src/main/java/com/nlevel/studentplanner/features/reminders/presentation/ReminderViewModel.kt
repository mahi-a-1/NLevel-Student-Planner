package com.nlevel.studentplanner.features.reminders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nlevel.studentplanner.core.database.ReminderEntity
import com.nlevel.studentplanner.features.reminders.data.ReminderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(
    private val repository: ReminderRepository
) : ViewModel() {
    init {
        syncAutomaticReminders()
    }

    val reminders: StateFlow<List<ReminderEntity>> =
        repository.observeReminders().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun syncAutomaticReminders() {
        viewModelScope.launch {
            repository.syncAutomaticReminders()
        }
    }

    fun markAsRead(reminderId: String, isRead: Boolean = true, onResult: ((Result<Unit>) -> Unit)? = null) {
        viewModelScope.launch {
            val res = repository.markAsRead(reminderId, isRead)
            onResult?.invoke(res)
        }
    }

    fun markAllAsRead(onResult: ((Result<Unit>) -> Unit)? = null) {
        viewModelScope.launch {
            val res = repository.markAllAsRead()
            onResult?.invoke(res)
        }
    }

    fun saveReminder(
        reminderId: String?,
        targetType: String,
        targetId: String,
        targetTitle: String,
        title: String,
        message: String,
        triggerAtMillis: Long,
        isEnabled: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.saveReminder(
                    reminderId,
                    targetType,
                    targetId,
                    targetTitle,
                    title,
                    message,
                    triggerAtMillis,
                    isEnabled
                )
            )
        }
    }

    fun setEnabled(
        reminderId: String,
        isEnabled: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.setEnabled(reminderId, isEnabled))
        }
    }

    fun deleteReminder(reminderId: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.deleteReminder(reminderId))
        }
    }
}

class ReminderViewModelFactory(
    private val repository: ReminderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReminderViewModel::class.java)) {
            return ReminderViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
