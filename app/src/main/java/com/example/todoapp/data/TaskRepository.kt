package com.example.todoapp.data

import android.content.Context
import android.content.SharedPreferences
import com.example.todoapp.data.local.Task
import com.example.todoapp.data.local.TaskDatabase
import com.example.todoapp.data.remote.RetrofitClient
import com.example.todoapp.data.remote.TodoDto

class TaskRepository(context: Context) {

    private val dao = TaskDatabase.getInstance(context).taskDao()
    private val api = RetrofitClient.apiService
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)

    val allTasks = dao.getAllTasks()

    // Синхронизация: загружаем первые 20 задач с сервера и сохраняем локально
    suspend fun syncTasks(): Boolean {
        return try {
            val remoteTasks = api.getTodos().take(20)
            val localTasks = remoteTasks.map { it.toTask() }
            dao.insertAll(localTasks)
            saveLastSyncTime(System.currentTimeMillis())
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun addTask(title: String): Task? {
        return try {
            val dto = TodoDto(id = 0, userId = 1, title = title, completed = false)
            val response = api.createTodo(dto)
            // jsonplaceholder всегда возвращает id=201, генерируем уникальный локально
            val localId = (System.currentTimeMillis() % 100000).toInt() + 10000
            val task = Task(id = localId, title = response.title, completed = false)
            dao.insert(task)
            task
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getAllTasksSync(): List<Task> = dao.getAllTasksSync()

    suspend fun insertTask(task: Task) = dao.insert(task)

    fun getLastSyncTime(): Long = prefs.getLong("last_sync_time", 0L)

    private fun saveLastSyncTime(time: Long) {
        prefs.edit().putLong("last_sync_time", time).apply()
    }

    private fun TodoDto.toTask() = Task(
        id = id,
        title = title,
        completed = completed,
        userId = userId
    )
}
