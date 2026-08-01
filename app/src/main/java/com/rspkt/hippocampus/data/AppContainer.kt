package com.rspkt.hippocampus.data

import android.content.Context

interface AppContainer {
    val todoRepository: TodoRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val todoRepository: TodoRepository by lazy {
        val database = TodoDatabase.getDatabase(context)
        OfflineTodoRepository(database.todoDao(), database.connectionLogDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }
}
