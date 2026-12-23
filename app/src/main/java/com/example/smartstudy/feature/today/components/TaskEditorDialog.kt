package com.example.smartstudy.feature.today.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartstudy.core.model.EstimateSource
import com.example.smartstudy.feature.today.TaskEditorState
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorDialog(
    initialState: TaskEditorState,
    onDismiss: () -> Unit,
    onSave: (TaskEditorState) -> Unit,
    isSaving: Boolean = false,
    errorMessage: String? = null
) {
    key(initialState.taskId) {
        var title by rememberSaveable {
            mutableStateOf(initialState.title)
        }

        var description by rememberSaveable {
            mutableStateOf(initialState.description)
        }

        var priority by rememberSaveable {
            mutableIntStateOf(initialState.priority)
        }

        var estimatedMinutes by rememberSaveable {
            mutableStateOf(initialState.estimatedMinutes)
        }

        var estimateSource by rememberSaveable {
            mutableStateOf(initialState.estimateSource.name)
        }

        var deadlineAt by rememberSaveable {
            mutableStateOf(initialState.deadlineAt)
        }

        var sourceUrl by rememberSaveable {
            mutableStateOf(initialState.sourceUrl)
        }

        var durationValid by rememberSaveable {
            mutableStateOf(true)
        }

        var showDatePicker by rememberSaveable {
            mutableStateOf(false)
        }

        var showAdvanced by rememberSaveable {
            mutableStateOf(
                initialState.sourceUrl.isNotBlank() ||
                        initialState.priority != 2
            )
        }

        val editorState = initialState.copy(
            title = title,
            description = description,
            priority = priority,
            estimatedMinutes = estimatedMinutes,
            estimateSource =
                EstimateSource.valueOf(estimateSource),
            deadlineAt = deadlineAt,
            sourceUrl = sourceUrl
        )

        AlertDialog(
            onDismissRequest = {
                if (!isSaving) onDismiss()
            },

            title = {
                Text(
                    if (initialState.isEditing) {
                        "Редактирование задачи"
                    } else {
                        "Новая задача"
                    }
                )
            },

            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Название задачи") },
                        singleLine = true,
                        enabled = !isSaving
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Описание") },
                        minLines = 2,
                        maxLines = 5,
                        enabled = !isSaving
                    )

                    Text(
                        text = "Срок выполнения",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving
                    ) {
                        Text(
                            deadlineAt?.let {
                                formatDeadline(it)
                            } ?: "Выбрать дату"
                        )
                    }

                    if (deadlineAt != null) {
                        TextButton(
                            onClick = { deadlineAt = null },
                            enabled = !isSaving
                        ) {
                            Text("Убрать срок")
                        }
                    }

                    HorizontalDivider()

                    DurationPicker(
                        estimatedMinutes = estimatedMinutes,
                        onDurationChanged = { value ->
                            if (!isSaving &&
                                value != estimatedMinutes
                            ) {
                                estimatedMinutes = value

                                estimateSource = if (value == null) {
                                    EstimateSource.UNKNOWN.name
                                } else {
                                    EstimateSource.MANUAL.name
                                }
                            }
                        },
                        onValidityChanged = {
                            durationValid = it
                        },
                        enabled = !isSaving
                    )

                    if (
                        estimateSource == EstimateSource.AI.name
                    ) {
                        Text(
                            text = "Продолжительность оценена ИИ",
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider()

                    TextButton(
                        onClick = {
                            showAdvanced = !showAdvanced
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (showAdvanced) {
                                "Скрыть дополнительные параметры"
                            } else {
                                "Дополнительные параметры"
                            }
                        )
                    }

                    if (showAdvanced) {
                        OutlinedTextField(
                            value = sourceUrl,
                            onValueChange = { sourceUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Ссылка на задание")
                            },
                            placeholder = {
                                Text("https://...")
                            },
                            singleLine = true,
                            enabled = !isSaving
                        )

                        Text(
                            text = "Приоритет",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val labels = listOf(
                                "Низкий",
                                "Обычный",
                                "Высокий"
                            )

                            labels.forEachIndexed { index, label ->
                                SegmentedButton(
                                    selected = priority == index + 1,
                                    onClick = {
                                        priority = index + 1
                                    },
                                    shape =
                                        SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = labels.size
                                        ),
                                    enabled = !isSaving
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme
                                            .typography.labelSmall
                                    )
                                }
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            color =
                                MaterialTheme.colorScheme.error,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },

            confirmButton = {
                Button(
                    onClick = { onSave(editorState) },
                    enabled = editorState.isValid &&
                            durationValid &&
                            !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (initialState.isEditing) {
                                "Сохранить"
                            } else {
                                "Создать"
                            }
                        )
                    }
                }
            },

            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    enabled = !isSaving
                ) {
                    Text("Отмена")
                }
            }
        )

        if (showDatePicker) {
            val zone = ZoneId.systemDefault()

            val initialDateMillis = deadlineAt?.let {
                Instant.ofEpochMilli(it)
                    .atZone(zone)
                    .toLocalDate()
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
            }

            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = initialDateMillis
            )

            DatePickerDialog(
                onDismissRequest = {
                    showDatePicker = false
                },

                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis
                                ?.let { selectedMillis ->

                                    val selectedDate =
                                        Instant.ofEpochMilli(
                                            selectedMillis
                                        )
                                            .atZone(ZoneOffset.UTC)
                                            .toLocalDate()

                                    deadlineAt = selectedDate
                                        .plusDays(1)
                                        .atStartOfDay(zone)
                                        .toInstant()
                                        .toEpochMilli() - 1
                                }

                            showDatePicker = false
                        },
                        enabled =
                            datePickerState.selectedDateMillis != null
                    ) {
                        Text("Выбрать")
                    }
                },

                dismissButton = {
                    TextButton(
                        onClick = {
                            showDatePicker = false
                        }
                    ) {
                        Text("Отмена")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

private fun formatDeadline(timestamp: Long): String {
    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(
            DateTimeFormatter.ofPattern("dd.MM.yyyy")
        )
}