package com.nlevel.studentplanner.features.tasks.data

import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.core.database.TaskDao
import com.nlevel.studentplanner.core.database.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

open class TaskRepository(
    private val taskDao: TaskDao? = null,
    private val remoteDataSource: TaskRemoteDataSource? = null,
    private val taskSyncScheduler: TaskSyncScheduler? = null,
    private val firebaseAuth: FirebaseAuth? = null,
    private val reminderRepositoryProvider: (() -> com.nlevel.studentplanner.features.reminders.data.ReminderRepository)? = null
) {

    open fun observeTasks(): Flow<List<TaskEntity>> {
        val userId = firebaseAuth?.currentUser?.uid

        return if (userId == null || taskDao == null) {
            flowOf(emptyList())
        } else {
            taskDao.observeTasks(userId)
        }
    }

    fun requestPendingSync() {
        val userId = firebaseAuth?.currentUser?.uid ?: return
        taskSyncScheduler?.enqueue(userId)
    }

    suspend fun synchronizePendingTasks(userId: String): Boolean {
        if (firebaseAuth?.currentUser?.uid != userId || taskDao == null || remoteDataSource == null) return false
        val pendingTasks = taskDao.getPendingSyncTasks(userId)
        for (task in pendingTasks) {
            remoteDataSource.uploadTask(task)
            taskDao.markTaskAsSynced(task.id, userId, task.updatedAt)
        }
        return true
    }

    // Add a new task.
    suspend fun addTask(
        title: String,
        description: String,
        category: String,
        date: String,
        startTime: String,
        endTime: String
    ): Result<Unit> {

        val dao = taskDao ?: return Result.failure(IllegalStateException("No database available."))
        val userId = firebaseAuth?.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to add a task.")
            )

        val now = System.currentTimeMillis()

        val task = TaskEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            title = title.trim(),
            description = description.trim(),
            category = category,
            date = date,
            startTime = startTime,
            endTime = endTime,
            createdAt = now,
            updatedAt = now,
            isSynced = false
        )

        return try {
            dao.insertTask(task)
            remoteDataSource?.uploadTask(task)
            dao.markTaskAsSynced(task.id, userId, task.updatedAt)
            taskSyncScheduler?.enqueue(userId)
            syncReminders()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Edit an existing task.
    suspend fun editTask(
        taskId: String,
        title: String,
        description: String,
        category: String,
        date: String,
        startTime: String,
        endTime: String
    ): Result<Unit> {

        val dao = taskDao ?: return Result.failure(IllegalStateException("No database available."))
        val userId = firebaseAuth?.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to edit a task.")
            )

        return try {
            val existingTask = dao.getTask(taskId, userId)
                ?: return Result.failure(
                    NoSuchElementException("Task not found.")
                )
            if (existingTask.isDeleted) {
                return Result.failure(NoSuchElementException("Task not found."))
            }

            val updatedTask = existingTask.copy(
                title = title.trim(),
                description = description.trim(),
                category = category,
                date = date,
                startTime = startTime,
                endTime = endTime,
                updatedAt = System.currentTimeMillis(),
                isSynced = false
            )

            val updatedRows = dao.updateTask(updatedTask)

            if (updatedRows == 0) {
                return Result.failure(
                    NoSuchElementException("Task could not be updated.")
                )
            }
            remoteDataSource?.uploadTask(updatedTask)
            dao.markTaskAsSynced(taskId, userId, updatedTask.updatedAt)
            taskSyncScheduler?.enqueue(userId)

            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Delete an existing task.
    suspend fun deleteTask(taskId: String): Result<Unit> {

        val dao = taskDao ?: return Result.failure(IllegalStateException("No database available."))
        val userId = firebaseAuth?.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to delete a task.")
            )

        return try {
            if (dao.getTask(taskId, userId) == null) {
                return Result.failure(
                    NoSuchElementException("Task not found.")
                )
            }

            val now = System.currentTimeMillis()
            dao.markTaskAsDeleted(
                taskId = taskId,
                userId = userId,
                updatedAt = now
            )

            remoteDataSource?.deleteTask(userId, taskId)
            taskSyncScheduler?.enqueue(userId)

            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Toggle task completion status.
    suspend fun setTaskCompletion(
        taskId: String,
        isCompleted: Boolean
    ): Result<Unit> {
        val dao = taskDao ?: return Result.failure(IllegalStateException("No database available."))
        val userId = firebaseAuth?.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to update a task.")
            )

        return try {
            val now = System.currentTimeMillis()
            val updatedRows = dao.setTaskCompletion(
                taskId = taskId,
                userId = userId,
                isCompleted = isCompleted,
                updatedAt = now
            )

            if (updatedRows == 0) {
                return Result.failure(
                    NoSuchElementException("Task could not be updated.")
                )
            }

            val updatedTask = dao.getTask(taskId, userId)
            if (updatedTask != null) {
                remoteDataSource?.uploadTask(updatedTask)
                dao.markTaskAsSynced(taskId, userId, updatedTask.updatedAt)
            }
            taskSyncScheduler?.enqueue(userId)
            syncReminders()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun toggleTaskCompleted(
        taskId: String,
        isCompleted: Boolean
    ): Result<Unit> = setTaskCompletion(taskId, isCompleted)

    private suspend fun syncReminders() {
        try {
            reminderRepositoryProvider?.invoke()?.syncAutomaticReminders()
        } catch (_: Exception) {}
    }
}
