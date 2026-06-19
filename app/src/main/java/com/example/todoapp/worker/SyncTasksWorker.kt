package com.example.todoapp.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.todoapp.data.TaskRepository
import com.example.todoapp.util.NotificationHelper

class SyncTasksWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = TaskRepository(applicationContext)

        return try {
            val success = repository.syncTasks()
            if (success) {
                val tasks = repository.getAllTasksSync()
                NotificationHelper.showSyncCompletedNotification(applicationContext, tasks.size)
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "SyncTasksWorker"
        const val ONE_TIME_WORK_NAME = "SyncTasksWorkerOneTime"
    }
}
