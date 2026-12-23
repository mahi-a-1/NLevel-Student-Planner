package com.nlevel.studentplanner.core.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "courses",
    indices = [Index(value = ["userId", "weekday"])]
)
data class CourseEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    // ISO-8601 weekday number: Monday = 1, Sunday = 7.
    val weekday: Int,
    // 24-hour HH:mm.
    val startTime: String,
    val endTime: String,
    val classroom: String,
    val lecturer: String,
    val createdAt: Long,
    val updatedAt: Long
)
