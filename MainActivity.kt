package com.example.todo.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todo.data.TodoDatabase
import com.example.todo.data.TodoRepository
import androidx.compose.material3.TopAppBar
import java.util.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete

class MainActivity : ComponentActivity() {

    private val viewModel: TodoViewModel by viewModels {
        val dao = TodoDatabase.getDatabase(applicationContext).todoDao()
        val repository = TodoRepository(dao)
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return TodoViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ToDoApp(viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToDoApp(viewModel: TodoViewModel) {
    var newTask by remember { mutableStateOf("") }
    val todos by viewModel.todos.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("To-Do List") }) }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .padding(16.dp)) {

            Row(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = newTask,
                    onValueChange = { newTask = it },
                    placeholder = { Text("New task") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (newTask.isNotBlank()) {
                        viewModel.addTodo(newTask)
                        newTask = ""
                    }
                }) { Text("Add") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(todos) { todo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row {
                            Checkbox(
                                checked = todo.isDone,
                                onCheckedChange = {
                                    viewModel.updateTodo(todo.copy(isDone = it))
                                }
                            )
                            Text(todo.task, modifier = Modifier.padding(start = 8.dp))
                        }
                        IconButton(onClick = { viewModel.deleteTodo(todo) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }
}