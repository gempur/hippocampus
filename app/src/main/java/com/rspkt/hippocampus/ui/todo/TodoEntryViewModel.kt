package com.rspkt.hippocampus.ui.todo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.rspkt.hippocampus.data.Todo
import com.rspkt.hippocampus.data.TodoCategory
import com.rspkt.hippocampus.data.TodoRepository
import com.rspkt.hippocampus.worker.ReminderWorker
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.TimeUnit

class TodoEntryViewModel(
    private val todoRepository: TodoRepository,
    private val workManager: WorkManager
) : ViewModel() {

    // State utama buat nampung data inputan user di layar entry
    var todoUiState by mutableStateOf(TodoUiState())
        private set

    // Buat tarik data todo lama kalo lagi mode edit
    fun loadTodo(todoId: Int) {
        viewModelScope.launch {
            todoRepository.getTodoStream(todoId)?.let {
                todoUiState = TodoUiState(todoDetails = it.toTodoDetails(), isEntryValid = true)
            }
        }
    }

    // Update state tiap kali user ngetik atau ganti opsi di UI
    fun updateUiState(todoDetails: TodoDetails) {
        todoUiState = TodoUiState(todoDetails = todoDetails, isEntryValid = validateInput(todoDetails))
    }

    // Proses simpan data ke DB plus pasang alarm reminder
    suspend fun saveTodo() {
        if (validateInput(todoUiState.todoDetails)) {
            val todo = todoUiState.todoDetails.toTodo()
            todoRepository.insertTodo(todo)
            scheduleReminder(todo)
        }
    }

    // Atur jadwal kapan notifikasi reminder harus muncul via WorkManager
    private fun scheduleReminder(todo: Todo) {
        if (todo.reminderMinutesBefore > 0) {
            val reminderTimeMillis = todo.deadlineDate.time - (todo.reminderMinutesBefore * 60 * 1000)
            val delay = reminderTimeMillis - System.currentTimeMillis()

            if (delay > 0) {
                val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(
                        Data.Builder()
                            .putString("todo_title", todo.title)
                            .putInt("todo_id", todo.id)
                            .build()
                    )
                    .build()
                workManager.enqueue(workRequest)
            }
        }
    }

    // Pastiin inputan minimal ada judul sama deadline
    private fun validateInput(uiState: TodoDetails = todoUiState.todoDetails): Boolean {
        return with(uiState) {
            title.isNotBlank() && deadlineDate != null
        }
    }
}

data class TodoUiState(
    val todoDetails: TodoDetails = TodoDetails(),
    val isEntryValid: Boolean = false
)

data class TodoDetails(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val setDate: Date = Date(),
    val deadlineDate: Date? = null,
    val reminderMinutesBefore: Int = 0,
    val category: TodoCategory = TodoCategory.LOW,
    val isDone: Boolean = false
)

fun TodoDetails.toTodo(): Todo = Todo(
    id = id,
    title = title,
    description = description.takeIf { it.isNotBlank() },
    setDate = setDate,
    deadlineDate = deadlineDate ?: Date(),
    reminderMinutesBefore = reminderMinutesBefore,
    category = category,
    isDone = isDone
)

fun Todo.toTodoDetails(): TodoDetails = TodoDetails(
    id = id,
    title = title,
    description = description ?: "",
    setDate = setDate,
    deadlineDate = deadlineDate,
    reminderMinutesBefore = reminderMinutesBefore,
    category = category,
    isDone = isDone
)
