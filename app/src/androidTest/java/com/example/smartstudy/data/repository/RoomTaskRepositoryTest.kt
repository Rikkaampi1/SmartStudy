package com.example.smartstudy.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.smartstudy.core.database.SmartStudyDatabase
import com.example.smartstudy.core.database.dao.TaskDao
import com.example.smartstudy.core.model.EstimateSource
import com.example.smartstudy.core.model.StudyTask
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
class RoomTaskRepositoryTest {

    private lateinit var database: SmartStudyDatabase
    private lateinit var dao: TaskDao
    private lateinit var repository: RoomTaskRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            SmartStudyDatabase::class.java
        ).build()

        dao = database.taskDao()
        repository = RoomTaskRepository(dao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun createTask(
        id: String = "task-1",
        title: String = "Docker"
    ): StudyTask {
        return StudyTask(
            id = id,
            title = title,
            createdAt = 1000L,
            updatedAt = 1000L
        )
    }

    private suspend fun expectValidationError(
        operation: suspend () -> Unit
    ) {
        try {
            operation()
            fail("Expected IllegalArgumentException")
        } catch (error: IllegalArgumentException) {
            // Expected validation failure.
        }
    }

    @Test
    fun emptyRepositoryContainsNoTasks() = runBlocking {
        assertEquals(0, repository.countTasks())
        assertTrue(
            repository.observeAllTasks().first().isEmpty()
        )
        assertTrue(
            repository.observeActiveTasks().first().isEmpty()
        )
    }

    @Test
    fun creatingTaskTrimsTitleAndSetsTimestamps() =
        runBlocking {
            val task = createTask(
                title = "  Docker  "
            )

            val before = System.currentTimeMillis()

            repository.createTask(task)

            val after = System.currentTimeMillis()

            val stored = requireNotNull(
                repository.getTaskById(task.id)
            )

            assertEquals(task.id, stored.id)
            assertEquals("Docker", stored.title)
            assertTrue(stored.createdAt in before..after)
            assertEquals(stored.createdAt, stored.updatedAt)
            assertEquals(1, repository.countTasks())
        }

    @Test
    fun allPersistentDomainFieldsArePreserved() =
        runBlocking {
            val task = createTask().copy(
                description = "Изучить Docker Compose",
                completed = true,
                priority = 3,
                estimatedMinutes = 750,
                deadlineAt = 2000000000000L,
                estimateSource = EstimateSource.MANUAL,
                sourceUrl = "https://docs.docker.com"
            )

            repository.createTask(task)

            val stored = requireNotNull(
                repository.getTaskById(task.id)
            )

            assertEquals(
                task.copy(
                    createdAt = stored.createdAt,
                    updatedAt = stored.updatedAt
                ),
                stored
            )

            val entity = requireNotNull(
                dao.getTaskById(task.id)
            )

            assertEquals("MANUAL", entity.estimateSource)
            assertEquals(750, entity.estimatedMinutes)
            assertEquals(task.sourceUrl, entity.sourceUrl)
        }

    @Test
    fun taskWithoutEstimateCanBeCreated() = runBlocking {
        val task = createTask()

        repository.createTask(task)

        val stored = requireNotNull(
            repository.getTaskById(task.id)
        )

        assertNull(stored.estimatedMinutes)
        assertEquals(
            EstimateSource.UNKNOWN,
            stored.estimateSource
        )
    }

    @Test
    fun aiEstimateSurvivesDatabaseRoundTrip() =
        runBlocking {
            val task = createTask().copy(
                estimatedMinutes = 1200,
                estimateSource = EstimateSource.AI
            )

            repository.createTask(task)

            val stored = requireNotNull(
                repository.getTaskById(task.id)
            )

            assertEquals(1200, stored.estimatedMinutes)
            assertEquals(
                EstimateSource.AI,
                stored.estimateSource
            )

            assertEquals(
                "AI",
                dao.getTaskById(task.id)?.estimateSource
            )
        }

    @Test
    fun updatingTaskPreservesIdentityAndCreationDate() =
        runBlocking {
            val task = createTask()

            repository.createTask(task)

            val original = requireNotNull(
                repository.getTaskById(task.id)
            )

            val updated = original.copy(
                title = "  Docker Compose  ",
                description = "Изучить Compose",
                priority = 3,
                estimatedMinutes = 180,
                estimateSource = EstimateSource.MANUAL
            )

            val before = System.currentTimeMillis()

            assertTrue(repository.updateTask(updated))

            val after = System.currentTimeMillis()

            val stored = requireNotNull(
                repository.getTaskById(task.id)
            )

            assertEquals(
                updated.copy(
                    title = "Docker Compose",
                    updatedAt = stored.updatedAt
                ),
                stored
            )

            assertEquals(original.id, stored.id)
            assertEquals(original.createdAt, stored.createdAt)
            assertTrue(stored.updatedAt in before..after)
            assertEquals(1, repository.countTasks())
        }

    @Test
    fun existingEstimateCanBeRemoved() = runBlocking {
        val task = createTask().copy(
            estimatedMinutes = 180,
            estimateSource = EstimateSource.MANUAL
        )

        repository.createTask(task)

        val original = requireNotNull(
            repository.getTaskById(task.id)
        )

        assertTrue(
            repository.updateTask(
                original.copy(
                    estimatedMinutes = null,
                    estimateSource = EstimateSource.UNKNOWN
                )
            )
        )

        val stored = requireNotNull(
            repository.getTaskById(task.id)
        )

        assertNull(stored.estimatedMinutes)
        assertEquals(
            EstimateSource.UNKNOWN,
            stored.estimateSource
        )
    }

    @Test
    fun completionDoesNotChangeOtherTaskFields() =
        runBlocking {
            val task = createTask().copy(
                description = "Изучить Docker",
                priority = 3,
                estimatedMinutes = 150,
                estimateSource = EstimateSource.MANUAL
            )

            repository.createTask(task)

            val original = requireNotNull(
                repository.getTaskById(task.id)
            )

            val before = System.currentTimeMillis()

            assertTrue(
                repository.setTaskCompleted(task.id, true)
            )

            val after = System.currentTimeMillis()

            val stored = requireNotNull(
                repository.getTaskById(task.id)
            )

            assertEquals(
                original.copy(
                    completed = true,
                    updatedAt = stored.updatedAt
                ),
                stored
            )

            assertTrue(stored.updatedAt in before..after)
        }

    @Test
    fun completedTaskCanBeReopened() = runBlocking {
        val task = createTask().copy(
            completed = true
        )

        repository.createTask(task)

        assertTrue(
            repository.setTaskCompleted(task.id, false)
        )

        val stored = requireNotNull(
            repository.getTaskById(task.id)
        )

        assertFalse(stored.completed)
    }

    @Test
    fun deletingTaskRemovesItFromRepository() =
        runBlocking {
            val task = createTask()

            repository.createTask(task)

            assertTrue(repository.deleteTask(task.id))
            assertNull(repository.getTaskById(task.id))
            assertEquals(0, repository.countTasks())
        }

    @Test
    fun missingTaskOperationsReturnFalse() =
        runBlocking {
            assertNull(
                repository.getTaskById("missing")
            )

            assertFalse(
                repository.updateTask(
                    createTask(id = "missing")
                )
            )

            assertFalse(
                repository.setTaskCompleted(
                    "missing",
                    true
                )
            )

            assertFalse(
                repository.deleteTask("missing")
            )

            assertEquals(0, repository.countTasks())
        }

    @Test
    fun blankIdIsRejected() = runBlocking {
        expectValidationError {
            repository.createTask(
                createTask(id = " ")
            )
        }

        assertEquals(0, repository.countTasks())
    }

    @Test
    fun blankTitleIsRejected() = runBlocking {
        expectValidationError {
            repository.createTask(
                createTask(title = "   ")
            )
        }

        assertEquals(0, repository.countTasks())
    }

    @Test
    fun invalidPriorityIsRejected() = runBlocking {
        for (priority in listOf(0, 4)) {
            expectValidationError {
                repository.createTask(
                    createTask().copy(
                        priority = priority
                    )
                )
            }
        }

        assertEquals(0, repository.countTasks())
    }

    @Test
    fun nonPositiveEstimateIsRejected() = runBlocking {
        for (duration in listOf(0, -60)) {
            expectValidationError {
                repository.createTask(
                    createTask().copy(
                        estimatedMinutes = duration,
                        estimateSource = EstimateSource.MANUAL
                    )
                )
            }
        }

        assertEquals(0, repository.countTasks())
    }

    @Test
    fun estimateWithoutSourceIsRejected() =
        runBlocking {
            expectValidationError {
                repository.createTask(
                    createTask().copy(
                        estimatedMinutes = 60,
                        estimateSource = EstimateSource.UNKNOWN
                    )
                )
            }

            assertEquals(0, repository.countTasks())
        }

    @Test
    fun sourceWithoutEstimateIsRejected() =
        runBlocking {
            for (source in listOf(
                EstimateSource.MANUAL,
                EstimateSource.AI
            )) {
                expectValidationError {
                    repository.createTask(
                        createTask().copy(
                            estimatedMinutes = null,
                            estimateSource = source
                        )
                    )
                }
            }

            assertEquals(0, repository.countTasks())
        }

    @Test
    fun invalidUpdateDoesNotModifyStoredTask() =
        runBlocking {
            val task = createTask()

            repository.createTask(task)

            val original = requireNotNull(
                repository.getTaskById(task.id)
            )

            expectValidationError {
                repository.updateTask(
                    original.copy(title = " ")
                )
            }

            assertEquals(
                original,
                repository.getTaskById(task.id)
            )

            assertEquals(1, repository.countTasks())
        }

    @Test
    fun allTasksFlowEmitsDomainModelChanges() =
        runBlocking {
            val emissions =
                Channel<List<StudyTask>>(Channel.UNLIMITED)

            val collector = launch {
                repository.observeAllTasks().collect {
                    emissions.send(it)
                }
            }

            try {
                withTimeout(5000L) {
                    assertTrue(
                        emissions.receive().isEmpty()
                    )

                    val task = createTask()

                    repository.createTask(task)

                    val inserted =
                        emissions.receive().single()

                    assertEquals(task.id, inserted.id)
                    assertEquals(task.title, inserted.title)

                    assertTrue(
                        repository.updateTask(
                            inserted.copy(
                                title = "Docker Compose"
                            )
                        )
                    )

                    val updated =
                        emissions.receive().single()

                    assertEquals(
                        "Docker Compose",
                        updated.title
                    )

                    assertTrue(
                        repository.deleteTask(task.id)
                    )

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

    @Test
    fun activeTasksFlowReactsToCompletionAndReopening() =
        runBlocking {
            val task = createTask()

            repository.createTask(task)

            val emissions =
                Channel<List<StudyTask>>(Channel.UNLIMITED)

            val collector = launch {
                repository.observeActiveTasks().collect {
                    emissions.send(it)
                }
            }

            try {
                withTimeout(5000L) {
                    assertEquals(
                        task.id,
                        emissions.receive().single().id
                    )

                    assertTrue(
                        repository.setTaskCompleted(
                            task.id,
                            true
                        )
                    )

                    assertTrue(
                        emissions.receive().isEmpty()
                    )

                    assertTrue(
                        repository.setTaskCompleted(
                            task.id,
                            false
                        )
                    )

                    val reopened =
                        emissions.receive().single()

                    assertEquals(task.id, reopened.id)
                    assertFalse(reopened.completed)
                }
            } finally {
                collector.cancel()
                collector.join()
                emissions.close()
            }
        }
}