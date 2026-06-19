package com.example.todoapp.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.todoapp.data.local.Task
import com.example.todoapp.data.local.TaskDatabase
import com.example.todoapp.util.NotificationHelper
import kotlinx.coroutines.runBlocking

class TasksContentProvider : ContentProvider() {

    private lateinit var database: TaskDatabase

    override fun onCreate(): Boolean {
        database = TaskDatabase.getInstance(context!!)
        NotificationHelper.createNotificationChannel(context!!)
        return true
    }

    // Чтение задач
    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        val tasks = runBlocking { database.taskDao().getAllTasksSync() }

        val columns = arrayOf(
            TasksContract.Columns.ID,
            TasksContract.Columns.TITLE,
            TasksContract.Columns.COMPLETED,
            TasksContract.Columns.USER_ID
        )
        val cursor = MatrixCursor(columns)

        tasks.forEach { task ->
            cursor.addRow(arrayOf(task.id, task.title, if (task.completed) 1 else 0, task.userId))
        }

        cursor.setNotificationUri(context!!.contentResolver, uri)
        return cursor
    }

    // Добавление задачи
    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (values == null) return null

        val title = values.getAsString(TasksContract.Columns.TITLE) ?: return null
        val completed = (values.getAsInteger(TasksContract.Columns.COMPLETED) ?: 0) == 1
        val userId = values.getAsInteger(TasksContract.Columns.USER_ID) ?: 1

        val newId = (System.currentTimeMillis() % 100000).toInt() + 20000
        val task = Task(id = newId, title = title, completed = completed, userId = userId)

        val insertedId = runBlocking { database.taskDao().insert(task) }

        // Уведомление о новой задаче через Content Provider
        NotificationHelper.showNewTaskFromProviderNotification(context!!, title)

        context!!.contentResolver.notifyChange(uri, null)
        return ContentUris.withAppendedId(TasksContract.CONTENT_URI, insertedId)
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int = 0 // Не реализуем update для упрощения

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun getType(uri: Uri): String = TasksContract.CONTENT_TYPE
}
