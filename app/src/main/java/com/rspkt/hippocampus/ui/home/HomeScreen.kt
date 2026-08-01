package com.rspkt.hippocampus.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.rememberCoroutineScope
import com.rspkt.hippocampus.data.Todo
import com.rspkt.hippocampus.ui.AppViewModelProvider
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    onEditTodo: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    // Pantau data todo dari database secara real-time
    val homeUiState by viewModel.homeUiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Kalo kosong tampilkan pesan, kalo ada isinya pake LazyColumn biar bisa scroll
            if (homeUiState.todoList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Belum ada tugas nih!")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(homeUiState.todoList, key = { it.id }) { todo ->
                        TodoItem(
                            todo = todo,
                            onDoneChange = { isDone ->
                                // Update status checklist langsung ke database
                                coroutineScope.launch {
                                    viewModel.updateTodo(todo.copy(isDone = isDone))
                                }
                            },
                            onEditClick = { onEditTodo(todo.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TodoItem(
    todo: Todo,
    onDoneChange: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Pilih warna sesuai tingkat urgensi
    val categoryColor = when (todo.category) {
        com.rspkt.hippocampus.data.TodoCategory.LOW -> Color(0xFF4CAF50) // Hijau kalem
        com.rspkt.hippocampus.data.TodoCategory.HIGH -> Color(0xFFFFEB3B) // Kuning waspada
        com.rspkt.hippocampus.data.TodoCategory.URGENT -> Color(0xFFF44336) // Merah gawat
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Blok warna di pinggir buat penanda prioritas
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .height(IntrinsicSize.Max)
                    .background(categoryColor)
                    .align(Alignment.CenterVertically)
            ) {
                Spacer(modifier = Modifier.height(72.dp)) 
            }

            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = todo.isDone,
                    onCheckedChange = onDoneChange
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = todo.title, style = MaterialTheme.typography.titleMedium)
                    todo.description?.let {
                        Text(text = it, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = "Deadline: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(todo.deadlineDate)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
        }
    }
}
