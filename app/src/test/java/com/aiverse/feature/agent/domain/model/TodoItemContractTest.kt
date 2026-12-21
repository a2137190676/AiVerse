package com.aiverse.feature.agent.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TodoItemContractTest {
    private fun item() = TodoItem(id = "1", sessionId = "s", subject = "task", createdAt = 1L, updatedAt = 2L)

    @Test fun todoDefaults() {
        val t = item()
        assertEquals("", t.description)
        assertEquals(TodoStatus.PENDING, t.status)
        assertEquals(0, t.priority)
        assertEquals(0, t.order)
        assertEquals(t, t.copy())
    }

    @Test fun todoStatusTransitionsByCopy() {
        val t = item()
        assertEquals(TodoStatus.IN_PROGRESS, t.copy(status = TodoStatus.IN_PROGRESS).status)
        assertEquals(TodoStatus.COMPLETED, t.copy(status = TodoStatus.COMPLETED).status)
        assertEquals(listOf("PENDING", "IN_PROGRESS", "COMPLETED"), TodoStatus.entries.map { it.name })
        assertTrue(t.copy(subject = "x") != t)
    }

    @Test fun priorityAndOrderCanChangeIndependently() {
        val reordered = item().copy(priority = 5, order = 2, description = "detail")
        assertEquals(5, reordered.priority)
        assertEquals(2, reordered.order)
        assertEquals("detail", reordered.description)
        assertEquals("task", reordered.subject)
    }
}
