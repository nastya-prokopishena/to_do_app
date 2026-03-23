package com.example.todolist.util

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val HIDE_COMPLETED = booleanPreferencesKey("hide_completed")
        val NOTIFICATION_MINUTES = intPreferencesKey("notification_minutes")
        val VISIBLE_CATEGORIES = stringSetPreferencesKey("visible_categories")
    }

    val hideCompleted = context.dataStore.data
        .map { it[HIDE_COMPLETED] ?: false }

    val notificationMinutes = context.dataStore.data
        .map { it[NOTIFICATION_MINUTES] ?: 10 }

    val visibleCategories = context.dataStore.data
        .map { it[VISIBLE_CATEGORIES] ?: emptySet() }

    suspend fun setHideCompleted(value: Boolean) {
        context.dataStore.edit { it[HIDE_COMPLETED] = value }
    }

    suspend fun setNotificationMinutes(value: Int) {
        context.dataStore.edit { it[NOTIFICATION_MINUTES] = value }
    }

    suspend fun setVisibleCategories(value: Set<String>) {
        context.dataStore.edit { it[VISIBLE_CATEGORIES] = value }
    }
}
