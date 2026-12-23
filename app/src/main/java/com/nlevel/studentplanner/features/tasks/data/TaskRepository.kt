
package com.nlevel.studentplanner.features.tasks.data

import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.core.database.TaskDao
import com.nlevel.studentplanner.core.database.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

class TaskRepository(
    private val taskDao: TaskDao,
    private val remoteDataSource: TaskSyncDataSource,
    private val taskSyncScheduler: TaskSyncScheduler,
    private val firebaseAuth: FirebaseAuth
) {

    fun observeTasks(): Flow<List<TaskEntity>> {
        val userId = firebaseAuth.currentUser?.uid

        return if (userId == null) {
            flowOf(emptyList())
        } else {
            taskDao.observeTasks(userId)
        }
    }

    fun requestPendingSync() {
        firebaseAuth.currentUser?.uid?.let(taskSyncScheduler::enqueue)
    }

    suspend fun synchronizePendingTasks(userId: String): Boolean {
        if (firebaseAuth.currentUser?.uid != userId) return false
        synchronizePendingTasks(
            tasks = taskDao.getPendingSyncTasks(userId),
            remoteDataSource = remoteDataSource
        ) { task ->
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

        val userId = firebaseAuth.currentUser?.uid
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
            taskDao.insertTask(task)
            taskSyncScheduler.enqueue(userId)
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

        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to edit a task.")
            )

        return try {
            val existingTask = taskDao.getTask(taskId, userId)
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

            val updatedRows = taskDao.updateTask(updatedTask)

            if (updatedRows == 0) {
                return Result.failure(
                    NoSuchElementException("Task could not be updated.")
                )
            }
            taskSyncScheduler.enqueue(userId)

            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Delete an existing task.
    suspend fun deleteTask(taskId: String): Result<Unit> {

        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to delete a task.")
            )

        return try {
            if (taskDao.getTask(taskId, userId) == null) {
                return Result.failure(
                    NoSuchElementException("Task not found.")
                )
            }

            taskDao.markTaskAsDeleted(
                taskId = taskId,
                userId = userId,
                updatedAt = System.currentTimeMillis()
            )

            taskSyncScheduler.enqueue(userId)
            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun setTaskCompletion(
        taskId: String,
        isCompleted: Boolean
    ): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to update a task.")
            )

        return try {
            val existingTask = taskDao.getTask(taskId, userId)
                ?: return Result.failure(
                    NoSuchElementException("Task not found.")
                )

            val updatedTask = existingTask.copy(
                isCompleted = isCompleted,
                updatedAt = System.currentTimeMillis(),
                isSynced = false
            )
            val updatedRows = taskDao.setTaskCompletion(
                taskId = taskId,
                userId = userId,
                isCompleted = isCompleted,
                updatedAt = updatedTask.updatedAt
            )

            if (updatedRows == 0) {
                return Result.failure(
                    NoSuchElementException("Task could not be updated.")
                )
            }

            taskSyncScheduler.enqueue(userId)
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
