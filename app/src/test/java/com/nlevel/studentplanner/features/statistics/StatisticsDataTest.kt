package com.nlevel.studentplanner.features.statistics

import com.nlevel.studentplanner.core.database.AcademicEventEntity
import com.nlevel.studentplanner.core.database.CourseEntity
import com.nlevel.studentplanner.core.database.StudySessionEntity
import com.nlevel.studentplanner.core.database.TaskEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StatisticsDataTest {
    private val today = LocalDate.parse("2026-03-04")

    @Test
    fun calculatesDailyWeeklyAndMonthlyTaskTotalsAtDateBoundaries() {
        val tasks = listOf(
            task("today-done", today, completed = true),
            task("today-pending", today),
            task("week-start", LocalDate.parse("2026-03-02"), completed = true),
            task("week-end", LocalDate.parse("2026-03-08")),
            task("next-week", LocalDate.parse("2026-03-09")),
            task("previous-month", LocalDate.parse("2026-02-28"), completed = true),
            task("next-month", LocalDate.parse("2026-04-01")),
            task("deleted", today, completed = true, deleted = true)
        )

        val statistics = calculateAcademicStatistics(
            tasks = tasks,
            courses = emptyList(),
            events = emptyList(),
            sessions = emptyList(),
            today = today
        )

        assertEquals(TaskPeriodStatistics(2, 1, 1, 50), statistics.dailyTasks)
        assertEquals(TaskPeriodStatistics(4, 2, 2, 50), statistics.weeklyTasks)
        assertEquals(TaskPeriodStatistics(5, 2, 3, 40), statistics.monthlyTasks)
    }

    @Test
    fun emptyPeriodsHaveZeroCompletionPercentageAndProductivityIncludesZeroDays() {
        val statistics = calculateAcademicStatistics(
            tasks = emptyList(),
            courses = emptyList(),
            events = emptyList(),
            sessions = emptyList(),
            today = today
        )

        assertEquals(0, statistics.dailyTasks.completionPercentage)
        assertEquals(7, statistics.productivityDays.size)
        assertTrue(statistics.productivityDays.all { it.taskCount == 0 })
        assertTrue(statistics.history.isEmpty())
    }

    @Test
    fun calculatesCompletedStudyTimeSubjectProgressAndHistoricalActivities() {
        val course = CourseEntity(
            id = "course",
            userId = "user",
            name = "Biology",
            weekday = today.dayOfWeek.value,
            startTime = "09:00",
            endTime = "10:00",
            classroom = "A1",
            lecturer = "Teacher",
            createdAt = 0,
            updatedAt = 0
        )
        val eventDate = today.minusDays(2)
        val event = AcademicEventEntity(
            id = "event",
            userId = "user",
            title = "Exam",
            description = "",
            date = eventDate.toString(),
            startTime = "11:00",
            endTime = "12:00",
            location = "Room 1",
            createdAt = 0,
            updatedAt = 0
        )
        val sessions = listOf(
            session("math-done", "Math", today, 90, completed = true),
            session("math-planned", "Math", today, 60),
            session("biology-done", "Biology", eventDate, 45, completed = true)
        )

        val statistics = calculateAcademicStatistics(
            tasks = emptyList(),
            courses = listOf(course),
            events = listOf(event),
            sessions = sessions,
            today = today
        )

        assertEquals(135, statistics.totalCompletedStudyMinutes)
        assertEquals(60, statistics.subjectProgress.first { it.subject == "Math" }.completionPercentage)
        assertEquals(100, statistics.subjectProgress.first { it.subject == "Biology" }.completionPercentage)
        assertEquals(1, statistics.productivityDays.last().classCount)
        val historicalEventDay = statistics.history.first { it.date == eventDate }
        assertEquals(1, historicalEventDay.eventCount)
        assertEquals(1, historicalEventDay.studySessionCount)
        assertEquals(today, statistics.history.first().date)
    }

    private fun task(
        id: String,
        date: LocalDate,
        completed: Boolean = false,
        deleted: Boolean = false
    ) = TaskEntity(
        id = id,
        userId = "user",
        title = id,
        description = "",
        date = date.toString(),
        createdAt = 0,
        updatedAt = 0,
        isCompleted = completed,
        isDeleted = deleted
    )

    private fun session(
        id: String,
        subject: String,
        date: LocalDate,
        duration: Int,
        completed: Boolean = false
    ) = StudySessionEntity(
        id = id,
        userId = "user",
        subject = subject,
        date = date.toString(),
        startTime = "09:00",
        durationMinutes = duration,
        goal = "Review",
        isCompleted = completed,
        createdAt = 0,
        updatedAt = 0
    )
}
