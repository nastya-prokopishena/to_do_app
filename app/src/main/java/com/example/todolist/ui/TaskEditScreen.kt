package com.example.todolist.ui

import android.app.Application
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.todolist.data.Task
import com.example.todolist.data.TaskCategory
import com.example.todolist.util.AttachmentUtils
import com.example.todolist.viewmodel.TaskViewModel
import java.time.*
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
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

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TaskCategory.OTHER) }
    var notify by remember { mutableStateOf(true) }
    var attachments by remember { mutableStateOf<List<String>>(emptyList()) }
    var dueDateTime by remember { mutableStateOf<LocalDateTime?>(null) }

    LaunchedEffect(taskId, tasks) {
        if (taskId != 0) {
            tasks.firstOrNull { it.id == taskId }?.let {
                title = it.title
                description = it.description
                category = it.category
                notify = it.notificationEnabled
                attachments = it.attachments
                dueDateTime = it.dueDateTime
            }
        }
    }

    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val path = AttachmentUtils.copyToInternalStorage(context, uri)
            if (path.isNotBlank()) attachments = attachments + path
        }
    }

    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (taskId == 0) "New Task" else "Edit Task") },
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
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // CATEGORY DROPDOWN
            var expanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = category.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    TaskCategory.entries.forEach {
                        DropdownMenuItem(
                            text = { Text(it.name) },
                            onClick = {
                                category = it
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(onClick = { showDatePicker = true }) {
                Text(
                    dueDateTime?.let { "Deadline: ${it.format(formatter)}" }
                        ?: "Set deadline"
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                Text("Add attachment")
            }

            if (attachments.isNotEmpty()) {
                LazyColumn {
                    items(attachments) { path ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                path.substringAfterLast("/"),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        AttachmentUtils.openFile(context, path)
                                    }
                            )
                            IconButton(onClick = {
                                AttachmentUtils.deleteFile(path)
                                attachments = attachments - path
                            }) {
                                Icon(Icons.Default.Delete, null)
                            }
                        }
                    }
                }
            }

            Row {
                Checkbox(checked = notify, onCheckedChange = { notify = it })
                Text("Enable notification")
            }

            Spacer(Modifier.height(16.dp))

            Button(
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val task = Task(
                        id = taskId,
                        title = title,
                        description = description,
                        dueDateTime = dueDateTime,
                        notificationEnabled = notify,
                        category = category,
                        attachments = attachments
                    )
                    if (taskId == 0) vm.insert(task) else vm.update(task)
                    navController.popBackStack()
                }
            ) {
                Text("Save")
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis ?: return@TextButton
                    val date = Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()

                    val now = LocalTime.now()
                    TimePickerDialog(
                        context,
                        { _, h, m ->
                            dueDateTime = LocalDateTime.of(date, LocalTime.of(h, m))
                        },
                        now.hour,
                        now.minute,
                        true
                    ).show()

                    showDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
