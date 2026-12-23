package com.example.smartstudy.feature.today

data class TaskEditorUiState(
    val initialState: TaskEditorState,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)