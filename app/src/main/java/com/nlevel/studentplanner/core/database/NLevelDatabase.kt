package com.nlevel.studentplanner.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TaskEntity::class,
        CourseEntity::class,
        AcademicEventEntity::class,
        StudySessionEntity::class,
        ReminderEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class NLevelDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun academicScheduleDao(): AcademicScheduleDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE reminders ADD COLUMN isRead INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS study_sessions (
                        id TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        subject TEXT NOT NULL,
                        date TEXT NOT NULL,
                        startTime TEXT NOT NULL,
                        durationMinutes INTEGER NOT NULL,
                        goal TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_sessions_userId_date ON study_sessions(userId, date)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reminders (
                        id TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        targetType TEXT NOT NULL,
                        targetId TEXT NOT NULL,
                        targetTitle TEXT NOT NULL,
                        title TEXT NOT NULL,
                        message TEXT NOT NULL,
                        triggerAtMillis INTEGER NOT NULL,
                        isEnabled INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_reminders_userId_triggerAtMillis ON reminders(userId, triggerAtMillis)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS courses (
                        id TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        weekday INTEGER NOT NULL,
                        startTime TEXT NOT NULL,
                        endTime TEXT NOT NULL,
                        classroom TEXT NOT NULL,
                        lecturer TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_courses_userId_weekday ON courses(userId, weekday)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS academic_events (
                        id TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        date TEXT NOT NULL,
                        startTime TEXT NOT NULL,
                        endTime TEXT NOT NULL,
                        location TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_academic_events_userId_date ON academic_events(userId, date)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN isCompleted INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN category TEXT NOT NULL DEFAULT 'Study'"
                )

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN date TEXT NOT NULL DEFAULT '1970-01-01'"
                )

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN startTime TEXT NOT NULL DEFAULT ''"
                )

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN endTime TEXT NOT NULL DEFAULT ''"
                )

                // Give existing tasks their original creation date.
                db.execSQL(
                    """
                    UPDATE tasks
                    SET date = date(createdAt / 1000, 'unixEpoch', 'localtime')
                    """.trimIndent()
                )
            }
        }
    }
}
