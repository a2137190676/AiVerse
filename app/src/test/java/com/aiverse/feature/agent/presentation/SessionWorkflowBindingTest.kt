package com.aiverse.feature.agent.presentation

import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.data.local.entity.ChatSessionEntity
import com.aiverse.feature.agent.domain.session.SessionUseCase
import com.aiverse.feature.agent.domain.tool.AgentTool
import com.aiverse.feature.agent.domain.workflow.AgentEvent
import com.aiverse.feature.agent.domain.workflow.AgentWorkflow
import com.aiverse.feature.agent.domain.workflow.AgentWorkflowRegistry
import com.aiverse.feature.agent.domain.workflow.OptimizeResult
import com.aiverse.feature.agent.domain.workflow.WorkflowCapabilities
import com.aiverse.feature.agent.domain.workflow.WorkflowDescriptor
import com.aiverse.feature.plugins.domain.session.PluginSessionSummary
import com.aiverse.feature.plugins.runtime.PluginSessionSourceService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionWorkflowBindingTest {

    private class StubWorkflow : AgentWorkflow {
        override fun executeEvents(userRequest: String, context: AgentContext, tools: List<AgentTool>): Flow<AgentEvent> = flowOf(AgentEvent.Completed)
        override suspend fun compactSession(sessionId: String, onEvent: suspend (AgentEvent) -> Unit): Boolean = false
        override suspend fun generateTitle(sessionId: String, request: String): String? = null
        override suspend fun generateCommitMessage(diff: String): String? = null
        override suspend fun optimizeInput(sessionId: String, text: String, onDelta: suspend (String) -> Unit): OptimizeResult = OptimizeResult.NoChange
    }

    private fun session(pluginId: String = "demo.one", workflowId: String? = null) = PluginSessionSummary(
        id = "demo.one:remote|s1",
        sessionId = "s1",
        sourceKey = "demo.one:remote",
        sourceTitle = "remote",
        pluginId = pluginId,
        pluginName = pluginId,
        pluginVersion = "1.0.0",
        title = "Session",
        status = "idle",
        running = false,
        updatedAt = 1L,
        group = "g",
        hostName = "h",
        workspaceTitle = "w",
        workflowId = workflowId
    )

    private fun registry(): AgentWorkflowRegistry {
        val registry = AgentWorkflowRegistry(StubWorkflow())
        registry.syncPluginWorkflows("demo.one", listOf(
            WorkflowDescriptor("demo.one:flow", "Flow", "demo.one", WorkflowCapabilities(attachments = false)) to StubWorkflow()
        ))
        registry.syncPluginWorkflows("demo.other", listOf(
            WorkflowDescriptor("demo.other:flow", "Other", "demo.other", WorkflowCapabilities(attachments = true)) to StubWorkflow()
        ))
        return registry
    }

    @Test
    fun setSessionWorkflowExternal_writesActiveSummaryAndRegistry() {
        val vm = mockk<AIAgentViewModel>(relaxed = true)
        val active = MutableStateFlow<PluginSessionSummary?>(session())
        val sourceService = mockk<PluginSessionSourceService>(relaxed = true)
        every { vm._activePluginSession } returns active
        every { vm.workflowRegistry } returns registry()
        every { vm.pluginSessionSourceService } returns sourceService

        vm.setSessionWorkflow("demo.one:flow")

        assertEquals("demo.one:flow", active.value?.workflowId)
        verify(exactly = 1) { sourceService.updateWorkflowId("demo.one:remote", "s1", "demo.one:flow") }
    }

    @Test
    fun setSessionWorkflowExternal_rejectsCrossPluginAndClearsWithNull() {
        val vm = mockk<AIAgentViewModel>(relaxed = true)
        val active = MutableStateFlow<PluginSessionSummary?>(session(workflowId = "demo.one:flow"))
        val sourceService = mockk<PluginSessionSourceService>(relaxed = true)
        every { vm._activePluginSession } returns active
        every { vm.workflowRegistry } returns registry()
        every { vm.pluginSessionSourceService } returns sourceService

        vm.setSessionWorkflow("demo.other:flow")
        assertEquals("demo.one:flow", active.value?.workflowId)
        verify(exactly = 0) { sourceService.updateWorkflowId(any(), any(), any()) }

        vm.setSessionWorkflow(null)
        assertEquals(null, active.value?.workflowId)
        verify(exactly = 1) { sourceService.updateWorkflowId("demo.one:remote", "s1", null) }
    }

    @Test
    fun persistLocalSessionWorkflow_updatesStoredSession() = runBlocking {
        val vm = mockk<AIAgentViewModel>(relaxed = true)
        val sessionUseCase = mockk<SessionUseCase>(relaxed = true)
        every { vm._currentSessionId } returns MutableStateFlow("local-1")
        every { vm.sessionUseCase } returns sessionUseCase
        coEvery { sessionUseCase.getSessionById("local-1") } returns ChatSessionEntity(id = "local-1", title = "t", createdAt = 1L, updatedAt = 1L)

        vm.persistLocalSessionWorkflow("demo.one:flow")

        coVerify(exactly = 1) { sessionUseCase.updateWorkflow("local-1", "demo.one:flow", null) }
    }

    @Test
    fun persistLocalSessionWorkflow_skipsUnchangedValue() = runBlocking {
        val vm = mockk<AIAgentViewModel>(relaxed = true)
        val sessionUseCase = mockk<SessionUseCase>(relaxed = true)
        every { vm._currentSessionId } returns MutableStateFlow("local-1")
        every { vm.sessionUseCase } returns sessionUseCase
        coEvery { sessionUseCase.getSessionById("local-1") } returns ChatSessionEntity(id = "local-1", title = "t", createdAt = 1L, updatedAt = 1L, workflowId = "demo.one:flow")

        vm.persistLocalSessionWorkflow("demo.one:flow")

        coVerify(exactly = 0) { sessionUseCase.updateWorkflow(any(), any(), any()) }
    }

    @Test
    fun currentSessionRejectsAttachmentsForPluginWorkflowWithoutCapability() {
        val vm = mockk<AIAgentViewModel>(relaxed = true)
        val active = MutableStateFlow<PluginSessionSummary?>(session(workflowId = "demo.one:flow"))
        every { vm._activePluginSession } returns active
        every { vm.workflowRegistry } returns registry()

        assertTrue(vm.currentSessionRejectsAttachments())
        assertTrue(!vm.currentSessionUsesPluginAttachmentWorkflow())

        active.value = session(workflowId = "demo.other:flow")
        assertEquals(false, vm.currentSessionRejectsAttachments()) // cross-plugin workflow is ignored as unbound
    }

    @Test
    fun addPendingAttachmentRejectedKeepsExistingDraftAndAttachments() {
        val vm = mockk<AIAgentViewModel>(relaxed = true)
        val pending = MutableStateFlow<Map<String, List<com.aiverse.feature.agent.presentation.component.PendingUploadAttachment>>>(emptyMap())
        val existing = com.aiverse.feature.agent.presentation.component.PendingUploadAttachment(
            fileName = "keep.txt", containerPath = "/w/keep.txt", localPath = "/tmp/keep.txt",
            mimeType = "text/plain", sizeBytes = 1
        )
        pending.value = mapOf("s1" to listOf(existing))
        every { vm._activePluginSession } returns MutableStateFlow(session(workflowId = "demo.one:flow"))
        every { vm.workflowRegistry } returns registry()
        every { vm._pendingAttachments } returns pending
        every { vm._currentSessionId } returns MutableStateFlow("demo.one:remote|s1")

        val added = vm.addPendingAttachment(com.aiverse.feature.agent.presentation.component.PendingUploadAttachment(
            fileName = "new.txt", containerPath = "/w/new.txt", localPath = "/tmp/new.txt",
            mimeType = "text/plain", sizeBytes = 1
        ))

        assertEquals(false, added)
        assertEquals(listOf("keep.txt"), pending.value["s1"]?.map { it.fileName })
    }
}
