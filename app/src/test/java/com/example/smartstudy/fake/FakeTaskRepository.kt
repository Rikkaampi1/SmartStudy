package com.example.smartstudy.fake

import com.example.smartstudy.core.model.StudyTask
import com.example.smartstudy.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import com.example.smartstudy.core.model.EstimateSource
class FakeTaskRepository(
    initialTasks: List<StudyTask> = emptyList()
) : TaskRepository {

    private val tasks = MutableStateFlow(initialTasks)

    override fun observeAllTasks(): Flow<List<StudyTask>> {
        return tasks
    }

    override fun observeActiveTasks(): Flow<List<StudyTask>> {
        return tasks.map { list ->
            list.filter { !it.completed }
        }
    }

    override suspend fun getTaskById(
        taskId: String
    ): StudyTask? {
        return tasks.value.find { it.id == taskId }
    }

    override suspend fun createTask(task: StudyTask) {
        require(task.id.isNotBlank())
        require(task.title.isNotBlank())
        require(task.priority in 1..3)
        val estimate = task.estimatedMinutes

        require(estimate == null || estimate > 0)

        require(
            (estimate == null) ==
                    (task.estimateSource == EstimateSource.UNKNOWN)
        )
        require(tasks.value.none { it.id == task.id })

        tasks.update {
            listOf(task.copy(title = task.title.trim())) + it
        }
    }

    override suspend fun updateTask(
        task: StudyTask
    ): Boolean {
        if (getTaskById(task.id) == null) {
            return false
        }

        tasks.update { list ->
            list.map {
                if (it.id == task.id) task else it
            }
        }

        return true
    }

    override suspend fun setTaskCompleted(
        taskId: String,
        completed: Boolean
    ): Boolean {
        if (getTaskById(taskId) == null) {
            return false
        }

        tasks.update { list ->
            list.map {
                if (it.id == taskId) {
                    it.copy(completed = completed)
                } else {
                    it
                }
            }
        }

        return true
    }

    override suspend fun deleteTask(
        taskId: String
    ): Boolean {
        if (getTaskById(taskId) == null) {
            return false
        }

        tasks.update { list ->
            list.filterNot { it.id == taskId }
        }

        return true
    }

    override suspend fun countTasks(): Int {
        return tasks.value.size
    }
}