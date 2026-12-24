package com.nlevel.studentplanner.features.study_planner.data

import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.core.database.StudySessionDao
import com.nlevel.studentplanner.core.database.StudySessionEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException
import java.util.UUID

class StudyRepository(
    private val studySessionDao: StudySessionDao,
    private val firebaseAuth: FirebaseAuth,
    private val reminderRepositoryProvider: (() -> com.nlevel.studentplanner.features.reminders.data.ReminderRepository)? = null
) {
    private suspend fun syncReminders() {
        try {
            reminderRepositoryProvider?.invoke()?.syncAutomaticReminders()
        } catch (_: Exception) {}
    }
    fun observeSessions(): Flow<List<StudySessionEntity>> {
        val userId = firebaseAuth.currentUser?.uid ?: return flowOf(emptyList())
        return studySessionDao.observeSessions(userId)
    }

    suspend fun saveSession(
        sessionId: String?,
        subject: String,
        date: String,
        startTime: String,
        durationMinutes: Int,
        goal: String
    ): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage study sessions.")
            )
        if (subject.isBlank()) {
            return Result.failure(IllegalArgumentException("Subject is required."))
        }
        if (goal.isBlank()) {
            return Result.failure(IllegalArgumentException("Study goal is required."))
        }
        if (durationMinutes !in 1..1440) {
            return Result.failure(
                IllegalArgumentException("Duration must be between 1 minute and 24 hours.")
            )
        }
        val isValidDate = try {
            LocalDate.parse(date)
            true
        } catch (_: DateTimeParseException) {
            false
        }
        if (!isValidDate) {
            return Result.failure(IllegalArgumentException("Select a valid study date."))
        }
        val isValidStartTime = try {
            LocalTime.parse(startTime)
            true
        } catch (_: DateTimeParseException) {
            false
        }
        if (!isValidStartTime) {
            return Result.failure(IllegalArgumentException("Enter a valid start time."))
        }

        return try {
            val existingSession = sessionId?.let {
                studySessionDao.getSession(it, userId)
                    ?: return Result.failure(
                        NoSuchElementException("Study session not found.")
                    )
            }
            val now = System.currentTimeMillis()
            val session = StudySessionEntity(
                id = sessionId ?: UUID.randomUUID().toString(),
                userId = userId,
                subject = subject.trim(),
                date = date,
                startTime = startTime,
                durationMinutes = durationMinutes,
                goal = goal.trim(),
                isCompleted = existingSession?.isCompleted ?: false,
                createdAt = existingSession?.createdAt ?: now,
                updatedAt = now
            )
            if (existingSession == null) {
                studySessionDao.insertSession(session)
            } else if (studySessionDao.updateSession(session) == 0) {
                return Result.failure(
                    NoSuchElementException("Study session could not be updated.")
                )
            }
            syncReminders()
            Result.success(Unit)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun setCompleted(sessionId: String, isCompleted: Boolean): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to update study sessions.")
            )
        return try {
            val session = studySessionDao.getSession(sessionId, userId)
                ?: return Result.failure(
                    NoSuchElementException("Study session not found.")
                )
            if (studySessionDao.updateSession(
                    session.copy(
                        isCompleted = isCompleted,
                        updatedAt = System.currentTimeMillis()
                    )
                ) == 0
            ) {
                Result.failure(
                    NoSuchElementException("Study session could not be updated.")
                )
            } else {
                syncReminders()
                Result.success(Unit)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to delete study sessions.")
            )
        return try {
            if (studySessionDao.deleteSession(sessionId, userId) == 0) {
                Result.failure(NoSuchElementException("Study session not found."))
            } else {
                syncReminders()
                Result.success(Unit)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
