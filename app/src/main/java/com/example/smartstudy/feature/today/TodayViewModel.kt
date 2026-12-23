package com.example.smartstudy.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartstudy.core.model.StudyTask
import com.example.smartstudy.domain.repository.TaskRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class TodayViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TodayUiState(isLoading = true)
    )

    val uiState: StateFlow<TodayUiState> =
        _uiState.asStateFlow()

    init {
        observeTasks()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            repository.observeAllTasks()
                .catch { error ->
                    if (error is CancellationException) {
                        throw error
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage =
                                "Не удалось загрузить задачи"
                        )
                    }
                }
                .collect { tasks ->
                    _uiState.update {
                        it.copy(
                            tasks = tasks,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun createTask(title: String) {
        executeOperation {
            repository.createTask(
                StudyTask(
                    id = UUID.randomUUID().toString(),
                    title = title
                )
            )
        }
    }

    fun setTaskCompleted(
        taskId: String,
        completed: Boolean
    ) {
        executeOperation {
            check(
                repository.setTaskCompleted(
                    taskId,
                    completed
                )
            ) {
                "Задача не найдена"
            }
        }
    }

    fun deleteTask(taskId: String) {
        executeOperation {
            check(repository.deleteTask(taskId)) {
                "Задача не найдена"
            }
        }
    }


    fun saveTask(editorState: TaskEditorState) {
        executeOperation {
            require(editorState.isValid)

            if (editorState.isEditing) {
                val taskId = requireNotNull(
                    editorState.taskId
                )

                val existingTask = checkNotNull(
                    repository.getTaskById(taskId)
                ) {
                    "Task not found"
                }

                val updatedTask = editorState.toTask(
                    existingTask
                )

                check(repository.updateTask(updatedTask)) {
                    "Task not found"
                }
            } else {
                repository.createTask(
                    editorState.toTask()
                )
            }
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    private fun executeOperation(
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                operation()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = when (error) {
                            is IllegalArgumentException ->
                                "Проверь данные задачи"
                            else ->
                                "Не удалось выполнить операцию"
                        }
                    )
                }
            }
        }
    }
}