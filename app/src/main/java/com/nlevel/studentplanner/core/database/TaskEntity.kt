
package com.nlevel.studentplanner.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(

    @PrimaryKey
    val id: String,

    val userId: String,

    val title: String,

    val description: String,

    val category: String = "Study",

    // Format: yyyy-MM-dd
    val date: String = "1970-01-01",

    // Format: HH:mm (24-hour)
    val startTime: String = "",

    val endTime: String = "",

    @ColumnInfo(defaultValue = "0")
    val isCompleted: Boolean = false,

    val createdAt: Long,

    val updatedAt: Long,

    val isSynced: Boolean = false,

    val isDeleted: Boolean = false
)
