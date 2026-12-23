package com.nlevel.studentplanner.features.statistics

import com.nlevel.studentplanner.core.database.AcademicEventEntity
import com.nlevel.studentplanner.core.database.CourseEntity
import com.nlevel.studentplanner.core.database.StudySessionEntity
import com.nlevel.studentplanner.core.database.TaskEntity
import java.time.DayOfWeek
import java.time.LocalDate

internal data class TaskPeriodStatistics(
    val total: Int,
    val completed: Int,
    val pending: Int,
    val completionPercentage: Int
)

internal data class SubjectStatistics(
    val subject: String,
    val plannedMinutes: Int,
    val completedMinutes: Int
) {
    val completionPercentage: Int
        get() = if (plannedMinutes == 0) 0 else completedMinutes * 100 / plannedMinutes
}

internal data class AcademicDayActivity(
    val date: LocalDate,
    val taskCount: Int,
    val completedTaskCount: Int,
    val classCount: Int,
    val eventCount: Int,
    val studySessionCount: Int,
    val completedStudyMinutes: Int
)

internal data class AcademicStatistics(
    val dailyTasks: TaskPeriodStatistics,
    val weeklyTasks: TaskPeriodStatistics,
    val monthlyTasks: TaskPeriodStatistics,
    val totalCompletedStudyMinutes: Int,
    val subjectProgress: List<SubjectStatistics>,
    val productivityDays: List<AcademicDayActivity>,
    val history: List<AcademicDayActivity>
)

internal fun calculateAcademicStatistics(
    tasks: List<TaskEntity>,
    courses: List<CourseEntity>,
    events: List<AcademicEventEntity>,
    sessions: List<StudySessionEntity>,
    today: LocalDate,
    historyDays: Int = 30
): AcademicStatistics {
    val activeTasks = tasks.filterNot { it.isDeleted }
    val weekStart = today.with(DayOfWeek.MONDAY)
    val weekEnd = weekStart.plusDays(6)
    val monthStart = today.withDayOfMonth(1)
    val monthEnd = monthStart.plusMonths(1).minusDays(1)
    val subjectProgress = sessions
        .groupBy { it.subject }
        .map { (subject, subjectSessions) ->
            SubjectStatistics(
                subject = subject,
                plannedMinutes = subjectSessions.sumOf { it.durationMinutes },
                completedMinutes = subjectSessions
                    .filter { it.isCompleted }
                    .sumOf { it.durationMinutes }
            )
        }
        .sortedBy { it.subject.lowercase() }

    fun activityFor(date: LocalDate): AcademicDayActivity {
        val dateTasks = activeTasks.filter { it.date == date.toString() }
        val dateSessions = sessions.filter { it.date == date.toString() }
        return AcademicDayActivity(
            date = date,
            taskCount = dateTasks.size,
            completedTaskCount = dateTasks.count { it.isCompleted },
            classCount = courses.count { it.weekday == date.dayOfWeek.value },
            eventCount = events.count { it.date == date.toString() },
            studySessionCount = dateSessions.size,
            completedStudyMinutes = dateSessions
                .filter { it.isCompleted }
                .sumOf { it.durationMinutes }
        )
    }

    val history = (0 until historyDays.coerceAtLeast(0))
        .map { today.minusDays(it.toLong()) }
        .map(::activityFor)
        .filter { day ->
            day.taskCount > 0 ||
                day.classCount > 0 ||
                day.eventCount > 0 ||
                day.studySessionCount > 0
        }

    return AcademicStatistics(
        dailyTasks = taskStatistics(activeTasks.filter { it.date == today.toString() }),
        weeklyTasks = taskStatistics(
            activeTasks.filter {
                it.date >= weekStart.toString() && it.date <= weekEnd.toString()
            }
        ),
        monthlyTasks = taskStatistics(
            activeTasks.filter {
                it.date >= monthStart.toString() && it.date <= monthEnd.toString()
            }
        ),
        totalCompletedStudyMinutes = sessions
            .filter { it.isCompleted }
            .sumOf { it.durationMinutes },
        subjectProgress = subjectProgress,
        productivityDays = (6 downTo 0).map { activityFor(today.minusDays(it.toLong())) },
        history = history
    )
}

private fun taskStatistics(tasks: List<TaskEntity>): TaskPeriodStatistics {
    val completed = tasks.count { it.isCompleted }
    return TaskPeriodStatistics(
        total = tasks.size,
        completed = completed,
        pending = tasks.size - completed,
        completionPercentage = if (tasks.isEmpty()) 0 else completed * 100 / tasks.size
    )
}
