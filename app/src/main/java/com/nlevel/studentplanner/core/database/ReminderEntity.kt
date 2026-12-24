package com.nlevel.studentplanner.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["userId", "triggerAtMillis"])]
)
data class ReminderEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val targetType: String,
    val targetId: String,
    val targetTitle: String,
    val title: String,
    val message: String,
    val triggerAtMillis: Long,
    @ColumnInfo(defaultValue = "1")
    val isEnabled: Boolean = true,
    @ColumnInfo(defaultValue = "0")
    val isRead: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
