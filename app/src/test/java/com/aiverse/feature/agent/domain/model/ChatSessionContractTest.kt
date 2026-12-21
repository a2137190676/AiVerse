package com.aiverse.feature.agent.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatSessionContractTest {
    @Test fun defaultsMatchNewConversation() {
        val s = ChatSession(id = "s", title = "t", createdAt = 1L, updatedAt = 2L)
        assertEquals("", s.workspacePath)
        assertEquals(AgentMode.BUILD, s.mode)
        assertNull(s.modeBeforePlan)
        assertNull(s.goal)
        assertNull(s.goalStatus)
        assertEquals(ReasoningEffort.MEDIUM, s.reasoningEffort)
        assertEquals(ServiceTier.STANDARD, s.serviceTier)
        assertEquals(false, s.isPinned)
        assertNull(s.parentId)
        assertNull(s.workflowId)
    }

    @Test fun childAndWorkflowFieldsSurviveCopy() {
        val base = ChatSession(id = "s", title = "t", createdAt = 1L, updatedAt = 2L)
        val child = base.copy(parentId = "p", subagentType = "coder", workflowId = "p:f", workflowState = "{}")
        assertEquals("p", child.parentId)
        assertEquals("coder", child.subagentType)
        assertEquals("p:f", child.workflowId)
        assertEquals("{}", child.workflowState)
        assertNull(base.parentId)
        assertEquals(base, child.copy(parentId = null, subagentType = null, workflowId = null, workflowState = null))
    }

    @Test fun goalLifecycleFieldsRoundTrip() {
        val goal = ChatSession(
            id = "s", title = "t", createdAt = 1L, updatedAt = 2L,
            goal = "ship it", goalStatus = GoalStatus.ACTIVE, goalTurnCount = 3,
            goalStartInputTokens = 10, goalStartOutputTokens = 20
        )
        assertEquals("ship it", goal.goal)
        assertEquals(GoalStatus.ACTIVE, goal.goalStatus)
        assertEquals(3, goal.goalTurnCount)
        assertEquals(10, goal.goalStartInputTokens)
        assertEquals(20, goal.goalStartOutputTokens)
        assertEquals(goal, goal.copy())
        assertEquals(goal.hashCode(), goal.copy().hashCode())
        assertTrue(goal != goal.copy(goalStatus = GoalStatus.PAUSED))
    }

    @Test fun goalStatusesAreExhaustive() {
        assertEquals(listOf("ACTIVE", "PAUSED", "COMPLETED", "BLOCKED", "EXHAUSTED"), GoalStatus.entries.map { it.name })
    }

    @Test fun tokenAndPinFieldsAreIndependent() {
        val s = ChatSession(
            id = "s", title = "t", createdAt = 1L, updatedAt = 2L,
            totalInputTokens = 100, totalOutputTokens = 50, lastInputTokens = 30, isPinned = true
        )
        assertEquals(100, s.totalInputTokens)
        assertEquals(50, s.totalOutputTokens)
        assertEquals(30, s.lastInputTokens)
        assertTrue(s.isPinned)
        assertTrue(!s.copy(isPinned = false).isPinned)
    }
}
