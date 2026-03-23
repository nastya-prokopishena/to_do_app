package com.example.todolist.util

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.todolist.MainActivity
import com.example.todolist.R

class NotificationWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        val taskId = inputData.getInt("taskId", -1)
        val taskTitle = inputData.getString("taskTitle") ?: "Task reminder"

        if (taskId == -1) return Result.failure()

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            putExtra("taskId", taskId)
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val manager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        val notification = NotificationCompat.Builder(applicationContext, "tasks_channel")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Upcoming task")
            .setContentText(taskTitle)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(taskId, notification)

        return Result.success()
    }
}
