package com.example.todolist.viewmodel

import android.app.Application
import androidx.datastore.preferences.core.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.util.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = SettingsDataStore(application)

    val hideCompleted = dataStore.hideCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val notificationMinutes = dataStore.notificationMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 10)

    val visibleCategories = dataStore.visibleCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun setHideCompleted(value: Boolean) = viewModelScope.launch {
        dataStore.setHideCompleted(value)
    }

    fun setNotificationMinutes(value: Int) = viewModelScope.launch {
        dataStore.setNotificationMinutes(value)
    }

    fun setVisibleCategories(value: Set<String>) = viewModelScope.launch {
        dataStore.setVisibleCategories(value)
    }
}
