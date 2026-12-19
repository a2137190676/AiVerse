package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.tool.AgentTool
import com.aiverse.feature.agent.domain.tool.ToolCall
import com.aiverse.feature.agent.domain.workflow.AgentEvent
import com.aiverse.feature.agent.domain.workflow.AgentWorkflow
import com.aiverse.feature.agent.domain.workflow.OptimizeResult
import com.aiverse.feature.plugins.domain.newmodel.PluginWorkflowDefinition
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/** 插件 Agent 工作流适配器：通过 `workflow.invoke` 启动/取消回合，并把插件事件映射成 [AgentEvent]。 */
class PluginAgentWorkflowAdapter(
    private val definition: PluginWorkflowDefinition,
    private val runtimeManager: PluginRuntimeManager,
    private val attachmentRegistry: PluginWorkflowAttachmentRegistry,
    private val workflowEventBus: PluginWorkflowEventBus
) : AgentWorkflow {
    private val pluginId get() = definition.pluginId
    private val caps = definition.capabilities

    private suspend fun invokeWorkflow(handler: String, args: JsonObject, timeoutMs: Long = 300_000L): JsonObject {
        val result = runtimeManager.invoke(
            pluginId = pluginId,
            version = definition.pluginVersion,
            runtime = definition.runtime,
            handler = handler,
            args = args,
            method = "workflow.invoke",
            timeoutMs = timeoutMs
        )
        return (result as? JsonObject) ?: JsonObject(emptyMap())
    }

    override fun executeEvents(userRequest: String, context: AgentContext, tools: List<AgentTool>): Flow<AgentEvent> = channelFlow {
        val turnId = UUID.randomUUID().toString()
        val sessionKey = "session:${context.sessionId.orEmpty()}"
        var terminalEmitting = false
        val materials = buildList {
            context.inputImages.forEachIndexed { index, image ->
                val localPath = image.path.takeIf { it.isNotBlank() && java.io.File(it).isFile }
                val inline = image.base64Data.takeIf { it.isNotBlank() }
                if (localPath != null || inline != null) {
                    add(PluginWorkflowAttachmentRegistry.Material(
                        fileName = image.path.substringAfterLast('/').takeIf { it.isNotBlank() } ?: "image-${index + 1}",
                        mimeType = image.mimeType,
                        localPath = localPath,
                        inlineBase64 = inline?.takeIf { localPath == null },
                        isImage = true
                    ))
                }
            }
        }
        var attachmentRunOpen = false
        try {
            val descriptors = if (caps.attachments && materials.isNotEmpty()) {
                val d = attachmentRegistry.openTurn(pluginId, sessionKey, turnId, materials)
                attachmentRunOpen = true
                d
            } else emptyList()
            val args = buildJsonObject {
                put("sessionId", context.sessionId.orEmpty())
                put("turnId", turnId)
                put("userRequest", userRequest)
                put("mode", context.mode.name.lowercase())
                put("workspacePath", context.projectRoot)
                if (descriptors.isNotEmpty()) {
                    put("attachments", buildJsonArray {
                        descriptors.forEach { d ->
                            add(buildJsonObject {
                                put("id", d.id); put("name", d.name); put("mimeType", d.mimeType)
                                put("size", d.size); put("isImage", d.isImage)
                            })
                        }
                    })
                }
                put("availableTools", buildJsonArray {
                    tools.forEach { tool -> add(JsonPrimitive(tool.name)) }
                })
            }
            val collected = kotlinx.coroutines.channels.Channel<JsonObject>(kotlinx.coroutines.channels.Channel.UNLIMITED)
            val unsubscribe = workflowEventBus.subscribe(pluginId, turnId) { collected.trySend(it) }
            try {
                val request = async(Dispatchers.IO) { runCatching { invokeWorkflow(definition.handlers.startTurn, args) } }
                var finished = false
                while (!finished && !request.isCompleted) {
                    while (true) {
                        val ev = collected.tryReceive().getOrNull() ?: break
                        if (emitMappedEvent(ev) { send(it) }) { terminalEmitting = true; finished = true }
                    }
                    if (!finished) kotlinx.coroutines.delay(20)
                }
                while (true) {
                    val ev = collected.tryReceive().getOrNull() ?: break
                    if (emitMappedEvent(ev) { send(it) }) { terminalEmitting = true; finished = true }
                }
                val result = request.await()
                result.onFailure { error ->
                    if (!terminalEmitting) send(AgentEvent.Failed(error.message ?: "Plugin workflow failed", "PLUGIN_WORKFLOW_FAILED"))
                    terminalEmitting = true
                }
                result.onSuccess { obj ->
                    val events = obj["events"] as? JsonArray
                    if (events != null) {
                        events.forEach { el -> (el as? JsonObject)?.let { ev ->
                            if (emitMappedEvent(ev) { send(it) }) terminalEmitting = true
                        } }
                    } else if (obj.isNotEmpty() && !terminalEmitting) {
                        if (emitMappedEvent(obj) { send(it) }) terminalEmitting = true
                        else {
                            val content = (obj["content"] as? JsonPrimitive)?.contentOrNull
                                ?: (obj["text"] as? JsonPrimitive)?.contentOrNull
                            if (!content.isNullOrEmpty()) send(AgentEvent.AssistantText(content = content))
                        }
                    }
                    if (!terminalEmitting) { send(AgentEvent.Completed); terminalEmitting = true }
                }
                if (!terminalEmitting) send(AgentEvent.Completed)
            } finally {
                unsubscribe()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            withContext(NonCancellable) {
                runCatching {
                    invokeWorkflow(definition.handlers.cancelTurn, buildJsonObject {
                        put("sessionId", context.sessionId.orEmpty()); put("turnId", turnId); put("reason", "cancelled")
                    }, 10_000L)
                }
            }
            throw e
        } catch (e: Exception) {
            send(AgentEvent.Failed(e.message ?: "Plugin workflow failed"))
        } finally {
            if (attachmentRunOpen) {
                withContext(NonCancellable) { runCatching { attachmentRegistry.closeRun(pluginId, turnId) } }
            }
        }
    }

    private suspend fun emitMappedEvent(event: JsonObject, emit: suspend (AgentEvent) -> Unit): Boolean {
        fun str(key: String): String? = (event[key] as? JsonPrimitive)?.contentOrNull
        when (str("type")) {
            "assistant.delta" -> {
                val msgId = str("messageId") ?: "workflow"
                emit(AgentEvent.AssistantDelta(accumulated = str("accumulated") ?: str("text") ?: str("delta").orEmpty(), messageId = msgId))
            }
            "reasoning.delta" -> {
                val msgId = str("messageId") ?: "workflow"
                emit(AgentEvent.ReasoningDelta(accumulated = str("accumulated") ?: str("text") ?: str("delta").orEmpty(), messageId = msgId))
            }
            "assistant.message" -> {
                val msgId = str("messageId") ?: UUID.randomUUID().toString()
                val toolCalls = (event["toolCalls"] as? JsonArray)?.mapNotNull { el ->
                    val o = el as? JsonObject ?: return@mapNotNull null
                    val id = (o["id"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
                    val name = (o["name"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
                    val arguments = (o["arguments"] as? JsonObject)?.mapValues { it.value } ?: emptyMap()
                    ToolCall(id, name, arguments)
                }.orEmpty()
                emit(AgentEvent.AssistantText(
                    content = str("content") ?: "", toolCalls = toolCalls,
                    reasoning = str("reasoning").orEmpty(),
                    messageId = msgId
                ))
            }
            "tool.started" -> {
                val id = str("callId") ?: str("id") ?: return false
                val name = str("toolName") ?: return false
                emit(AgentEvent.ToolCallStarted(id, name, str("argsPreview") ?: ""))
            }
            "tool.progress" -> {
                val id = str("callId") ?: str("id") ?: return false
                emit(AgentEvent.ToolCallProgress(id, str("toolName").orEmpty(), str("accumulated").orEmpty()))
            }
            "tool.finished", "tool.completed" -> {
                val id = str("callId") ?: str("id") ?: return false
                emit(AgentEvent.ToolCallFinished(
                    id = id, toolName = str("toolName").orEmpty(),
                    result = str("result") ?: str("content").orEmpty(),
                    isError = (event["isError"] as? JsonPrimitive)?.booleanOrNull ?: ((event["isError"] as? JsonPrimitive)?.contentOrNull == "true"),
                    argsPreview = str("argsPreview")
                ))
            }
            "turn.failed", "workflow.failed", "error" -> {
                emit(AgentEvent.Failed(str("error") ?: str("message") ?: "Plugin workflow failed", str("code")))
                return true
            }
            "turn.completed", "workflow.completed", "completed" -> {
                emit(AgentEvent.Completed); return true
            }
            "turn.cancelled", "workflow.cancelled" -> {
                emit(AgentEvent.Failed(str("reason") ?: "cancelled", "CANCELLED")); return true
            }
        }
        return false
    }

    override suspend fun compactSession(sessionId: String, onEvent: suspend (AgentEvent) -> Unit): Boolean {
        val handler = definition.handlers.compact ?: return false
        onEvent(AgentEvent.CompactionStarted(0))
        return runCatching {
            val res = invokeWorkflow(handler, buildJsonObject { put("sessionId", sessionId) })
            ((res["compacted"] as? JsonPrimitive)?.booleanOrNull) ?: true
        }.getOrDefault(false).also { onEvent(AgentEvent.CompactionFinished) }
    }

    override suspend fun generateTitle(sessionId: String, request: String): String? {
        val handler = definition.handlers.generateTitle ?: return null
        return runCatching {
            val res = invokeWorkflow(handler, buildJsonObject { put("sessionId", sessionId); put("request", request) })
            (res["title"] as? JsonPrimitive)?.contentOrNull
        }.getOrNull()
    }

    override suspend fun generateCommitMessage(diff: String): String? = null
    override suspend fun optimizeInput(sessionId: String, text: String, onDelta: suspend (String) -> Unit): OptimizeResult = OptimizeResult.NoChange
}
