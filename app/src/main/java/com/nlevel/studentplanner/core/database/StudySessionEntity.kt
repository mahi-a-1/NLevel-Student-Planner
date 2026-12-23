package com.nlevel.studentplanner.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_sessions",
    indices = [Index(value = ["userId", "date"])]
)
data class StudySessionEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val subject: String,
    // Format: yyyy-MM-dd.
    val date: String,
    // 24-hour HH:mm.
    val startTime: String,
    val durationMinutes: Int,
    val goal: String,
    @ColumnInfo(defaultValue = "0")
    val isCompleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
