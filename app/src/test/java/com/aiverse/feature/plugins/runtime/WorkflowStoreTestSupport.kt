package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import com.aiverse.feature.agent.domain.workflow.AgentWorkflow
import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.tool.AgentTool
import com.aiverse.feature.agent.domain.workflow.AgentEvent
import com.aiverse.feature.agent.domain.workflow.OptimizeResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.nio.file.Files

internal fun testUiMessage(
    id: String = "m1",
    role: MessageRole = MessageRole.ASSISTANT,
    content: String = "content",
    timestamp: Long = 1L,
    toolName: String? = null,
    toolArgs: String? = null,
    isError: Boolean = false,
    reasoning: String? = null
) = AgentUIMessage(
    id = id,
    role = role,
    content = content,
    timestamp = timestamp,
    toolName = toolName,
    toolArgs = toolArgs,
    isError = isError,
    reasoning = reasoning
)

internal fun newStoreDirectory() = Files.createTempDirectory("workflow-store-test").toFile()

internal class RegistryStubWorkflow : AgentWorkflow {
    override fun executeEvents(userRequest: String, context: AgentContext, tools: List<AgentTool>): Flow<AgentEvent> = flowOf(AgentEvent.Completed)
    override suspend fun compactSession(sessionId: String, onEvent: suspend (AgentEvent) -> Unit): Boolean = false
    override suspend fun generateTitle(sessionId: String, request: String): String? = null
    override suspend fun generateCommitMessage(diff: String): String? = null
    override suspend fun optimizeInput(sessionId: String, text: String, onDelta: suspend (String) -> Unit): OptimizeResult = OptimizeResult.NoChange
}
