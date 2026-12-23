package com.nlevel.studentplanner.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query(
        """
        SELECT * FROM study_sessions
        WHERE userId = :userId
        ORDER BY date DESC, startTime DESC
        """
    )
    fun observeSessions(userId: String): Flow<List<StudySessionEntity>>

    @Query(
        """
        SELECT * FROM study_sessions
        WHERE id = :sessionId
        AND userId = :userId
        LIMIT 1
        """
    )
    suspend fun getSession(sessionId: String, userId: String): StudySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity)

    @Update
    suspend fun updateSession(session: StudySessionEntity): Int

    @Query("DELETE FROM study_sessions WHERE id = :sessionId AND userId = :userId")
    suspend fun deleteSession(sessionId: String, userId: String): Int
}
