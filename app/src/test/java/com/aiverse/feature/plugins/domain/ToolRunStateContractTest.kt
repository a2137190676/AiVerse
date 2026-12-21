package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolRunStateContractTest {
    @Test fun defaultStateIsIdleAndEmpty() {
        val s = ToolRunState()
        assertEquals(ToolRunPhase.IDLE, s.phase)
        assertTrue(s.lines.isEmpty())
        assertNull(s.exitCode)
        assertNull(s.tabId)
        assertNull(s.command)
    }

    @Test fun phasesCoverLifecycle() {
        assertEquals(listOf("IDLE", "RUNNING", "SUCCESS", "FAILED", "CANCELLED"), ToolRunPhase.entries.map { it.name })
    }

    @Test fun copyUpdatesOnlyRequestedFields() {
        val base = ToolRunState(phase = ToolRunPhase.RUNNING, lines = listOf("a"), tabId = "t", command = "echo")
        val done = base.copy(phase = ToolRunPhase.SUCCESS, exitCode = 0, lines = base.lines + "b")
        assertEquals(ToolRunPhase.SUCCESS, done.phase)
        assertEquals(listOf("a", "b"), done.lines)
        assertEquals(0, done.exitCode)
        assertEquals("t", done.tabId)
        assertEquals("echo", done.command)
        assertEquals(listOf("a"), base.lines)
    }

    @Test fun equalityUsesAllFields() {
        val a = ToolRunState(ToolRunPhase.FAILED, listOf("x"), 1, "t", "cmd")
        assertEquals(a, a.copy())
        assertEquals(a.hashCode(), a.copy(lines = listOf("x")).hashCode())
        assertTrue(a != a.copy(exitCode = 2))
    }
}
