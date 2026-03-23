package com.example.todolist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.Task
import com.example.todolist.repository.TaskRepository
import com.example.todolist.util.NotificationHelper
import com.example.todolist.util.SettingsDataStore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        TaskRepository(AppDatabase.getDatabase(application).taskDao())

    private val settings = SettingsDataStore(application)

    private val allTasks = repository.allTasks

    /** ПОВНІСТЮ ФІЛЬТРОВАНИЙ + ВІДСОРТОВАНИЙ СПИСОК */
    val tasks: StateFlow<List<Task>> =
        combine(
            allTasks,
            settings.hideCompleted,
            settings.visibleCategories
        ) { tasks, hideCompleted, visibleCategories ->

            tasks
                // hide completed
                .filter { task ->
                    !hideCompleted || !task.isCompleted
                }
                // visible categories
                .filter { task ->
                    visibleCategories.isEmpty() ||
                            visibleCategories.contains(task.category.name)
                }
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun insert(task: Task) = viewModelScope.launch {
        repository.insertTask(task)
        rescheduleNotification(task)
    }

    fun update(task: Task) = viewModelScope.launch {
        repository.updateTask(task)
        rescheduleNotification(task)
    }

    fun delete(task: Task) = viewModelScope.launch {
        repository.deleteTask(task)
        NotificationHelper.cancelNotification(getApplication(), task.id)
    }

    /** Перерахунок нотифікації з актуальними settings */
    private suspend fun rescheduleNotification(task: Task) {
        NotificationHelper.cancelNotification(getApplication(), task.id)

        val minutesBefore = settings.notificationMinutes.first()

        NotificationHelper.scheduleNotification(
            getApplication(),
            task,
            minutesBefore
        )
    }
}
