
package com.nlevel.studentplanner.features.tasks.data

import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.core.database.TaskDao
import com.nlevel.studentplanner.core.database.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

class TaskRepository(
    private val taskDao: TaskDao,
    private val remoteDataSource: TaskRemoteDataSource,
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
            // Save locally first.
            taskDao.insertTask(task)

            // Upload the complete task to Firestore.
            remoteDataSource.uploadTask(task)

            // Mark as synchronized after successful upload.
            taskDao.markTaskAsSynced(task.id, userId)

            Result.success(Unit)
        } catch (exception: Exception) {
            // The task remains saved locally if cloud upload fails.
            Result.failure(exception)
        }
    }
}
