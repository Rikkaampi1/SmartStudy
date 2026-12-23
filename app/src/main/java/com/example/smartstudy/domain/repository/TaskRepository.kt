package com.example.smartstudy.domain.repository

import com.example.smartstudy.core.model.StudyTask
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    fun observeAllTasks(): Flow<List<StudyTask>>

    fun observeActiveTasks(): Flow<List<StudyTask>>

    suspend fun getTaskById(taskId: String): StudyTask?

    suspend fun createTask(task: StudyTask)

    suspend fun updateTask(task: StudyTask): Boolean

    suspend fun setTaskCompleted(
        taskId: String,
        completed: Boolean
    ): Boolean

    suspend fun deleteTask(taskId: String): Boolean

    suspend fun countTasks(): Int
}