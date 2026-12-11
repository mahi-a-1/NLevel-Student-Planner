
package com.nlevel.studentplanner.features.tasks.data

import com.google.firebase.firestore.FirebaseFirestore
import com.nlevel.studentplanner.core.database.TaskEntity
import kotlinx.coroutines.tasks.await

/**
 * Handles remote task operations using Firebase Cloud Firestore.
 */
class TaskRemoteDataSource(
    private val firestore: FirebaseFirestore
) {

    private fun tasksCollection(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection("tasks")

    suspend fun uploadTask(task: TaskEntity) {

        val taskData = mapOf(
            "id" to task.id,
            "userId" to task.userId,
            "title" to task.title,
            "description" to task.description,
            "category" to task.category,
            "date" to task.date,
            "startTime" to task.startTime,
            "endTime" to task.endTime,
            "createdAt" to task.createdAt,
            "updatedAt" to task.updatedAt,
            "isDeleted" to task.isDeleted
        )

        tasksCollection(task.userId)
            .document(task.id)
            .set(taskData)
            .await()
    }
    // Delete a task from Firestore.
    suspend fun deleteTask(
        userId: String,
        taskId: String
    ) {
        tasksCollection(userId)
            .document(taskId)
            .delete()
            .await()
    }
}
