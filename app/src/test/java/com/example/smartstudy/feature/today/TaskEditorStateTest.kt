package com.example.smartstudy.feature.today

import com.example.smartstudy.core.model.EstimateSource
import com.example.smartstudy.core.model.StudyTask
import org.junit.Assert.*
import org.junit.Test

class TaskEditorStateTest {

    @Test
    fun defaultStateRequiresTitle() {
        assertFalse(TaskEditorState().isValid)
    }

    @Test
    fun titleAloneIsEnoughToCreateTask() {
        val state = TaskEditorState(
            title = "DevOps"
        )

        assertTrue(state.isValid)
        assertNull(state.estimatedMinutes)

        assertEquals(
            EstimateSource.UNKNOWN,
            state.estimateSource
        )
    }

    @Test
    fun manualEstimateIsValid() {
        val state = TaskEditorState(
            title = "DevOps"
        ).withManualEstimate(150)

        assertTrue(state.isValid)
        assertEquals(150, state.estimatedMinutes)

        assertEquals(
            EstimateSource.MANUAL,
            state.estimateSource
        )
    }

    @Test
    fun estimateCanBeRemoved() {
        val state = TaskEditorState(
            title = "DevOps"
        ).withManualEstimate(150)
            .withoutEstimate()

        assertTrue(state.isValid)
        assertNull(state.estimatedMinutes)

        assertEquals(
            EstimateSource.UNKNOWN,
            state.estimateSource
        )
    }

    @Test
    fun zeroDurationIsRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            estimatedMinutes = 0,
            estimateSource = EstimateSource.MANUAL
        )

        assertFalse(state.isValid)
    }

    @Test
    fun negativeDurationIsRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            estimatedMinutes = -30,
            estimateSource = EstimateSource.MANUAL
        )

        assertFalse(state.isValid)
    }

    @Test
    fun estimateWithoutSourceIsRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            estimatedMinutes = 60
        )

        assertFalse(state.isValid)
    }

    @Test
    fun sourceWithoutEstimateIsRejected() {
        val state = TaskEditorState(
            title = "DevOps",
            estimateSource = EstimateSource.MANUAL
        )

        assertFalse(state.isValid)
    }

    @Test
    fun aiEstimateIsSupported() {
        val state = TaskEditorState(
            title = "DevOps",
            estimatedMinutes = 180,
            estimateSource = EstimateSource.AI
        )

        assertTrue(state.isValid)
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
        assertNull(task.estimatedMinutes)
    }

    @Test
    fun sourceUrlIsPreserved() {
        val task = TaskEditorState(
            title = "DevOps",
            sourceUrl = " https://example.com/task "
        ).toTask()

        assertEquals(
            "https://example.com/task",
            task.sourceUrl
        )
    }

    @Test
    fun emptySourceUrlBecomesNull() {
        val task = TaskEditorState(
            title = "DevOps"
        ).toTask()

        assertNull(task.sourceUrl)
    }

    @Test
    fun existingTaskIsConvertedToEditorState() {
        val task = StudyTask(
            id = "1",
            title = "DevOps",
            priority = 3,
            estimatedMinutes = 150,
            estimateSource = EstimateSource.MANUAL
        )

        val state = TaskEditorState.fromTask(task)

        assertTrue(state.isEditing)
        assertEquals("1", state.taskId)
        assertEquals(150, state.estimatedMinutes)
        assertEquals(3, state.priority)

        assertEquals(
            EstimateSource.MANUAL,
            state.estimateSource
        )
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