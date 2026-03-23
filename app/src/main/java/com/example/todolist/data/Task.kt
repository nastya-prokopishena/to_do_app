package com.example.todolist.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    val title: String,
    val description: String = "",

    val createdAt: LocalDateTime = LocalDateTime.now(),
    val dueDateTime: LocalDateTime? = null,

    val isCompleted: Boolean = false,

    val notificationEnabled: Boolean = true,
    val category: TaskCategory = TaskCategory.OTHER,

    val attachments: List<String> = emptyList())
