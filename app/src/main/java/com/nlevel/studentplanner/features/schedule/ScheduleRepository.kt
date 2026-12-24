package com.nlevel.studentplanner.features.schedule

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import com.nlevel.studentplanner.core.database.AcademicEventEntity
import com.nlevel.studentplanner.core.database.AcademicScheduleDao
import com.nlevel.studentplanner.core.database.CourseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID

class ScheduleRepository(
    private val scheduleDao: AcademicScheduleDao,
    private val firebaseAuth: FirebaseAuth,
    private val reminderRepositoryProvider: (() -> com.nlevel.studentplanner.features.reminders.data.ReminderRepository)? = null
) {
    private suspend fun syncReminders() {
        try {
            reminderRepositoryProvider?.invoke()?.syncAutomaticReminders()
        } catch (_: Exception) {}
    }
    fun observeCourses(): Flow<List<CourseEntity>> {
        val userId = firebaseAuth.currentUser?.uid ?: return flowOf(emptyList())
        return scheduleDao.observeCourses(userId)
    }

    fun observeEvents(): Flow<List<AcademicEventEntity>> {
        val userId = firebaseAuth.currentUser?.uid ?: return flowOf(emptyList())
        return scheduleDao.observeEvents(userId)
    }

    suspend fun saveCourse(
        courseId: String?,
        name: String,
        weekday: Int,
        startTime: String,
        endTime: String,
        classroom: String,
        lecturer: String
    ): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage courses.")
            )
        if (name.isBlank()) {
            return Result.failure(IllegalArgumentException("Course name is required."))
        }
        if (weekday !in 1..7) {
            return Result.failure(IllegalArgumentException("Select a valid weekday."))
        }
        if (!isValidTimeRange(startTime, endTime)) {
            return Result.failure(
                IllegalArgumentException("Enter a valid start and end time.")
            )
        }

        return try {
            val existingCourse = courseId?.let {
                scheduleDao.getCourse(it, userId)
                    ?: return Result.failure(
                        NoSuchElementException("Course not found.")
                    )
            }
            val hasOverlap = scheduleDao.getCoursesForWeekday(userId, weekday)
                .any { existing ->
                    existing.id != courseId &&
                        hasTimeOverlap(
                            startTime,
                            endTime,
                            existing.startTime,
                            existing.endTime
                        )
                }
            if (hasOverlap) {
                return Result.failure(
                    IllegalArgumentException("This class overlaps another class.")
                )
            }

            val now = System.currentTimeMillis()
            val course = CourseEntity(
                id = courseId ?: UUID.randomUUID().toString(),
                userId = userId,
                name = name.trim(),
                weekday = weekday,
                startTime = startTime,
                endTime = endTime,
                classroom = classroom.trim(),
                lecturer = lecturer.trim(),
                createdAt = existingCourse?.createdAt ?: now,
                updatedAt = now
            )
            if (existingCourse == null) {
                scheduleDao.insertCourse(course)
            } else if (scheduleDao.updateCourse(course) == 0) {
                return Result.failure(
                    NoSuchElementException("Course could not be updated.")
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

    suspend fun deleteCourse(courseId: String): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage courses.")
            )

        return try {
            if (scheduleDao.deleteCourse(courseId, userId) == 0) {
                Result.failure(NoSuchElementException("Course not found."))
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

    suspend fun saveEvent(
        eventId: String?,
        title: String,
        description: String,
        date: String,
        startTime: String,
        endTime: String,
        location: String
    ): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage events.")
            )
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Event title is required."))
        }
        val isValidDate = try {
            LocalDate.parse(date)
            true
        } catch (_: DateTimeParseException) {
            false
        }
        if (!isValidDate) {
            return Result.failure(IllegalArgumentException("Select a valid event date."))
        }
        if (!isValidTimeRange(startTime, endTime)) {
            return Result.failure(
                IllegalArgumentException("Enter a valid start and end time.")
            )
        }

        return try {
            val existingEvent = eventId?.let {
                scheduleDao.getEvent(it, userId)
                    ?: return Result.failure(
                        NoSuchElementException("Event not found.")
                    )
            }
            val now = System.currentTimeMillis()
            val event = AcademicEventEntity(
                id = eventId ?: UUID.randomUUID().toString(),
                userId = userId,
                title = title.trim(),
                description = description.trim(),
                date = date,
                startTime = startTime,
                endTime = endTime,
                location = location.trim(),
                createdAt = existingEvent?.createdAt ?: now,
                updatedAt = now
            )
            if (existingEvent == null) {
                scheduleDao.insertEvent(event)
            } else if (scheduleDao.updateEvent(event) == 0) {
                return Result.failure(
                    NoSuchElementException("Event could not be updated.")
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

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        val userId = firebaseAuth.currentUser?.uid
            ?: return Result.failure(
                IllegalStateException("You must be signed in to manage events.")
            )

        return try {
            if (scheduleDao.deleteEvent(eventId, userId) == 0) {
                Result.failure(NoSuchElementException("Event not found."))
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
