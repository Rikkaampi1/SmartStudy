package com.example.smartstudy.feature.today

import androidx.lifecycle.ViewModelStore
import com.example.smartstudy.core.model.StudyTask
import com.example.smartstudy.fake.FakeTaskRepository
import com.example.smartstudy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModelStore = ViewModelStore()

    private fun createViewModel(
        tasks: List<StudyTask> = emptyList()
    ): TodayViewModel {
        val repository = FakeTaskRepository(tasks)
        return TodayViewModel(repository).also {
            viewModelStore.put("today", it)
        }
    }

    private fun sampleTasks(): List<StudyTask> {
        return listOf(
            StudyTask(id = "1", title = "DevOps"),
            StudyTask(id = "2", title = "SmartStudy"),
            StudyTask(id = "3", title = "Kotlin")
        )
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
    }

    @Test
    fun emptyRepositoryProducesEmptyState() = runTest {
        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.totalCount)
        assertEquals(0, viewModel.uiState.value.progressPercent)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun existingTasksAreLoaded() = runTest {
        val viewModel = createViewModel(sampleTasks())

        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.totalCount)
        assertEquals(0, viewModel.uiState.value.completedCount)
    }

    @Test
    fun creatingTaskUpdatesState() = runTest {
        val viewModel = createViewModel()

        viewModel.createTask("Изучить Room")
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(1, state.totalCount)
        assertEquals("Изучить Room", state.tasks.first().title)
        assertFalse(state.tasks.first().completed)
    }

    @Test
    fun blankTitleProducesError() = runTest {
        val viewModel = createViewModel()

        viewModel.createTask("   ")
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.totalCount)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun completingTaskUpdatesProgress() = runTest {
        val viewModel = createViewModel(sampleTasks())

        viewModel.setTaskCompleted("1", true)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.completedCount)
        assertEquals(33, viewModel.uiState.value.progressPercent)
    }

    @Test
    fun uncheckingTaskRestoresProgress() = runTest {
        val viewModel = createViewModel(sampleTasks())

        viewModel.setTaskCompleted("1", true)
        advanceUntilIdle()

        viewModel.setTaskCompleted("1", false)
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.completedCount)
        assertEquals(0, viewModel.uiState.value.progressPercent)
    }

    @Test
    fun completingTaskDoesNotAffectOtherTasks() = runTest {
        val viewModel = createViewModel(sampleTasks())

        viewModel.setTaskCompleted("1", true)
        advanceUntilIdle()

        val tasks = viewModel.uiState.value.tasks

        assertTrue(tasks.first { it.id == "1" }.completed)
        assertFalse(tasks.first { it.id == "2" }.completed)
        assertFalse(tasks.first { it.id == "3" }.completed)
    }

    @Test
    fun completingAllTasksReturns100Percent() = runTest {
        val viewModel = createViewModel(sampleTasks())

        sampleTasks().forEach {
            viewModel.setTaskCompleted(it.id, true)
        }

        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.completedCount)
        assertEquals(100, viewModel.uiState.value.progressPercent)
    }

    @Test
    fun repeatedCompletionDoesNotDuplicateProgress() = runTest {
        val viewModel = createViewModel(sampleTasks())

        viewModel.setTaskCompleted("1", true)
        advanceUntilIdle()

        viewModel.setTaskCompleted("1", true)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.completedCount)
        assertEquals(33, viewModel.uiState.value.progressPercent)
    }

    @Test
    fun deletingTaskRemovesItFromState() = runTest {
        val viewModel = createViewModel(sampleTasks())

        viewModel.deleteTask("2")
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.totalCount)

        assertFalse(
            viewModel.uiState.value.tasks.any { it.id == "2" }
        )
    }

    @Test
    fun unknownTaskIdProducesErrorWithoutChangingTasks() = runTest {
        val viewModel = createViewModel(sampleTasks())

        advanceUntilIdle()

        val previousTasks = viewModel.uiState.value.tasks

        viewModel.setTaskCompleted("unknown", true)
        advanceUntilIdle()

        assertEquals(
            previousTasks,
            viewModel.uiState.value.tasks
        )

        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun clearErrorRemovesErrorMessage() = runTest {
        val viewModel = createViewModel()

        viewModel.createTask("")
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.clearError()

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun previousStateRemainsUnchanged() = runTest {
        val viewModel = createViewModel(sampleTasks())

        advanceUntilIdle()

        val previousState = viewModel.uiState.value

        viewModel.setTaskCompleted("1", true)
        advanceUntilIdle()

        assertEquals(0, previousState.completedCount)
        assertEquals(1, viewModel.uiState.value.completedCount)
    }
}