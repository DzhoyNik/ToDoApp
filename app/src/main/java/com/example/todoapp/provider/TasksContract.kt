package com.example.todoapp.provider

import android.net.Uri

object TasksContract {

    const val AUTHORITY = "com.example.todoapp.provider"
    const val PATH_TASKS = "tasks"

    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_TASKS")

    const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_TASKS"
    const val CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_TASKS"

    object Columns {
        const val ID = "id"
        const val TITLE = "title"
        const val COMPLETED = "completed"
        const val USER_ID = "userId"
    }
}
