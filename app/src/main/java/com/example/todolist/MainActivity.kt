package com.example.todolist

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todolist.ui.SettingsScreen
import com.example.todolist.ui.TaskDetailScreen
import com.example.todolist.ui.TaskEditScreen
import com.example.todolist.ui.TaskListScreen
import com.example.todolist.ui.theme.ToDoListTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel()

        setContent {
            ToDoListTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    val startTaskId = intent.getIntExtra("taskId", -1)

                    NavHost(
                        navController = navController,
                        startDestination = "list"
                    ) {

                        composable("list") {
                            TaskListScreen(navController)
                        }

                        composable("detail/{taskId}") {
                            TaskDetailScreen(
                                taskId = it.arguments!!.getString("taskId")!!.toInt(),
                                navController = navController
                            )
                        }

                        composable("edit/{taskId}") {
                            TaskEditScreen(
                                taskId = it.arguments!!.getString("taskId")!!.toInt(),
                                navController = navController
                            )
                        }

                        composable("settings") {
                            SettingsScreen(navController)
                        }
                    }

                    if (startTaskId != -1) {
                        navController.navigate("detail/$startTaskId")
                    }
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "tasks_channel",
                "Tasks",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}
