package com.example.smartstudy.feature.today

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayViewModelTest {

    @Test
    fun initialStateContainsThreeTasks() {
        val viewModel = TodayViewModel()

        val state = viewModel.uiState.value

        assertEquals(3, state.totalCount)
        assertEquals(0, state.completedCount)
        assertEquals(0, state.progressPercent)
    }

    @Test
    fun completingTaskUpdatesState() {
        val viewModel = TodayViewModel()

        viewModel.setTaskCompleted("1", true)

        val state = viewModel.uiState.value

        assertTrue(
            state.tasks.first { it.id == "1" }.completed
        )

        assertEquals(1, state.completedCount)
        assertEquals(33, state.progressPercent)
    }

    @Test
    fun uncheckingTaskRestoresState() {
        val viewModel = TodayViewModel()

        viewModel.setTaskCompleted("1", true)
        viewModel.setTaskCompleted("1", false)

        val state = viewModel.uiState.value

        assertFalse(
            state.tasks.first { it.id == "1" }.completed
        )

        assertEquals(0, state.completedCount)
        assertEquals(0, state.progressPercent)
    }

    @Test
    fun completingTaskDoesNotAffectOtherTasks() {
        val viewModel = TodayViewModel()

        viewModel.setTaskCompleted("1", true)

        val state = viewModel.uiState.value

        assertTrue(
            state.tasks.first { it.id == "1" }.completed
        )

        assertFalse(
            state.tasks.first { it.id == "2" }.completed
        )

        assertFalse(
            state.tasks.first { it.id == "3" }.completed
        )
    }

    @Test
    fun completingAllTasksReturns100Percent() {
        val viewModel = TodayViewModel()

        viewModel.setTaskCompleted("1", true)
        viewModel.setTaskCompleted("2", true)
        viewModel.setTaskCompleted("3", true)

        val state = viewModel.uiState.value

        assertEquals(3, state.completedCount)
        assertEquals(100, state.progressPercent)
    }

    @Test
    fun unknownTaskIdDoesNotChangeState() {
        val viewModel = TodayViewModel()

        val initialState = viewModel.uiState.value

        viewModel.setTaskCompleted("unknown", true)

        assertEquals(
            initialState,
            viewModel.uiState.value
        )
    }

    @Test
    fun completingSameTaskTwiceDoesNotDuplicateProgress() {
        val viewModel = TodayViewModel()

        viewModel.setTaskCompleted("1", true)
        viewModel.setTaskCompleted("1", true)

        val state = viewModel.uiState.value

        assertEquals(1, state.completedCount)
        assertEquals(33, state.progressPercent)
    }

    @Test
    fun previousStateRemainsUnchanged() {
        val viewModel = TodayViewModel()

        val previousState = viewModel.uiState.value

        viewModel.setTaskCompleted("1", true)

        assertEquals(0, previousState.completedCount)
        assertEquals(
            1,
            viewModel.uiState.value.completedCount
        )
    }
}