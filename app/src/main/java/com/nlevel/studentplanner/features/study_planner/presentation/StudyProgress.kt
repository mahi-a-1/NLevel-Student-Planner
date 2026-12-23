package com.nlevel.studentplanner.features.study_planner.presentation

import com.nlevel.studentplanner.core.database.StudySessionEntity

internal data class SubjectStudyProgress(
    val subject: String,
    val plannedMinutes: Int,
    val completedMinutes: Int
) {
    val percentage: Int
        get() = if (plannedMinutes == 0) 0 else completedMinutes * 100 / plannedMinutes
}

internal data class StudyProgressSummary(
    val completedMinutes: Int,
    val subjects: List<SubjectStudyProgress>
)

internal fun calculateStudyProgress(
    sessions: List<StudySessionEntity>
): StudyProgressSummary {
    val subjects = sessions
        .groupBy { it.subject }
        .map { (subject, subjectSessions) ->
            SubjectStudyProgress(
                subject = subject,
                plannedMinutes = subjectSessions.sumOf { it.durationMinutes },
                completedMinutes = subjectSessions
                    .filter { it.isCompleted }
                    .sumOf { it.durationMinutes }
            )
        }
        .sortedBy { it.subject.lowercase() }

    return StudyProgressSummary(
        completedMinutes = subjects.sumOf { it.completedMinutes },
        subjects = subjects
    )
}
