package com.example.todoapp.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.example.todoapp.R

object NotificationHelper {

    const val CHANNEL_ID = "todo_channel"
    private const val SYNC_NOTIFICATION_ID = 1001
    private const val NEW_TASK_NOTIFICATION_ID = 1002

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "To-Do уведомления",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Уведомления о синхронизации и новых задачах"
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun showSyncCompletedNotification(context: Context, taskCount: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Синхронизация завершена")
            .setContentText("Загружено задач: $taskCount")
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        manager.notify(SYNC_NOTIFICATION_ID, notification)
    }

    fun showNewTaskFromProviderNotification(context: Context, taskTitle: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Новая задача добавлена")
            .setContentText("Через внешнее приложение: \"$taskTitle\"")
            .setSmallIcon(android.R.drawable.ic_input_add)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        manager.notify(NEW_TASK_NOTIFICATION_ID, notification)
    }
}
