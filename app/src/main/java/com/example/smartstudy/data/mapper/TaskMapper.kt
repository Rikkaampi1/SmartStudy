package com.example.smartstudy.data.mapper

import com.example.smartstudy.core.database.entity.TaskEntity
import com.example.smartstudy.core.model.EstimateSource
import com.example.smartstudy.core.model.StudyTask

fun TaskEntity.toDomain(): StudyTask {
    return StudyTask(
        id = id,
        title = title,
        completed = completed,
        description = description,
        priority = priority,
        estimatedMinutes = estimatedMinutes,
        deadlineAt = deadlineAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        estimateSource = EstimateSource.valueOf(
            estimateSource
        ),
        sourceUrl = sourceUrl
    )
}

fun StudyTask.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        completed = completed,
        description = description,
        priority = priority,
        estimatedMinutes = estimatedMinutes,
        deadlineAt = deadlineAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        estimateSource = estimateSource.name,
        sourceUrl = sourceUrl
    )
}