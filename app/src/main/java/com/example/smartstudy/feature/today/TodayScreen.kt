package com.example.smartstudy.feature.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartstudy.core.model.StudyTask
import com.example.smartstudy.feature.today.components.TaskCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    state: TodayUiState,
    onTaskChecked: (String, Boolean) -> Unit,
    onCreateTask: () -> Unit,
    onEditTask: (StudyTask) -> Unit,
    onTaskDeleted: (String) -> Unit,
    onErrorDismissed: () -> Unit
) {
    var taskToDeleteId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val taskToDelete = state.tasks.find {
        it.id == taskToDeleteId
    }

    val today = LocalDate.now().format(
        DateTimeFormatter.ofPattern(
            "EEEE, d MMMM",
            Locale.forLanguageTag("ru")
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 16.dp
        ),
        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = today.replaceFirstChar {
                        it.uppercase()
                    },
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Твой учебный день",
                    style =
                        MaterialTheme.typography.headlineMedium
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ПРОГРЕСС ЗАДАЧ",
                        style =
                            MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = "${state.progressPercent}%",
                        style =
                            MaterialTheme.typography.displaySmall,
                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "${state.completedCount} из " +
                                "${state.totalCount} задач выполнено",
                        style =
                            MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Мои задачи",
                    modifier = Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.titleLarge
                )

                Button(
                    onClick = onCreateTask
                ) {
                    Text("+ Задача")
                }
            }
        }

        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (state.tasks.isEmpty()) {
            item {
                Text(
                    text = "Пока нет задач. Создай первую!",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(
                items = state.tasks,
                key = { it.id }
            ) { task ->
                TaskCard(
                    task = task,
                    onChecked = { checked ->
                        onTaskChecked(task.id, checked)
                    },
                    onEdit = {
                        onEditTask(task)
                    },
                    onDelete = {
                        taskToDeleteId = task.id
                    }
                )
            }
        }
    }

    if (taskToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                taskToDeleteId = null
            },
            title = {
                Text("Удалить задачу?")
            },
            text = {
                Text(
                    "Задача «${taskToDelete.title}» " +
                            "будет удалена."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTaskDeleted(taskToDelete.id)
                        taskToDeleteId = null
                    }
                ) {
                    Text(
                        text = "Удалить",
                        color =
                            MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        taskToDeleteId = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    state.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = onErrorDismissed,
            title = {
                Text("Ошибка")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = onErrorDismissed
                ) {
                    Text("OK")
                }
            }
        )
    }
}