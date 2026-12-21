package com.example.smartstudy.feature.today

import androidx.lifecycle.ViewModel
import com.example.smartstudy.core.model.StudyTask
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TodayViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        TodayUiState(
            tasks = listOf(
                StudyTask(
                    id = "1",
                    title = "DevOps — анализ требований",
                    time = "12:00–13:30"
                ),
                StudyTask(
                    id = "2",
                    title = "Разработка SmartStudy",
                    time = "15:00–17:00"
                ),
                StudyTask(
                    id = "3",
                    title = "Изучение Kotlin",
                    time = "18:00–19:00"
                )
            )
        )
    )

    val uiState: StateFlow<TodayUiState> =
        _uiState.asStateFlow()

    fun setTaskCompleted(
        taskId: String,
        completed: Boolean
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                tasks = currentState.tasks.map { task ->
                    if (task.id == taskId) {
                        task.copy(completed = completed)
                    } else {
                        task
                    }
                }
            )
        }
    }
}