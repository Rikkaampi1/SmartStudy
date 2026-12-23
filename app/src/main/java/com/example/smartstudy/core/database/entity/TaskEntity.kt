package com.example.smartstudy.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val title: String,

    val description: String = "",

    val completed: Boolean = false,

    val priority: Int = 2,

    val estimatedMinutes: Int? = null,

    val deadlineAt: Long? = null,

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis(),

    val estimateSource: String = "UNKNOWN",

    val sourceUrl: String? = null
)