package com.aiverse.feature.agent.data.local.entity

import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.domain.model.GoalStatus
import com.aiverse.feature.agent.domain.model.ReasoningEffort
import com.aiverse.feature.agent.domain.model.ServiceTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatSessionEntityContractTest {
    private fun entity() = ChatSessionEntity(id = "id", title = "T", createdAt = 1L, updatedAt = 2L)

    @Test fun defaultsMatchDomainDefaults() {
        val e = entity()
        assertEquals("", e.workspacePath)
        assertEquals("BUILD", e.mode)
        assertNull(e.modeBeforePlan)
        assertEquals("MEDIUM", e.reasoningEffort)
        assertEquals("STANDARD", e.serviceTier)
        assertEquals(0, e.goalTurnCount)
        assertEquals(false, e.isPinned)
        assertNull(e.workflowId)
    }

    @Test fun toDomainMapsValidValues() {
        val e = entity().copy(
            workspacePath = "/w", mode = "PLAN", modeBeforePlan = "AUTO", goal = "g",
            goalStatus = "ACTIVE", reasoningEffort = "HIGH", serviceTier = "FAST",
            providerId = "p", model = "m", workflowId = "p:f", workflowState = "{}"
        )
        val d = e.toDomain()
        assertEquals("/w", d.workspacePath)
        assertEquals(AgentMode.PLAN, d.mode)
        assertEquals(AgentMode.AUTO, d.modeBeforePlan)
        assertEquals("g", d.goal)
        assertEquals(GoalStatus.ACTIVE, d.goalStatus)
        assertEquals(ReasoningEffort.HIGH, d.reasoningEffort)
        assertEquals(ServiceTier.FAST, d.serviceTier)
        assertEquals("p", d.providerId)
        assertEquals("m", d.model)
        assertEquals("p:f", d.workflowId)
        assertEquals("{}", d.workflowState)
    }

    @Test fun toDomainFallsBackOnInvalidEnumStrings() {
        val d = entity().copy(
            mode = "BAD", modeBeforePlan = "BAD", goalStatus = "BAD",
            reasoningEffort = "BAD", serviceTier = "BAD"
        ).toDomain()
        assertEquals(AgentMode.BUILD, d.mode)
        assertNull(d.modeBeforePlan)
        assertNull(d.goalStatus)
        assertEquals(ReasoningEffort.MEDIUM, d.reasoningEffort)
        assertEquals(ServiceTier.STANDARD, d.serviceTier)
    }

    @Test fun allEnumValuesRoundTripThroughToDomain() {
        AgentMode.entries.forEach { assertEquals(it, entity().copy(mode = it.name).toDomain().mode) }
        GoalStatus.entries.forEach { assertEquals(it, entity().copy(goalStatus = it.name).toDomain().goalStatus) }
        ReasoningEffort.entries.forEach { assertEquals(it, entity().copy(reasoningEffort = it.name).toDomain().reasoningEffort) }
        ServiceTier.entries.forEach { assertEquals(it, entity().copy(serviceTier = it.name).toDomain().serviceTier) }
    }
}
