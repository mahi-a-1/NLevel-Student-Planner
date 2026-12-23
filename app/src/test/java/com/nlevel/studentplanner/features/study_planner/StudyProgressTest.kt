package com.nlevel.studentplanner.features.study_planner

import com.nlevel.studentplanner.core.database.StudySessionEntity
import com.nlevel.studentplanner.features.study_planner.presentation.calculateStudyProgress
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyProgressTest {
    @Test
    fun summaryCountsCompletedMinutesAndCalculatesProgressBySubject() {
        val sessions = listOf(
            session("math-done", "Math", 60, completed = true),
            session("math-planned", "Math", 60),
            session("history-done", "History", 45, completed = true)
        )

        val summary = calculateStudyProgress(sessions)

        assertEquals(105, summary.completedMinutes)
        assertEquals(50, summary.subjects.first { it.subject == "Math" }.percentage)
        assertEquals(100, summary.subjects.first { it.subject == "History" }.percentage)
    }

    private fun session(
        id: String,
        subject: String,
        duration: Int,
        completed: Boolean = false
    ) = StudySessionEntity(
        id = id,
        userId = "user",
        subject = subject,
        date = "2026-12-16",
        startTime = "09:00",
        durationMinutes = duration,
        goal = "Review",
        isCompleted = completed,
        createdAt = 0L,
        updatedAt = 0L
    )
}
