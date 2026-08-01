package com.rspkt.hippocampus.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String?,
    val setDate: Date = Date(),
    val deadlineDate: Date,
    val reminderMinutesBefore: Int, // X minutes before deadline
    val category: TodoCategory,
    val isDone: Boolean = false
)

enum class TodoCategory {
    LOW, HIGH, URGENT
}

@Entity(tableName = "connection_logs")
data class ConnectionLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timestamp: Date = Date(),
    val event: String
)

