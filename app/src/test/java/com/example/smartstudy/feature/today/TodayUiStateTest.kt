package com.example.smartstudy.feature.today

import com.example.smartstudy.core.model.StudyTask
import org.junit.Assert.assertEquals
import org.junit.Test

class TodayUiStateTest {

    private fun createState(
        vararg completed: Boolean
    ): TodayUiState {
        return TodayUiState(
            tasks = completed.mapIndexed { index, status ->
                StudyTask(
                    id = index.toString(),
                    title = "Task $index",
                    time = "12:00–13:00",
                    completed = status
                )
            }
        )
    }

    @Test
    fun emptyTasksReturnsZeroProgress() {
        val state = TodayUiState()

        assertEquals(0, state.totalCount)
        assertEquals(0, state.completedCount)
        assertEquals(0f, state.progress, 0.0001f)
        assertEquals(0, state.progressPercent)
    }

    @Test
    fun noCompletedTasksReturnsZeroPercent() {
        val state = createState(false, false, false)

        assertEquals(3, state.totalCount)
        assertEquals(0, state.completedCount)
        assertEquals(0, state.progressPercent)
    }

    @Test
    fun oneCompletedTaskReturns33Percent() {
        val state = createState(true, false, false)

        assertEquals(1, state.completedCount)
        assertEquals(33, state.progressPercent)
    }

    @Test
    fun twoCompletedTasksReturns66Percent() {
        val state = createState(true, true, false)

        assertEquals(2, state.completedCount)
        assertEquals(66, state.progressPercent)
    }

    @Test
    fun allCompletedTasksReturns100Percent() {
        val state = createState(true, true, true)

        assertEquals(3, state.completedCount)
        assertEquals(1f, state.progress, 0.0001f)
        assertEquals(100, state.progressPercent)
    }

    @Test
    fun halfCompletedTasksReturns50Percent() {
        val state = createState(true, false)

        assertEquals(0.5f, state.progress, 0.0001f)
        assertEquals(50, state.progressPercent)
    }
}