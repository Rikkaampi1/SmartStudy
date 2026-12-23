package com.example.smartstudy.data.repository

import com.example.smartstudy.core.database.dao.TaskDao
import com.example.smartstudy.core.model.StudyTask
import com.example.smartstudy.core.model.EstimateSource
import com.example.smartstudy.data.mapper.toDomain
import com.example.smartstudy.data.mapper.toEntity
import com.example.smartstudy.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class RoomTaskRepository(
    private val taskDao: TaskDao
) : TaskRepository {

    override fun observeAllTasks(): Flow<List<StudyTask>> {
        return taskDao.observeAllTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeActiveTasks(): Flow<List<StudyTask>> {
        return taskDao.observeActiveTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTaskById(
        taskId: String
    ): StudyTask? {
        return taskDao.getTaskById(taskId)?.toDomain()
    }

    override suspend fun createTask(task: StudyTask) {
        validateTask(task)

        val now = System.currentTimeMillis()

        taskDao.insertTask(
            task.copy(
                title = task.title.trim(),
                createdAt = now,
                updatedAt = now
            ).toEntity()
        )
    }

    override suspend fun updateTask(
        task: StudyTask
    ): Boolean {
        validateTask(task)

        val updatedTask = task.copy(
            title = task.title.trim(),
            updatedAt = System.currentTimeMillis()
        )

        return taskDao.updateTask(
            updatedTask.toEntity()
        ) > 0
    }

    override suspend fun setTaskCompleted(
        taskId: String,
        completed: Boolean
    ): Boolean {
        return taskDao.setTaskCompleted(
            taskId = taskId,
            completed = completed,
            updatedAt = System.currentTimeMillis()
        ) > 0
    }

    override suspend fun deleteTask(
        taskId: String
    ): Boolean {
        return taskDao.deleteTaskById(taskId) > 0
    }

    override suspend fun countTasks(): Int {
        return taskDao.countTasks()
    }


    private fun validateTask(task: StudyTask) {

        require(task.id.isNotBlank()) {
            "Task ID cannot be empty"
        }

        require(task.title.isNotBlank()) {
            "Task title cannot be empty"
        }

        require(task.priority in 1..3) {
            "Task priority must be between 1 and 3"
        }

        val estimate = task.estimatedMinutes

        require(estimate == null || estimate > 0) {
            "Estimated duration must be positive"
        }

        require(
            (estimate == null) ==
                    (task.estimateSource == EstimateSource.UNKNOWN)
        ) {
            "Estimate source does not match duration"
        }
    }
}