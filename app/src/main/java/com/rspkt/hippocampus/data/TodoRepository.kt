package com.rspkt.hippocampus.data

import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getAllTodosStream(): Flow<List<Todo>>
    suspend fun getTodoStream(id: Int): Todo?
    suspend fun insertTodo(todo: Todo)
    suspend fun deleteTodo(todo: Todo)
    suspend fun updateTodo(todo: Todo)
    
    // Fitur Log Koneksi
    fun getLatestConnectionLogs(): Flow<List<ConnectionLog>>
    suspend fun insertConnectionLog(log: ConnectionLog)
}

class OfflineTodoRepository(
    private val todoDao: TodoDao,
    private val connectionLogDao: ConnectionLogDao
) : TodoRepository {
    override fun getAllTodosStream(): Flow<List<Todo>> = todoDao.getAllTodos()
    override suspend fun getTodoStream(id: Int): Todo? = todoDao.getTodoById(id)
    override suspend fun insertTodo(todo: Todo) = todoDao.insertTodo(todo)
    override suspend fun deleteTodo(todo: Todo) = todoDao.deleteTodo(todo)
    override suspend fun updateTodo(todo: Todo) = todoDao.updateTodo(todo)

    override fun getLatestConnectionLogs(): Flow<List<ConnectionLog>> = connectionLogDao.getLatestLogs()
    override suspend fun insertConnectionLog(log: ConnectionLog) = connectionLogDao.insertLog(log)
}

