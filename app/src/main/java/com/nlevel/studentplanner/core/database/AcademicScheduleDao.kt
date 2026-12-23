package com.nlevel.studentplanner.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicScheduleDao {
    @Query(
        """
        SELECT * FROM courses
        WHERE userId = :userId
        ORDER BY weekday, startTime
        """
    )
    fun observeCourses(userId: String): Flow<List<CourseEntity>>

    @Query(
        """
        SELECT * FROM courses
        WHERE userId = :userId
        AND weekday = :weekday
        ORDER BY startTime
        """
    )
    suspend fun getCoursesForWeekday(
        userId: String,
        weekday: Int
    ): List<CourseEntity>

    @Query(
        """
        SELECT * FROM courses
        WHERE id = :courseId
        AND userId = :userId
        LIMIT 1
        """
    )
    suspend fun getCourse(courseId: String, userId: String): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Update
    suspend fun updateCourse(course: CourseEntity): Int

    @Query("DELETE FROM courses WHERE id = :courseId AND userId = :userId")
    suspend fun deleteCourse(courseId: String, userId: String): Int

    @Query(
        """
        SELECT * FROM academic_events
        WHERE userId = :userId
        ORDER BY date, startTime
        """
    )
    fun observeEvents(userId: String): Flow<List<AcademicEventEntity>>

    @Query(
        """
        SELECT * FROM academic_events
        WHERE id = :eventId
        AND userId = :userId
        LIMIT 1
        """
    )
    suspend fun getEvent(eventId: String, userId: String): AcademicEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: AcademicEventEntity)

    @Update
    suspend fun updateEvent(event: AcademicEventEntity): Int

    @Query("DELETE FROM academic_events WHERE id = :eventId AND userId = :userId")
    suspend fun deleteEvent(eventId: String, userId: String): Int
}
