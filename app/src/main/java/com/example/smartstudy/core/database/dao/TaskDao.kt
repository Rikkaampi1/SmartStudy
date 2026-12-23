package com.example.smartstudy.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.smartstudy.core.database.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query(
        "SELECT * FROM tasks ORDER BY createdAt DESC, id ASC"
    )
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query(
        "SELECT * FROM tasks WHERE completed = 0 " +
                "ORDER BY priority DESC, createdAt ASC, id ASC"
    )
    fun observeActiveTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity): Int

    @Query(
        "UPDATE tasks SET completed = :completed, " +
                "updatedAt = :updatedAt WHERE id = :taskId"
    )
    suspend fun setTaskCompleted(
        taskId: String,
        completed: Boolean,
        updatedAt: Long
    ): Int

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String): Int

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun countTasks(): Int
}