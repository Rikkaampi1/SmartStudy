package com.example.smartstudy.core.model

data class StudyTask(
    val id: String,
    val title: String,
    val time: String = "",
    val completed: Boolean = false,
    val description: String = "",
    val priority: Int = 2,
    val estimatedMinutes: Int? = null,
    val deadlineAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val estimateSource: EstimateSource = EstimateSource.UNKNOWN,
    val sourceUrl: String? = null
)