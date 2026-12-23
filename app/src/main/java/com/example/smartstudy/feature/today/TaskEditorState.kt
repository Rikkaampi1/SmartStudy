package com.example.smartstudy.feature.today

import com.example.smartstudy.core.model.EstimateSource
import com.example.smartstudy.core.model.StudyTask
import java.util.UUID

data class TaskEditorState(
    val taskId: String? = null,
    val title: String = "",
    val description: String = "",
    val priority: Int = 2,
    val estimatedMinutes: Int? = null,
    val estimateSource: EstimateSource = EstimateSource.UNKNOWN,
    val deadlineAt: Long? = null,
    val sourceUrl: String = ""
) {

    val isEditing: Boolean
        get() = taskId != null

    val isValid: Boolean
        get() = title.isNotBlank() &&
                priority in 1..3 &&
                (estimatedMinutes == null ||
                        estimatedMinutes > 0) &&
                (
                        (estimatedMinutes == null) ==
                                (estimateSource == EstimateSource.UNKNOWN)
                        )

    fun withManualEstimate(
        minutes: Int
    ): TaskEditorState {
        require(minutes > 0)

        return copy(
            estimatedMinutes = minutes,
            estimateSource = EstimateSource.MANUAL
        )
    }

    fun withoutEstimate(): TaskEditorState {
        return copy(
            estimatedMinutes = null,
            estimateSource = EstimateSource.UNKNOWN
        )
    }

    fun toTask(
        existingTask: StudyTask? = null
    ): StudyTask {

        require(isValid) {
            "Invalid task editor state"
        }

        require(
            if (isEditing) {
                existingTask?.id == taskId
            } else {
                existingTask == null
            }
        ) {
            "Task identity mismatch"
        }

        val now = System.currentTimeMillis()

        return StudyTask(
            id = existingTask?.id
                ?: UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            priority = priority,
            estimatedMinutes = estimatedMinutes,
            estimateSource = estimateSource,
            deadlineAt = deadlineAt,
            sourceUrl = sourceUrl.trim()
                .ifBlank { null },
            completed = existingTask?.completed ?: false,
            createdAt = existingTask?.createdAt ?: now,
            updatedAt = now
        )
    }

    companion object {

        fun fromTask(task: StudyTask): TaskEditorState {

            return TaskEditorState(
                taskId = task.id,
                title = task.title,
                description = task.description,
                priority = task.priority,
                estimatedMinutes = task.estimatedMinutes,
                estimateSource = task.estimateSource,
                deadlineAt = task.deadlineAt,
                sourceUrl = task.sourceUrl.orEmpty()
            )
        }
    }
}