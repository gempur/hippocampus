package com.rspkt.hippocampus.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rspkt.hippocampus.data.Todo
import com.rspkt.hippocampus.data.TodoRepository
import com.rspkt.hippocampus.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val todoList: List<Todo> = listOf(),
    val userName: String? = null
)

class HomeViewModel(
    private val todoRepository: TodoRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val homeUiState: StateFlow<HomeUiState> =
        todoRepository.getAllTodosStream().map { HomeUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = HomeUiState()
            )

    val userName: StateFlow<String?> = userPreferencesRepository.userName
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = null
        )

    fun saveUserName(name: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveUserName(name)
        }
    }

    suspend fun updateTodo(todo: Todo) {
        todoRepository.updateTodo(todo)
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}
