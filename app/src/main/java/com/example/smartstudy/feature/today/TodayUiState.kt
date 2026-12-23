package com.example.smartstudy.feature.today

import com.example.smartstudy.core.model.StudyTask

data class TodayUiState(
    val tasks: List<StudyTask> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val completedCount: Int
        get() = tasks.count { it.completed }

    val totalCount: Int
        get() = tasks.size

    val progress: Float
        get() = if (tasks.isEmpty()) {
            0f
        } else {
            completedCount.toFloat() / totalCount
        }

    val progressPercent: Int
        get() = (progress * 100).toInt()
}