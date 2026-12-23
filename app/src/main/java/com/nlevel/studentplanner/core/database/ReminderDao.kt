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

    @Query("DELETE FROM reminders WHERE id = :reminderId AND userId = :userId")
    suspend fun deleteReminder(reminderId: String, userId: String): Int
}
