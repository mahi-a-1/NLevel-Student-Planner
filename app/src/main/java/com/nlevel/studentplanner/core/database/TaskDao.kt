package com.nlevel.studentplanner.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    // Observe visible tasks belonging to one user.
    @Query("""
        SELECT * FROM tasks
        WHERE userId = :userId
        AND isDeleted = 0
        ORDER BY createdAt DESC
    """)
    fun observeTasks(userId: String): Flow<List<TaskEntity>>

    // Retrieve tasks waiting to be synchronized.
    @Query("""
        SELECT * FROM tasks
        WHERE userId = :userId
        AND isSynced = 0
    """)
    suspend fun getPendingSyncTasks(userId: String): List<TaskEntity>

    // Find one task belonging to a specific user.
    @Query("""
        SELECT * FROM tasks
        WHERE id = :taskId
        AND userId = :userId
        LIMIT 1
    """)
    suspend fun getTask(
        taskId: String,
        userId: String
    ): TaskEntity?

    // Insert or replace a task.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    // Update an existing task.
    @Update
    suspend fun updateTask(task: TaskEntity): Int

    // Mark a task as successfully synchronized.
    @Query("""
        UPDATE tasks
        SET isSynced = 1
        WHERE id = :taskId
        AND userId = :userId
        AND updatedAt = :updatedAt
    """)
    suspend fun markTaskAsSynced(
        taskId: String,
        userId: String,
        updatedAt: Long
    )

    // Mark a task for deletion without removing it locally.
    @Query("""
        UPDATE tasks
        SET isDeleted = 1,
            isSynced = 0,
            updatedAt = :updatedAt
        WHERE id = :taskId
        AND userId = :userId
    """)
    suspend fun markTaskAsDeleted(
        taskId: String,
        userId: String,
        updatedAt: Long
    )

    // Update completion status of a task.
    @Query("""
        UPDATE tasks
        SET isCompleted = :isCompleted,
            isSynced = 0,
            updatedAt = :updatedAt
        WHERE id = :taskId
        AND userId = :userId
        AND isDeleted = 0
    """)
    suspend fun updateTaskCompletion(
        taskId: String,
        userId: String,
        isCompleted: Boolean,
        updatedAt: Long
    ): Int

    @Query("""
        UPDATE tasks
        SET isCompleted = :isCompleted,
            isSynced = 0,
            updatedAt = :updatedAt
        WHERE id = :taskId
        AND userId = :userId
        AND isDeleted = 0
    """)
    suspend fun setTaskCompletion(
        taskId: String,
        userId: String,
        isCompleted: Boolean,
        updatedAt: Long
    ): Int
}
