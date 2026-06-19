package com.example.todoapp.data.remote

import retrofit2.http.*

data class TodoDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val completed: Boolean
)

interface TodoApiService {

    @GET("todos")
    suspend fun getTodos(): List<TodoDto>

    @POST("todos")
    suspend fun createTodo(@Body todo: TodoDto): TodoDto
}
