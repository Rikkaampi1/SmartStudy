package com.example.smartstudy.core.database

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.smartstudy.core.database.dao.TaskDao
import com.example.smartstudy.core.database.entity.TaskEntity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var database: SmartStudyDatabase
    private lateinit var dao: TaskDao

    @Before
    fun setUp() {
        val context: Context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            SmartStudyDatabase::class.java
        ).build()

        dao = database.taskDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun createTask(
        id: String = "task-1",
        title: String = "Docker",
        priority: Int = 2,
        completed: Boolean = false,
        createdAt: Long = 1000L
    ): TaskEntity {
        return TaskEntity(
            id = id,
            title = title,
            priority = priority,
            completed = completed,
            createdAt = createdAt,
            updatedAt = createdAt
        )
    }

    @Test
    fun emptyDatabaseContainsNoTasks() = runBlocking {
        assertEquals(0, dao.countTasks())
        assertTrue(dao.observeAllTasks().first().isEmpty())
    }

    @Test
    fun insertedTaskCanBeRetrieved() = runBlocking {
        val task = createTask()

        dao.insertTask(task)

        assertEquals(task, dao.getTaskById(task.id))
        assertEquals(1, dao.countTasks())
    }

    @Test
    fun allTaskFieldsArePreserved() = runBlocking {
        val task = TaskEntity(
            id = "docker-1",
            title = "Docker",
            description = "Изучить Docker Compose",
            completed = true,
            priority = 3,
            estimatedMinutes = 750,
            deadlineAt = 2000000000000L,
            createdAt = 1000L,
            updatedAt = 2000L,
            estimateSource = "MANUAL",
            sourceUrl = "https://docs.docker.com"
        )

        dao.insertTask(task)

        assertEquals(task, dao.getTaskById(task.id))
    }

    @Test
    fun unknownEstimateIsPreserved() = runBlocking {
        val task = createTask()

        dao.insertTask(task)

        val stored = requireNotNull(
            dao.getTaskById(task.id)
        )

        assertNull(stored.estimatedMinutes)
        assertEquals("UNKNOWN", stored.estimateSource)
        assertNull(stored.deadlineAt)
        assertNull(stored.sourceUrl)
    }

    @Test
    fun aiEstimateIsPreserved() = runBlocking {
        val task = createTask().copy(
            estimatedMinutes = 1200,
            estimateSource = "AI"
        )

        dao.insertTask(task)

        assertEquals(task, dao.getTaskById(task.id))
    }

    @Test
    fun updatingTaskPreservesIdentity() = runBlocking {
        val task = createTask()

        dao.insertTask(task)

        val updated = task.copy(
            title = "Docker Compose",
            estimatedMinutes = 180,
            estimateSource = "MANUAL",
            updatedAt = 2000L
        )

        assertEquals(1, dao.updateTask(updated))
        assertEquals(1, dao.countTasks())
        assertEquals(updated, dao.getTaskById(task.id))
    }

    @Test
    fun completionUpdatesOnlyRequiredFields() = runBlocking {
        val task = createTask()

        dao.insertTask(task)

        val affectedRows = dao.setTaskCompleted(
            taskId = task.id,
            completed = true,
            updatedAt = 2000L
        )

        assertEquals(1, affectedRows)

        assertEquals(
            task.copy(
                completed = true,
                updatedAt = 2000L
            ),
            dao.getTaskById(task.id)
        )
    }

    @Test
    fun completedTaskCanBeReopened() = runBlocking {
        val task = createTask(completed = true)

        dao.insertTask(task)

        dao.setTaskCompleted(
            taskId = task.id,
            completed = false,
            updatedAt = 3000L
        )

        val stored = requireNotNull(
            dao.getTaskById(task.id)
        )

        assertFalse(stored.completed)
        assertEquals(3000L, stored.updatedAt)
    }

    @Test
    fun deletingTaskRemovesItFromDatabase() = runBlocking {
        val task = createTask()

        dao.insertTask(task)

        assertEquals(1, dao.deleteTaskById(task.id))
        assertNull(dao.getTaskById(task.id))
        assertEquals(0, dao.countTasks())
    }

    @Test
    fun missingTaskReturnsNullOrZeroAffectedRows() =
        runBlocking {
            assertNull(dao.getTaskById("missing"))

            assertEquals(
                0,
                dao.updateTask(createTask(id = "missing"))
            )

            assertEquals(
                0,
                dao.setTaskCompleted(
                    taskId = "missing",
                    completed = true,
                    updatedAt = 2000L
                )
            )

            assertEquals(
                0,
                dao.deleteTaskById("missing")
            )
        }

    @Test
    fun duplicateIdIsRejected() = runBlocking {
        val task = createTask()

        dao.insertTask(task)

        try {
            dao.insertTask(
                task.copy(title = "Duplicate")
            )

            fail("Duplicate ID must be rejected")

        } catch (error: SQLiteConstraintException) {
            // Expected: primary key constraint violation.
        }

        assertEquals(1, dao.countTasks())
        assertEquals(task, dao.getTaskById(task.id))
    }

    @Test
    fun allTasksAreSortedByCreationDate() = runBlocking {
        dao.insertTask(
            createTask(id = "b", createdAt = 2000L)
        )

        dao.insertTask(
            createTask(id = "old", createdAt = 1000L)
        )

        dao.insertTask(
            createTask(id = "a", createdAt = 2000L)
        )

        val ids = dao.observeAllTasks()
            .first()
            .map { it.id }

        assertEquals(
            listOf("a", "b", "old"),
            ids
        )
    }

    @Test
    fun activeTasksExcludeCompletedTasks() = runBlocking {
        dao.insertTask(
            createTask(id = "active")
        )

        dao.insertTask(
            createTask(
                id = "completed",
                completed = true
            )
        )

        val activeTasks = dao.observeActiveTasks().first()

        assertEquals(
            listOf("active"),
            activeTasks.map { it.id }
        )
    }

    @Test
    fun activeTasksAreSortedByPriorityAndCreationDate() =
        runBlocking {
            dao.insertTask(
                createTask(
                    id = "low",
                    priority = 1,
                    createdAt = 500L
                )
            )

            dao.insertTask(
                createTask(
                    id = "high-new",
                    priority = 3,
                    createdAt = 3000L
                )
            )

            dao.insertTask(
                createTask(
                    id = "normal",
                    priority = 2,
                    createdAt = 1000L
                )
            )

            dao.insertTask(
                createTask(
                    id = "high-old",
                    priority = 3,
                    createdAt = 2000L
                )
            )

            val ids = dao.observeActiveTasks()
                .first()
                .map { it.id }

            assertEquals(
                listOf(
                    "high-old",
                    "high-new",
                    "normal",
                    "low"
                ),
                ids
            )
        }

    @Test
    fun flowEmitsChangesAfterInsertUpdateAndDelete() =
        runBlocking {
            val emissions =
                Channel<List<TaskEntity>>(Channel.UNLIMITED)

            val initialEmission = CompletableDeferred<Unit>()

            val collector = launch {
                dao.observeAllTasks().collect { tasks ->
                    emissions.send(tasks)
                    initialEmission.complete(Unit)
                }
            }

            try {
                withTimeout(5000L) {
                    initialEmission.await()

                    assertTrue(
                        emissions.receive().isEmpty()
                    )

                    val task = createTask()

                    dao.insertTask(task)

                    assertEquals(
                        listOf(task),
                        emissions.receive()
                    )

                    val updated = task.copy(
                        title = "Docker Compose"
                    )

                    dao.updateTask(updated)

                    assertEquals(
                        listOf(updated),
                        emissions.receive()
                    )

                    dao.deleteTaskById(task.id)

                    assertTrue(
                        emissions.receive().isEmpty()
                    )
                }
            } finally {
                collector.cancel()
                collector.join()
                emissions.close()
            }
        }
}