package com.example.todolist.util

import android.content.Context
import androidx.work.*
import com.example.todolist.data.Task
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object NotificationHelper {

    fun scheduleNotification(
        context: Context,
        task: Task,
        minutesBefore: Int
    ) {
        if (!task.notificationEnabled) return
        if (task.isCompleted) return

        val due = task.dueDateTime ?: return

        val triggerTime = due.minusMinutes(minutesBefore.toLong())
        val delayMillis = Duration.between(
            LocalDateTime.now(),
            triggerTime
        ).toMillis()

        // якщо час уже минув або менше 30 секунд — не планується
        if (delayMillis < 30_000) return

        val request = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    "taskId" to task.id,
                    "taskTitle" to task.title
                )
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "task_notification_${task.id}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelNotification(context: Context, taskId: Int) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("task_notification_$taskId")
    }
}
