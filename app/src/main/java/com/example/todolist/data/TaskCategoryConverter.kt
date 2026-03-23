package com.example.todolist.data

import androidx.room.TypeConverter

class TaskCategoryConverter {
    @TypeConverter
    fun fromCategory(category: TaskCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): TaskCategory =
        TaskCategory.valueOf(value)
}
