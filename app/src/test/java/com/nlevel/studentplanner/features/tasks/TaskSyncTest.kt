package com.nlevel.studentplanner.features.tasks

import com.nlevel.studentplanner.core.database.TaskEntity
import com.nlevel.studentplanner.features.tasks.data.TaskSyncDataSource
import com.nlevel.studentplanner.features.tasks.data.synchronizePendingTasks
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TaskSyncTest {
    @Test
    fun uploadsActiveTasksDeletesTombstonesAndMarksOnlyAfterRemoteSuccess() {
        val remote = RecordingRemote()
        val synchronizedIds = mutableListOf<String>()

        runBlocking {
            synchronizePendingTasks(
                tasks = listOf(task("active"), task("deleted", deleted = true)),
                remoteDataSource = remote,
                markSynced = { synchronizedIds += it.id }
            )
        }

        assertEquals(listOf("upload:active", "delete:deleted"), remote.operations)
        assertEquals(listOf("active", "deleted"), synchronizedIds)
    }

    @Test
    fun remoteFailureLeavesTheTaskPending() {
        val remote = RecordingRemote(failOnUpload = true)
        val synchronizedIds = mutableListOf<String>()

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                synchronizePendingTasks(
                    tasks = listOf(task("active")),
                    remoteDataSource = remote,
                    markSynced = { synchronizedIds += it.id }
                )
            }
        }

        assertEquals(emptyList<String>(), synchronizedIds)
    }

    private fun task(id: String, deleted: Boolean = false) = TaskEntity(
        id = id,
        userId = "user",
        title = id,
        description = "",
        createdAt = 0,
        updatedAt = 1,
        isDeleted = deleted
    )

    private class RecordingRemote(
        private val failOnUpload: Boolean = false
    ) : TaskSyncDataSource {
        val operations = mutableListOf<String>()

        override suspend fun uploadTask(task: TaskEntity) {
            operations += "upload:${task.id}"
            if (failOnUpload) throw IllegalStateException("offline")
        }

        override suspend fun deleteTask(userId: String, taskId: String) {
            operations += "delete:$taskId"
        }
    }
}
