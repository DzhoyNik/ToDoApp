package com.example.todoapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.TaskRepository
import com.example.todoapp.data.local.Task
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository(application)

    val tasks: LiveData<List<Task>> = repository.allTasks

    private val _syncStatus = MutableLiveData<String>()
    val syncStatus: LiveData<String> = _syncStatus

    fun syncTasks() {
        viewModelScope.launch {
            _syncStatus.value = "Синхронизация..."
            val success = repository.syncTasks()
            if (success) {
                val lastSync = repository.getLastSyncTime()
                val formatted = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(lastSync))
                _syncStatus.value = "Синхронизировано в $formatted"
            } else {
                _syncStatus.value = "Ошибка синхронизации"
            }
        }
    }

    fun addTask(title: String) {
        viewModelScope.launch {
            _syncStatus.value = "Добавление задачи..."
            val task = repository.addTask(title)
            _syncStatus.value = if (task != null) "Задача добавлена" else "Ошибка добавления"
        }
    }

    fun getLastSyncFormatted(): String {
        val time = repository.getLastSyncTime()
        if (time == 0L) return "Никогда"
        return SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(time))
    }
}
