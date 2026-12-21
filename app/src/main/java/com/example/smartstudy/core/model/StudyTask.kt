package com.example.smartstudy.core.model

data class StudyTask(
    val id: String,
    val title: String,
    val time: String,
    val completed: Boolean = false
)