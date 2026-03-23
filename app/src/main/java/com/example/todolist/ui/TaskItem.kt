package com.example.todolist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.todolist.data.Task
import java.time.format.DateTimeFormatter

@Composable
fun TaskItem(
    task: Task,
    onClick: () -> Unit,
    onToggleCompleted: (Task) -> Unit,
    onDelete: (Task) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { checked ->
                onToggleCompleted(task.copy(isCompleted = checked))
            }
        )

        Column(modifier = Modifier.weight(1f)) {

            Text(
                text = task.title,
                style = if (task.isCompleted)
                    MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = TextDecoration.LineThrough
                    )
                else MaterialTheme.typography.bodyLarge
            )

            task.dueDateTime?.let {
                Text(
                    "Due: ${it.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                "Category: ${task.category.name}",
                style = MaterialTheme.typography.bodySmall
            )

            if (task.attachments.isNotEmpty()) {
                Text(
                    text = "📎 ${task.attachments.size} attachment(s)",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        IconButton(
            onClick = {
                onDelete(task)
            }
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete")
        }
    }
}
