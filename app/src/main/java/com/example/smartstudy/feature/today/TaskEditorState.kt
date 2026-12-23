package com.example.smartstudy.feature.today

import com.example.smartstudy.core.model.StudyTask
import java.util.UUID

data class TaskEditorState(
    val taskId: String? = null,
    val title: String = "",
    val description: String = "",
    val priority: Int = 2,
    val estimatedHours: String = "1",
    val estimatedMinutes: String = "0",
    val deadlineAt: Long? = null
) {

    val isEditing: Boolean
        get() = taskId != null

    val totalMinutes: Int
        get() {
            val hours = estimatedHours.toIntOrNull() ?: return 0
            val minutes = estimatedMinutes.toIntOrNull() ?: return 0

            if (hours !in 0..10000 || minutes !in 0..59) {
                return 0
            }

            return hours * 60 + minutes
        }

    val isValid: Boolean
        get() = title.isNotBlank() &&
                priority in 1..3 &&
                totalMinutes > 0

    fun toTask(existingTask: StudyTask? = null): StudyTask {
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
            estimatedMinutes = totalMinutes,
            deadlineAt = deadlineAt,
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
                estimatedHours =
                    (task.estimatedMinutes / 60).toString(),
                estimatedMinutes =
                    (task.estimatedMinutes % 60).toString(),
                deadlineAt = task.deadlineAt
            )
        }
    }
}