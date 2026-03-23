package com.example.todolist.ui

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.todolist.viewmodel.SettingsViewModel
import com.example.todolist.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    navController: NavController
) {
    val context = LocalContext.current

    val taskVm: TaskViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(
            context.applicationContext as Application
        )
    )

    val settingsVm: SettingsViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(
            context.applicationContext as Application
        )
    )

    val tasks by taskVm.tasks.collectAsState(initial = emptyList())
    val hideCompleted by settingsVm.hideCompleted.collectAsState()
    val visibleCategories by settingsVm.visibleCategories.collectAsState()

    var search by remember { mutableStateOf("") }

    val filteredTasks = tasks
        .filter { task ->
            (!hideCompleted || !task.isCompleted)
        }
        .filter { task ->
            visibleCategories.isEmpty() || visibleCategories.contains(task.category.name)
        }
        .filter { task ->
            task.title.contains(search, ignoreCase = true)
        }
        .sortedBy { it.dueDateTime } // найтерміновіші зверху

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tasks") },
                actions = {
                    IconButton(onClick = {
                        navController.navigate("settings")
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate("edit/0")
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add task")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            LazyColumn {
                items(filteredTasks) { task ->
                    TaskItem(
                        task = task,
                        onClick = {
                            navController.navigate("detail/${task.id}")
                        },
                        onToggleCompleted = { taskVm.update(it) },
                        onDelete = { taskVm.delete(it) }
                    )
                }
            }
        }
    }
}
