package com.example.todolist.ui

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.todolist.data.TaskCategory
import com.example.todolist.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {

    val context = LocalContext.current
    val vm: SettingsViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(
            context.applicationContext as Application
        )
    )

    val hideCompleted by vm.hideCompleted.collectAsState()
    val notificationMinutes by vm.notificationMinutes.collectAsState()
    val visibleCategories by vm.visibleCategories.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = hideCompleted,
                    onCheckedChange = { vm.setHideCompleted(it) }
                )
                Text("Hide completed tasks")
            }

            OutlinedTextField(
                value = notificationMinutes.toString(),
                onValueChange = {
                    it.toIntOrNull()?.let(vm::setNotificationMinutes)
                },
                label = { Text("Notification time (minutes)") }
            )

            Text("Visible categories")

            TaskCategory.entries.forEach { category ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = visibleCategories.contains(category.name),
                        onCheckedChange = { checked ->
                            val updated =
                                if (checked) visibleCategories + category.name
                                else visibleCategories - category.name
                            vm.setVisibleCategories(updated)
                        }
                    )
                    Text(category.name)
                }
            }
        }
    }
}
