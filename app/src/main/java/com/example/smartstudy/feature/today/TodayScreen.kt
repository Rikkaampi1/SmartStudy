package com.example.smartstudy.feature.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.smartstudy.ui.theme.SmartSpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    state: TodayUiState,
    onTaskChecked: (String, Boolean) -> Unit,
    onTaskCreated: (String) -> Unit,
    onTaskDeleted: (String) -> Unit,
    onErrorDismissed: () -> Unit
) {
    var showCreateDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var taskTitle by rememberSaveable {
        mutableStateOf("")
    }

    var taskToDelete by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val date = LocalDate.now().format(
        DateTimeFormatter.ofPattern(
            "d MMMM, EEEE",
            Locale.forLanguageTag("ru")
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = SmartSpacing.ExtraLarge),
        verticalArrangement =
            Arrangement.spacedBy(SmartSpacing.Large),
        contentPadding =
            PaddingValues(vertical = SmartSpacing.Large)
    ) {
        item {
            Text(
                text = date,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Твой учебный день",
                style =
                    MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier =
                        Modifier.padding(SmartSpacing.ExtraLarge),
                    verticalArrangement =
                        Arrangement.spacedBy(SmartSpacing.Medium)
                ) {
                    Text("ПРОГРЕСС ЗАДАЧ")

                    Text(
                        text = "${state.progressPercent}%",
                        style =
                            MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "${state.completedCount} из " +
                                "${state.totalCount} задач выполнено"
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
                    style =
                        MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        showCreateDialog = true
                    }
                ) {
                    Text("+ Задача")
                }
            }
        }

        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (state.tasks.isEmpty()) {
            item {
                Text(
                    text = "Пока нет задач. Создай первую!",
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(
            items = state.tasks,
            key = { it.id }
        ) { task ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SmartSpacing.Medium),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = task.title,
                            fontWeight = FontWeight.Medium,
                            textDecoration =
                                if (task.completed) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                }
                        )

                        Text(
                            text = task.estimatedMinutes?.let {
                                "$it мин"
                            } ?: "Время не оценено",
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                        )
                    }

                    Checkbox(
                        checked = task.completed,
                        onCheckedChange = {
                            onTaskChecked(task.id, it)
                        }
                    )

                    TextButton(
                        onClick = {
                            taskToDelete = task.id
                        }
                    ) {
                        Text("Удалить")
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                taskTitle = ""
            },
            title = {
                Text("Новая задача")
            },
            text = {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = {
                        taskTitle = it
                    },
                    label = {
                        Text("Название задачи")
                    },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    enabled = taskTitle.isNotBlank(),
                    onClick = {
                        onTaskCreated(taskTitle.trim())
                        taskTitle = ""
                        showCreateDialog = false
                    }
                ) {
                    Text("Создать")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        taskTitle = ""
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    taskToDelete?.let { taskId ->
        AlertDialog(
            onDismissRequest = {
                taskToDelete = null
            },
            title = {
                Text("Удалить задачу?")
            },
            text = {
                Text("Это действие нельзя отменить.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTaskDeleted(taskId)
                        taskToDelete = null
                    }
                ) {
                    Text(
                        text = "Удалить",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        taskToDelete = null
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