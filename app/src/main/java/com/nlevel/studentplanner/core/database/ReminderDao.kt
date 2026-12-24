package com.nlevel.studentplanner.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query(
        """
        SELECT * FROM reminders
        WHERE userId = :userId
        ORDER BY triggerAtMillis
        """
    )
    fun observeReminders(userId: String): Flow<List<ReminderEntity>>

    @Query(
        """
        SELECT * FROM reminders
        WHERE id = :reminderId
        AND userId = :userId
        LIMIT 1
        """
    )
    suspend fun getReminder(reminderId: String, userId: String): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Update
    suspend fun updateReminder(reminder: ReminderEntity): Int

    @Query("UPDATE reminders SET isRead = :isRead, updatedAt = :updatedAt WHERE id = :reminderId AND userId = :userId")
    suspend fun updateIsRead(reminderId: String, userId: String, isRead: Boolean, updatedAt: Long): Int

    @Query("UPDATE reminders SET isRead = 1, updatedAt = :updatedAt WHERE userId = :userId AND isRead = 0")
    suspend fun markAllAsRead(userId: String, updatedAt: Long): Int

    @Query("DELETE FROM reminders WHERE id = :reminderId AND userId = :userId")
    suspend fun deleteReminder(reminderId: String, userId: String): Int

    @Query("DELETE FROM reminders WHERE targetType = :targetType AND targetId = :targetId AND userId = :userId")
    suspend fun deleteRemindersForTarget(targetType: String, targetId: String, userId: String): Int
}
