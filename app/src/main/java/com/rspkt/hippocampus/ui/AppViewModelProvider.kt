package com.rspkt.hippocampus.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.work.WorkManager
import com.rspkt.hippocampus.TodoApplication
import com.rspkt.hippocampus.ui.about.AboutViewModel
import com.rspkt.hippocampus.ui.home.HomeViewModel
import com.rspkt.hippocampus.ui.todo.TodoEntryViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AboutViewModel(todoApplication().container.todoRepository)
        }
        initializer {
            HomeViewModel(
                todoApplication().container.todoRepository,
                todoApplication().container.userPreferencesRepository
            )
        }
        initializer {
            TodoEntryViewModel(
                todoApplication().container.todoRepository,
                WorkManager.getInstance(todoApplication())
            )
        }
    }
}

fun CreationExtras.todoApplication(): TodoApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as TodoApplication)
