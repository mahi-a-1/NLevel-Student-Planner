package com.nlevel.studentplanner.features.reminders.data

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.core.database.ReminderDao
import com.nlevel.studentplanner.core.database.ReminderEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.TimeUnit

class ReminderRepository(
    context: Context,
    private val reminderDao: ReminderDao,
    private val firebaseAuth: FirebaseAuth
) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun observeReminders(): Flow<List<ReminderEntity>> {
        val userId = firebaseAuth.currentUser?.uid ?: return flowOf(emptyList())
        return reminderDao.observeReminders(userId)
    }

    suspend fun saveReminder(
        reminderId: String?,
        targetType: String,
        targetId: String,
        targetTitle: String,
        title: String,
        message: String,
        triggerAtMillis: Long,
        isEnabled: Boolean
    ): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage reminders.")
            )
        if (targetId.isBlank() || targetTitle.isBlank()) {
            return Result.failure(
                IllegalArgumentException("Select a task, class, or study session.")
            )
        }
        if (targetType !in setOf("TASK", "CLASS", "STUDY")) {
            return Result.failure(IllegalArgumentException("Select a valid reminder type."))
        }
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Reminder title is required."))
        }
        if (isEnabled && triggerAtMillis <= System.currentTimeMillis()) {
            return Result.failure(
                IllegalArgumentException("Choose a reminder time in the future.")
            )
        }

        return try {
            val existing = reminderId?.let {
                reminderDao.getReminder(it, userId)
                    ?: return Result.failure(
                        NoSuchElementException("Reminder not found.")
                    )
            }
            val now = System.currentTimeMillis()
            val reminder = ReminderEntity(
                id = reminderId ?: UUID.randomUUID().toString(),
                userId = userId,
                targetType = targetType,
                targetId = targetId,
                targetTitle = targetTitle,
                title = title.trim(),
                message = message.trim(),
                triggerAtMillis = triggerAtMillis,
                isEnabled = isEnabled,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
            reminderDao.insertReminder(reminder)
            try {
                if (isEnabled) {
                    schedule(reminder)
                } else {
                    cancel(reminder.id)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                try {
                    if (reminderDao.updateReminder(reminder.copy(isEnabled = false)) == 0) {
                        throw IllegalStateException("Could not disable the failed reminder.")
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (rollbackException: Exception) {
                    exception.addSuppressed(rollbackException)
                }
                try {
                    cancel(reminder.id)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (cancelException: Exception) {
                    exception.addSuppressed(cancelException)
                }
                return Result.failure(exception)
            }
            Result.success(Unit)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun setEnabled(reminderId: String, isEnabled: Boolean): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage reminders.")
            )

        return try {
            val reminder = reminderDao.getReminder(reminderId, userId)
                ?: return Result.failure(
                    NoSuchElementException("Reminder not found.")
                )
            if (isEnabled && reminder.triggerAtMillis <= System.currentTimeMillis()) {
                return Result.failure(
                    IllegalArgumentException("This reminder time has passed.")
                )
            }
            val updated = reminder.copy(
                isEnabled = isEnabled,
                updatedAt = System.currentTimeMillis()
            )
            if (reminderDao.updateReminder(updated) == 0) {
                return Result.failure(
                    NoSuchElementException("Reminder could not be updated.")
                )
            }
            try {
                if (isEnabled) schedule(updated) else cancel(reminderId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                try {
                    if (reminderDao.updateReminder(reminder) == 0) {
                        throw IllegalStateException("Could not restore the reminder.")
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (rollbackException: Exception) {
                    exception.addSuppressed(rollbackException)
                }
                try {
                    if (reminder.isEnabled) schedule(reminder) else cancel(reminderId)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (restoreException: Exception) {
                    exception.addSuppressed(restoreException)
                }
                return Result.failure(exception)
            }
            Result.success(Unit)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun deleteReminder(reminderId: String): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage reminders.")
            )

        return try {
            val reminder = reminderDao.getReminder(reminderId, userId)
                ?: return Result.failure(
                    NoSuchElementException("Reminder not found.")
                )
            if (reminder.isEnabled) {
                val disabled = reminder.copy(
                    isEnabled = false,
                    updatedAt = System.currentTimeMillis()
                )
                if (reminderDao.updateReminder(disabled) == 0) {
                    return Result.failure(
                        NoSuchElementException("Reminder could not be cancelled.")
                    )
                }
                cancel(reminderId)
            }
            if (reminderDao.deleteReminder(reminderId, userId) == 0) {
                Result.failure(NoSuchElementException("Reminder could not be deleted."))
            } else {
                Result.success(Unit)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    private suspend fun schedule(reminder: ReminderEntity) {
        val delayMillis = reminder.triggerAtMillis - System.currentTimeMillis()
        val request = OneTimeWorkRequestBuilder<ReminderNotificationWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderNotificationWorker.KEY_REMINDER_ID to reminder.id,
                    ReminderNotificationWorker.KEY_USER_ID to reminder.userId,
                    ReminderNotificationWorker.KEY_TRIGGER_AT to reminder.triggerAtMillis,
                    ReminderNotificationWorker.KEY_TITLE to reminder.title,
                    ReminderNotificationWorker.KEY_MESSAGE to reminder.message
                )
            )
            .build()

        withContext(Dispatchers.IO) {
            workManager.enqueueUniqueWork(
                workName(reminder.id),
                ExistingWorkPolicy.REPLACE,
                request
            ).result.get()
        }
    }

    private suspend fun cancel(reminderId: String) {
        withContext(Dispatchers.IO) {
            workManager.cancelUniqueWork(workName(reminderId)).result.get()
        }
    }

    private fun workName(reminderId: String) = "nlevel-reminder-$reminderId"
}
