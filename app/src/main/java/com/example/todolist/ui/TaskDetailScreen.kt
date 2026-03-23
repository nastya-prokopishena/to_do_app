package com.example.todolist.ui

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.todolist.util.AttachmentUtils
import com.example.todolist.viewmodel.TaskViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: Int,
    navController: NavController
) {
    val context = LocalContext.current
    val vm: TaskViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(
            context.applicationContext as Application
        )
    )

    val tasks by vm.tasks.collectAsState(initial = emptyList())
    val task = tasks.firstOrNull { it.id == taskId } ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task details") },

                navigationIcon = {
                    IconButton(
                        onClick = {
                            val popped = navController.popBackStack()
                            if (!popped) {
                                navController.navigate("list") {
                                    popUpTo(0)
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },

                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate("edit/${task.id}")
                        }
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(task.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))

            Text(task.description)

            Spacer(Modifier.height(12.dp))

            task.dueDateTime?.let {
                Text(
                    "Deadline: ${
                        it.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                    }"
                )
            }

            Text("Category: ${task.category.name}")
            Text("Completed: ${task.isCompleted}")

            Spacer(Modifier.height(16.dp))

            if (task.attachments.isNotEmpty()) {
                Text("Attachments:", style = MaterialTheme.typography.titleMedium)

                LazyColumn {
                    items(task.attachments) { path ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    AttachmentUtils.openFile(context, path)
                                }
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "📎 ${path.substringAfterLast("/")}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
