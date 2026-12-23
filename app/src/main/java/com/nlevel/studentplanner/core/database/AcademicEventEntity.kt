package com.nlevel.studentplanner.core.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "academic_events",
    indices = [Index(value = ["userId", "date"])]
)
data class AcademicEventEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    // Format: yyyy-MM-dd.
    val date: String,
    // 24-hour HH:mm.
    val startTime: String,
    val endTime: String,
    val location: String,
    val createdAt: Long,
    val updatedAt: Long
)
