package com.example.smartstudy.feature.today

import com.example.smartstudy.core.model.StudyTask
import org.junit.Assert.*
import org.junit.Test

class TaskEditorStateTest {

    @Test
    fun defaultStateRequiresTitle() {
        assertFalse(TaskEditorState().isValid)
    }

    @Test
    fun validTitleProducesValidState() {
        val state = TaskEditorState(
            title = "DevOps"
        )

        assertTrue(state.isValid)
    }

    @Test
    fun hoursAndMinutesAreConvertedCorrectly() {
        val state = TaskEditorState(
            estimatedHours = "2",
            estimatedMinutes = "30"
        )

        assertEquals(150, state.totalMinutes)
    }

    @Test
    fun invalidDurationIsRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            estimatedHours = "-1",
            estimatedMinutes = "0"
        )

        assertFalse(state.isValid)
    }

    @Test
    fun zeroDurationIsRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            estimatedHours = "0",
            estimatedMinutes = "0"
        )

        assertFalse(state.isValid)
    }

    @Test
    fun invalidMinutesAreRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            estimatedMinutes = "60"
        )

        assertFalse(state.isValid)
    }

    @Test
    fun invalidPriorityIsRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            priority = 4
        )

        assertFalse(state.isValid)
    }

    @Test
    fun creatingTaskTrimsTitle() {
        val task = TaskEditorState(
            title = "  DevOps  "
        ).toTask()

        assertEquals("DevOps", task.title)
        assertTrue(task.id.isNotBlank())
    }

    @Test
    fun existingTaskIsConvertedToEditorState() {
        val task = StudyTask(
            id = "1",
            title = "DevOps",
            priority = 3,
            estimatedMinutes = 150
        )

        val state = TaskEditorState.fromTask(task)

        assertTrue(state.isEditing)
        assertEquals("1", state.taskId)
        assertEquals("2", state.estimatedHours)
        assertEquals("30", state.estimatedMinutes)
        assertEquals(3, state.priority)
    }

    @Test
    fun editingPreservesTaskIdentityAndCompletion() {
        val original = StudyTask(
            id = "1",
            title = "Old title",
            completed = true,
            createdAt = 1000L
        )

        val updated = TaskEditorState
            .fromTask(original)
            .copy(title = "New title")
            .toTask(original)

        assertEquals("1", updated.id)
        assertEquals("New title", updated.title)
        assertEquals(1000L, updated.createdAt)
        assertTrue(updated.completed)
    }
}