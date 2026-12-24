package com.nlevel.studentplanner.features.reminders.data

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.core.database.AcademicScheduleDao
import com.nlevel.studentplanner.core.database.ReminderDao
import com.nlevel.studentplanner.core.database.ReminderEntity
import com.nlevel.studentplanner.core.database.StudySessionDao
import com.nlevel.studentplanner.core.database.TaskDao
import com.nlevel.studentplanner.features.reminders.nextClassOccurrenceDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException
import java.util.UUID
import java.util.concurrent.TimeUnit

class ReminderRepository(
    context: Context,
    private val reminderDao: ReminderDao,
    private val taskDao: TaskDao? = null,
    private val scheduleDao: AcademicScheduleDao? = null,
    private val studySessionDao: StudySessionDao? = null,
    private val firebaseAuth: FirebaseAuth
) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun observeReminders(): Flow<List<ReminderEntity>> {
        val userId = firebaseAuth.currentUser?.uid ?: return flowOf(emptyList())
        return reminderDao.observeReminders(userId)
    }

    suspend fun markAsRead(reminderId: String, isRead: Boolean): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        return try {
            reminderDao.updateIsRead(
                reminderId = reminderId,
                userId = userId,
                isRead = isRead,
                updatedAt = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAllAsRead(): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        return try {
            reminderDao.markAllAsRead(
                userId = userId,
                updatedAt = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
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
                isRead = existing?.isRead ?: false,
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

    suspend fun syncAutomaticReminders() {
        val userId = firebaseAuth.currentUser?.uid ?: return
        val now = System.currentTimeMillis()

        // 1. Sync Tasks
        taskDao?.let { dao ->
            val tasks = dao.observeTasks(userId).firstOrNull().orEmpty()
            for (task in tasks) {
                if (task.isDeleted || task.isCompleted) {
                    cancelAutoReminders("TASK", task.id, userId)
                    continue
                }
                val taskTime = try {
                    val date = LocalDate.parse(task.date)
                    val time = if (task.startTime.isNotBlank()) LocalTime.parse(task.startTime) else LocalTime.of(9, 0)
                    LocalDateTime.of(date, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                } catch (_: DateTimeParseException) {
                    null
                } ?: continue

                scheduleAutoPair(
                    userId = userId,
                    targetType = "TASK",
                    targetId = task.id,
                    targetTitle = task.title,
                    targetStartMillis = taskTime,
                    now = now,
                    titlePrefix = "Task",
                    timeStr = task.startTime.ifBlank { "09:00" }
                )
            }
        }

        // 2. Sync Courses & Events
        scheduleDao?.let { dao ->
            val courses = dao.observeCourses(userId).firstOrNull().orEmpty()
            val nowLdt = LocalDateTime.now()
            for (course in courses) {
                val nextDate = try {
                    nextClassOccurrenceDate(course.weekday, course.startTime, nowLdt)
                } catch (_: Exception) { null } ?: continue
                val courseTime = try {
                    LocalDateTime.of(nextDate, LocalTime.parse(course.startTime))
                        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                } catch (_: Exception) { null } ?: continue

                scheduleAutoPair(
                    userId = userId,
                    targetType = "CLASS",
                    targetId = course.id,
                    targetTitle = course.name,
                    targetStartMillis = courseTime,
                    now = now,
                    titlePrefix = "Class",
                    timeStr = course.startTime
                )
            }

            val events = dao.observeEvents(userId).firstOrNull().orEmpty()
            for (event in events) {
                val eventTime = try {
                    val date = LocalDate.parse(event.date)
                    val time = LocalTime.parse(event.startTime)
                    LocalDateTime.of(date, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                } catch (_: Exception) { null } ?: continue

                scheduleAutoPair(
                    userId = userId,
                    targetType = "CLASS",
                    targetId = "evt_${event.id}",
                    targetTitle = event.title,
                    targetStartMillis = eventTime,
                    now = now,
                    titlePrefix = "Class event",
                    timeStr = event.startTime
                )
            }
        }

        // 3. Sync Study Sessions
        studySessionDao?.let { dao ->
            val sessions = dao.observeSessions(userId).firstOrNull().orEmpty()
            for (session in sessions) {
                if (session.isCompleted) {
                    cancelAutoReminders("STUDY", session.id, userId)
                    continue
                }
                val sessionTime = try {
                    val date = LocalDate.parse(session.date)
                    val time = if (session.startTime.isNotBlank()) LocalTime.parse(session.startTime) else LocalTime.of(9, 0)
                    LocalDateTime.of(date, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                } catch (_: Exception) { null } ?: continue

                scheduleAutoPair(
                    userId = userId,
                    targetType = "STUDY",
                    targetId = session.id,
                    targetTitle = "${session.subject} Study Session",
                    targetStartMillis = sessionTime,
                    now = now,
                    titlePrefix = "Study session",
                    timeStr = session.startTime.ifBlank { "09:00" }
                )
            }
        }
    }

    private suspend fun scheduleAutoPair(
        userId: String,
        targetType: String,
        targetId: String,
        targetTitle: String,
        targetStartMillis: Long,
        now: Long,
        titlePrefix: String,
        timeStr: String
    ) {
        val trigger1Day = targetStartMillis - (24 * 60 * 60 * 1000L)
        val trigger1Hour = targetStartMillis - (60 * 60 * 1000L)

        // 1 Day Left
        val id1Day = "auto_${targetType}_${targetId}_1d"
        createOrUpdateAutoReminder(
            id = id1Day,
            userId = userId,
            targetType = targetType,
            targetId = targetId,
            targetTitle = targetTitle,
            title = "1 Day Left: $targetTitle",
            message = "$titlePrefix \"$targetTitle\" is scheduled for tomorrow at $timeStr.",
            triggerAtMillis = trigger1Day,
            now = now
        )

        // 1 Hour Left
        val id1Hour = "auto_${targetType}_${targetId}_1h"
        createOrUpdateAutoReminder(
            id = id1Hour,
            userId = userId,
            targetType = targetType,
            targetId = targetId,
            targetTitle = targetTitle,
            title = "1 Hour Left: $targetTitle",
            message = "$titlePrefix \"$targetTitle\" starts in 1 hour at $timeStr.",
            triggerAtMillis = trigger1Hour,
            now = now
        )
    }

    private suspend fun createOrUpdateAutoReminder(
        id: String,
        userId: String,
        targetType: String,
        targetId: String,
        targetTitle: String,
        title: String,
        message: String,
        triggerAtMillis: Long,
        now: Long
    ) {
        val existing = reminderDao.getReminder(id, userId)
        val isFuture = triggerAtMillis > now

        if (existing == null) {
            val reminder = ReminderEntity(
                id = id,
                userId = userId,
                targetType = targetType,
                targetId = targetId,
                targetTitle = targetTitle,
                title = title,
                message = message,
                triggerAtMillis = triggerAtMillis,
                isEnabled = isFuture,
                isRead = false,
                createdAt = now,
                updatedAt = now
            )
            reminderDao.insertReminder(reminder)
            if (isFuture) {
                try { schedule(reminder) } catch (_: Exception) {}
            }
        } else if (existing.triggerAtMillis != triggerAtMillis || existing.targetTitle != targetTitle || existing.title != title) {
            val updated = existing.copy(
                targetTitle = targetTitle,
                title = title,
                message = message,
                triggerAtMillis = triggerAtMillis,
                isEnabled = isFuture,
                updatedAt = now
            )
            reminderDao.updateReminder(updated)
            if (isFuture) {
                try { schedule(updated) } catch (_: Exception) {}
            } else {
                try { cancel(id) } catch (_: Exception) {}
            }
        }
    }

    private suspend fun cancelAutoReminders(targetType: String, targetId: String, userId: String) {
        val id1Day = "auto_${targetType}_${targetId}_1d"
        val id1Hour = "auto_${targetType}_${targetId}_1h"
        try { cancel(id1Day) } catch (_: Exception) {}
        try { cancel(id1Hour) } catch (_: Exception) {}
        reminderDao.deleteRemindersForTarget(targetType, targetId, userId)
    }

    private suspend fun schedule(reminder: ReminderEntity) {
        val delayMillis = reminder.triggerAtMillis - System.currentTimeMillis()
        if (delayMillis <= 0) return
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
