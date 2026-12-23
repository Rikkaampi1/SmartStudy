package com.example.smartstudy.feature.today

import androidx.lifecycle.ViewModelStore
import com.example.smartstudy.core.model.EstimateSource
import com.example.smartstudy.core.model.StudyTask
import com.example.smartstudy.domain.repository.TaskRepository
import com.example.smartstudy.fake.FakeTaskRepository
import com.example.smartstudy.util.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskEditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModelStore = ViewModelStore()

    private fun createViewModel(
        repository: TaskRepository = FakeTaskRepository()
    ): TodayViewModel {
        return TodayViewModel(repository).also {
            viewModelStore.put("today", it)
        }
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
    }

    @Test
    fun editorIsInitiallyClosed() = runTest {
        val viewModel = createViewModel()

        assertNull(viewModel.editorState.value)
    }

    @Test
    fun openingCreateEditorProducesEmptyState() = runTest {
        val viewModel = createViewModel()

        viewModel.openCreateTaskEditor()

        val editor = requireNotNull(
            viewModel.editorState.value
        )

        assertFalse(editor.initialState.isEditing)
        assertEquals("", editor.initialState.title)
        assertNull(editor.initialState.estimatedMinutes)
        assertFalse(editor.isSaving)
        assertNull(editor.errorMessage)
    }

    @Test
    fun openingEditEditorLoadsExistingTask() = runTest {
        val task = StudyTask(
            id = "task-1",
            title = "Docker",
            description = "Изучить контейнеризацию",
            priority = 3,
            estimatedMinutes = 150,
            estimateSource = EstimateSource.MANUAL,
            sourceUrl = "https://docs.docker.com"
        )

        val viewModel = createViewModel(
            FakeTaskRepository(listOf(task))
        )

        viewModel.openEditTaskEditor(task)

        val state = requireNotNull(
            viewModel.editorState.value
        ).initialState

        assertTrue(state.isEditing)
        assertEquals(task.id, state.taskId)
        assertEquals(task.title, state.title)
        assertEquals(task.description, state.description)
        assertEquals(task.priority, state.priority)
        assertEquals(task.estimatedMinutes, state.estimatedMinutes)
        assertEquals(task.estimateSource, state.estimateSource)
        assertEquals(task.sourceUrl, state.sourceUrl)
    }

    @Test
    fun dismissingEditorClosesIt() = runTest {
        val viewModel = createViewModel()

        viewModel.openCreateTaskEditor()
        viewModel.dismissTaskEditor()

        assertNull(viewModel.editorState.value)
    }

    @Test
    fun creatingTaskClosesEditorAfterSuccess() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = createViewModel(repository)

        viewModel.openCreateTaskEditor()

        viewModel.saveTask(
            TaskEditorState(title = "Изучить Kotlin")
        )

        advanceUntilIdle()

        assertNull(viewModel.editorState.value)
        assertEquals(1, repository.countTasks())

        val task = viewModel.uiState.value.tasks.single()

        assertEquals("Изучить Kotlin", task.title)
        assertNull(task.estimatedMinutes)
        assertEquals(
            EstimateSource.UNKNOWN,
            task.estimateSource
        )
    }

    @Test
    fun creatingTaskPreservesAllFields() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = createViewModel(repository)

        viewModel.openCreateTaskEditor()

        val draft = TaskEditorState(
            title = "Docker",
            description = "Изучить Docker Compose",
            priority = 3,
            deadlineAt = 2000000000000L,
            sourceUrl = "https://docs.docker.com"
        ).withManualEstimate(150)

        viewModel.saveTask(draft)

        advanceUntilIdle()

        val task = viewModel.uiState.value.tasks.single()

        assertEquals(draft.title, task.title)
        assertEquals(draft.description, task.description)
        assertEquals(draft.priority, task.priority)
        assertEquals(draft.deadlineAt, task.deadlineAt)
        assertEquals(draft.sourceUrl, task.sourceUrl)
        assertEquals(draft.estimatedMinutes, task.estimatedMinutes)
        assertEquals(EstimateSource.MANUAL, task.estimateSource)
    }

    @Test
    fun editingTaskDoesNotCreateDuplicate() = runTest {
        val task = StudyTask(
            id = "task-1",
            title = "Docker",
            completed = true,
            createdAt = 1000L
        )

        val repository = FakeTaskRepository(listOf(task))
        val viewModel = createViewModel(repository)

        viewModel.openEditTaskEditor(task)

        val draft = TaskEditorState.fromTask(task)
            .copy(title = "Docker Compose")
            .withManualEstimate(180)

        viewModel.saveTask(draft)

        advanceUntilIdle()

        assertEquals(1, repository.countTasks())
        assertNull(viewModel.editorState.value)

        val updated = requireNotNull(
            repository.getTaskById(task.id)
        )

        assertEquals(task.id, updated.id)
        assertEquals("Docker Compose", updated.title)
        assertEquals(180, updated.estimatedMinutes)
        assertTrue(updated.completed)
        assertEquals(1000L, updated.createdAt)
    }

    @Test
    fun invalidTaskKeepsEditorOpen() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = createViewModel(repository)

        viewModel.openCreateTaskEditor()
        viewModel.saveTask(TaskEditorState())

        advanceUntilIdle()

        val editor = requireNotNull(
            viewModel.editorState.value
        )

        assertNotNull(editor.errorMessage)
        assertFalse(editor.isSaving)
        assertEquals(0, repository.countTasks())
    }

    @Test
    fun saveWithoutOpenEditorDoesNothing() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = createViewModel(repository)

        viewModel.saveTask(
            TaskEditorState(title = "Docker")
        )

        advanceUntilIdle()

        assertEquals(0, repository.countTasks())
        assertNull(viewModel.editorState.value)
    }

    @Test
    fun saveFailureKeepsEditorOpen() = runTest {
        val backingRepository = FakeTaskRepository()

        val failingRepository =
            object : TaskRepository by backingRepository {

                override suspend fun createTask(
                    task: StudyTask
                ) {
                    throw IllegalStateException(
                        "Database write failed"
                    )
                }
            }

        val viewModel = createViewModel(failingRepository)

        viewModel.openCreateTaskEditor()

        viewModel.saveTask(
            TaskEditorState(title = "Docker")
        )

        advanceUntilIdle()

        val editor = requireNotNull(
            viewModel.editorState.value
        )

        assertFalse(editor.isSaving)
        assertNotNull(editor.errorMessage)
        assertEquals(0, backingRepository.countTasks())
    }

    @Test
    fun repeatedSaveWhileSavingDoesNotCreateDuplicate() =
        runTest {
            val backingRepository = FakeTaskRepository()
            val gate = CompletableDeferred<Unit>()

            val slowRepository =
                object : TaskRepository by backingRepository {

                    override suspend fun createTask(
                        task: StudyTask
                    ) {
                        gate.await()
                        backingRepository.createTask(task)
                    }
                }

            val viewModel = createViewModel(slowRepository)

            viewModel.openCreateTaskEditor()

            val draft = TaskEditorState(title = "Docker")

            viewModel.saveTask(draft)

            assertTrue(
                requireNotNull(
                    viewModel.editorState.value
                ).isSaving
            )

            viewModel.saveTask(draft)

            gate.complete(Unit)

            advanceUntilIdle()

            assertEquals(1, backingRepository.countTasks())
            assertNull(viewModel.editorState.value)
        }

    @Test
    fun editorCannotBeDismissedWhileSaving() = runTest {
        val backingRepository = FakeTaskRepository()
        val gate = CompletableDeferred<Unit>()

        val slowRepository =
            object : TaskRepository by backingRepository {

                override suspend fun createTask(
                    task: StudyTask
                ) {
                    gate.await()
                    backingRepository.createTask(task)
                }
            }

        val viewModel = createViewModel(slowRepository)

        viewModel.openCreateTaskEditor()

        viewModel.saveTask(
            TaskEditorState(title = "Docker")
        )

        viewModel.dismissTaskEditor()

        assertTrue(
            requireNotNull(
                viewModel.editorState.value
            ).isSaving
        )

        gate.complete(Unit)

        advanceUntilIdle()

        assertNull(viewModel.editorState.value)
        assertEquals(1, backingRepository.countTasks())
    }
}