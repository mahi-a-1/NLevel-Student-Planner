
package com.nlevel.studentplanner.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TaskEntity::class],
    version = 2,
    exportSchema = false
)
abstract class NLevelDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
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
                    SET date = date(createdAt / 1000, 'unixepoch', 'localtime')
                    """.trimIndent()
                )
            }
        }
    }
}
