package com.example.smartstudy.feature.today.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.smartstudy.core.model.StudyTask
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskCard(
    task: StudyTask,
    onChecked: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = onChecked
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onEdit),
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = task.title,
                        style =
                            MaterialTheme.typography.titleMedium,
                        textDecoration =
                            if (task.completed) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                    )

                    if (task.description.isNotBlank()) {
                        Text(
                            text = task.description,
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = {
                            menuExpanded = true
                        }
                    ) {
                        Text(
                            text = "⋮",
                            style =
                                MaterialTheme.typography.headlineSmall
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = {
                            menuExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text("Редактировать")
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Удалить",
                                    color =
                                        MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(start = 12.dp),
                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.estimatedMinutes?.let {
                        formatTaskDuration(it)
                    } ?: "Время не оценено",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                task.deadlineAt?.let { deadline ->
                    val overdue =
                        !task.completed &&
                                deadline < System.currentTimeMillis()

                    Text(
                        text = if (overdue) {
                            "Просрочено: ${formatTaskDeadline(deadline)}"
                        } else {
                            "До ${formatTaskDeadline(deadline)}"
                        },
                        style =
                            MaterialTheme.typography.bodySmall,
                        color = if (overdue) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                if (task.priority == 3) {
                    Text(
                        text = "Высокий приоритет",
                        style =
                            MaterialTheme.typography.labelSmall,
                        color =
                            MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

private fun formatTaskDuration(minutes: Int): String {
    val hours = minutes / 60
    val remainder = minutes % 60

    return when {
        hours == 0 -> "$remainder мин"
        remainder == 0 -> "$hours ч"
        else -> "$hours ч $remainder мин"
    }
}

private fun formatTaskDeadline(timestamp: Long): String {
    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(
            DateTimeFormatter.ofPattern(
                "d MMMM yyyy",
                Locale.forLanguageTag("ru")
            )
        )
}