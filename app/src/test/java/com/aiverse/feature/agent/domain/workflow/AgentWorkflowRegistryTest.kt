package com.aiverse.feature.agent.domain.workflow

import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.domain.tool.AgentTool
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentWorkflowRegistryTest {

    private class StubWorkflow : AgentWorkflow {
        override fun executeEvents(userRequest: String, context: AgentContext, tools: List<AgentTool>): Flow<AgentEvent> =
            flowOf(AgentEvent.Completed)
        override suspend fun compactSession(sessionId: String, onEvent: suspend (AgentEvent) -> Unit): Boolean = false
        override suspend fun generateTitle(sessionId: String, request: String): String? = null
        override suspend fun generateCommitMessage(diff: String): String? = null
        override suspend fun optimizeInput(
            sessionId: String,
            text: String,
            onDelta: suspend (String) -> Unit
        ): OptimizeResult = OptimizeResult.NoChange
    }

    @Test
    fun normalizeWorkflowId_mapsBlankAndBuiltinToNull() {
        val registry = AgentWorkflowRegistry(StubWorkflow())
        assertNull(registry.normalizeWorkflowId(null))
        assertNull(registry.normalizeWorkflowId("  "))
        assertNull(registry.normalizeWorkflowId(AgentWorkflowRegistry.BUILTIN_WORKFLOW_ID))
        assertEquals("demo:local", registry.normalizeWorkflowId(" demo:local "))
    }

    @Test
    fun pluginWorkflowRegistrationAndUnregisterUpdateDescriptors() {
        val registry = AgentWorkflowRegistry(StubWorkflow())
        val descriptor = WorkflowDescriptor(
            id = "demo.chat:flow",
            displayName = "Flow",
            pluginId = "demo.chat",
            capabilities = WorkflowCapabilities(attachments = true)
        )
        registry.syncPluginWorkflows("demo.chat", listOf(descriptor to StubWorkflow()))

        assertEquals(descriptor, registry.findDescriptor("demo.chat:flow"))
        assertTrue(registry.workflows.value.any { it.id == "demo.chat:flow" })
        assertNotNull(registry.resolve("demo.chat:flow"))

        registry.unregisterPlugin("demo.chat")
        assertNull(registry.findDescriptor("demo.chat:flow"))
        assertEquals(listOf(AgentWorkflowRegistry.BUILTIN_WORKFLOW_ID), registry.workflows.value.map { it.id })
    }
}
