package com.nlevel.studentplanner.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomOfflineDataTest {
    @Test
    fun taskScheduleAndStudyStreamsReadFromOneLocalDatabase() = runBlocking {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(
            context,
            NLevelDatabase::class.java
        ).build()

        try {
            database.taskDao().insertTask(
                TaskEntity(
                    id = "task",
                    userId = "user",
                    title = "Review",
                    description = "",
                    createdAt = 1,
                    updatedAt = 1
                )
            )
            database.taskDao().insertTask(
                TaskEntity(
                    id = "other-user-task",
                    userId = "other-user",
                    title = "Private",
                    description = "",
                    createdAt = 1,
                    updatedAt = 1
                )
            )
            database.academicScheduleDao().insertCourse(
                CourseEntity(
                    id = "course",
                    userId = "user",
                    name = "Biology",
                    weekday = 1,
                    startTime = "09:00",
                    endTime = "10:00",
                    classroom = "A1",
                    lecturer = "Teacher",
                    createdAt = 1,
                    updatedAt = 1
                )
            )
            database.academicScheduleDao().insertEvent(
                AcademicEventEntity(
                    id = "event",
                    userId = "user",
                    title = "Exam",
                    description = "",
                    date = "2026-03-04",
                    startTime = "11:00",
                    endTime = "12:00",
                    location = "Room 1",
                    createdAt = 1,
                    updatedAt = 1
                )
            )
            database.studySessionDao().insertSession(
                StudySessionEntity(
                    id = "study",
                    userId = "user",
                    subject = "Biology",
                    date = "2026-03-04",
                    startTime = "13:00",
                    durationMinutes = 45,
                    goal = "Review",
                    createdAt = 1,
                    updatedAt = 1
                )
            )

            val taskDao = database.taskDao()
            assertEquals(listOf("task"), taskDao.observeTasks("user").first().map { it.id })
            taskDao.setTaskCompletion(
                taskId = "task",
                userId = "user",
                isCompleted = true,
                updatedAt = 2
            )
            assertTrue(taskDao.observeTasks("user").first().single().isCompleted)
            assertEquals(
                listOf("course"),
                database.academicScheduleDao().observeCourses("user").first().map { it.id }
            )
            assertEquals(
                listOf("event"),
                database.academicScheduleDao().observeEvents("user").first().map { it.id }
            )
            assertEquals(
                listOf("study"),
                database.studySessionDao().observeSessions("user").first().map { it.id }
            )
        } finally {
            database.close()
        }
    }
}
