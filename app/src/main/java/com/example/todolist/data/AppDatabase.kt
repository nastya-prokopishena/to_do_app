package com.example.todolist.data

import android.content.Context
import androidx.room.*
import androidx.room.RoomDatabase

@Database(entities = [Task::class], version = 3, exportSchema = false)
@TypeConverters(
    LocalDateTimeConverter::class,
    AttachmentsConverter::class
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todo_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
