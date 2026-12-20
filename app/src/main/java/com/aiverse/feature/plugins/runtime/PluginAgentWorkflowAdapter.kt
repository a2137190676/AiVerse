package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.model.AgentMessage
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.domain.provider.RetryErrorInfo
import com.aiverse.feature.agent.domain.provider.RetryErrorKind
import com.aiverse.feature.agent.domain.tool.AgentTool
import com.aiverse.feature.agent.domain.tool.ToolCall
import com.aiverse.feature.agent.domain.workflow.AgentEvent
import com.aiverse.feature.agent.domain.workflow.AgentWorkflow
import com.aiverse.feature.agent.domain.workflow.OptimizeResult
import com.aiverse.feature.plugins.domain.newmodel.PluginWorkflowDefinition
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/** 插件 Agent 工作流适配器：通过 `workflow.invoke` 启动/取消回合，并把插件事件映射成 [AgentEvent]。 */
class PluginAgentWorkflowAdapter(
    private val definition: PluginWorkflowDefinition,
    private val runtimeManager: PluginRuntimeManager,
    private val attachmentRegistry: PluginWorkflowAttachmentRegistry,
    private val workflowEventBus: PluginWorkflowEventBus,
    private val hookDispatcher: PluginHookDispatcher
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
        val streamState = TurnStreamState(context.sessionId)
        var terminalEmitting = false
        val materials = buildAttachmentMaterials(context)
        var attachmentRunOpen = false
        val hookSessionId = context.sessionId
        val hookRunId = UUID.randomUUID().toString()
        val hookScope = if (context.agentDefinition == null) "main" else "subagent"
        val hookAgentName = context.agentDefinition?.name
        val toolCallIds = HashSet<String>()
        var runStatus = "success"
        var runErrorCode: String? = null
        suspend fun forward(event: AgentEvent) {
            when (event) {
                is AgentEvent.ToolCallStarted -> toolCallIds.add(event.id)
                is AgentEvent.ToolCallFinished -> toolCallIds.add(event.id)
                is AgentEvent.Failed -> { runStatus = "error"; runErrorCode = event.reasonCode }
                else -> Unit
            }
            send(event)
        }
        if (hookSessionId != null) {
            hookDispatcher.dispatchRunStarted(hookSessionId, hookRunId, context.mode.name, hookScope, hookAgentName)
        }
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
                context.providerId?.takeIf { it.isNotBlank() }?.let { put("providerId", it) }
                context.model?.takeIf { it.isNotBlank() }?.let { put("model", it) }
                context.reasoningEffort?.takeIf { it.isNotBlank() }?.let { put("reasoningEffort", it) }
                context.workflowState?.takeIf { it.isNotBlank() }?.let {
                    put("workflowState", encodeWorkflowStateElement(it))
                }
                put("recentMessages", buildRecentMessages(context.history))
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
            suspend fun runViaEventBus() {
                val collected = kotlinx.coroutines.channels.Channel<JsonObject>(kotlinx.coroutines.channels.Channel.UNLIMITED)
                val unsubscribe = workflowEventBus.subscribe(pluginId, turnId) { collected.trySend(it) }
                try {
                    val request = async(Dispatchers.IO) { runCatching { invokeWorkflow(definition.handlers.startTurn, args) } }
                    var finished = false
                    while (!finished && !request.isCompleted) {
                        while (true) {
                            val ev = collected.tryReceive().getOrNull() ?: break
                            if (emitMappedEvent(ev, streamState) { forward(it) }) { terminalEmitting = true; finished = true }
                        }
                        if (!finished) kotlinx.coroutines.delay(20)
                    }
                    while (true) {
                        val ev = collected.tryReceive().getOrNull() ?: break
                        if (emitMappedEvent(ev, streamState) { forward(it) }) { terminalEmitting = true; finished = true }
                    }
                    val result = request.await()
                    result.onFailure { error ->
                        if (!terminalEmitting) forward(AgentEvent.Failed(error.message ?: "Plugin workflow failed", "PLUGIN_WORKFLOW_FAILED"))
                        terminalEmitting = true
                    }
                    result.onSuccess { obj ->
                        val events = obj["events"] as? JsonArray
                        if (events != null) {
                            events.forEach { el -> (el as? JsonObject)?.let { ev ->
                                if (emitMappedEvent(ev, streamState) { forward(it) }) terminalEmitting = true
                            } }
                        } else if (obj.isNotEmpty() && !terminalEmitting) {
                            if (emitMappedEvent(obj, streamState) { forward(it) }) terminalEmitting = true
                            else {
                                val content = (obj["content"] as? JsonPrimitive)?.contentOrNull
                                    ?: (obj["text"] as? JsonPrimitive)?.contentOrNull
                                if (!content.isNullOrEmpty()) forward(AgentEvent.AssistantText(content = content))
                            }
                        }
                        if (obj.containsKey("workflowState") && streamState.sessionId != null) {
                            persistWorkflowState(obj["workflowState"]) { forward(it) }
                        }
                        if (!terminalEmitting) { forward(AgentEvent.Completed); terminalEmitting = true }
                    }
                    if (!terminalEmitting) { forward(AgentEvent.Completed); terminalEmitting = true }
                } finally {
                    unsubscribe()
                }
            }
            try {
                runtimeManager.openWorkflowStream(
                    pluginId = pluginId,
                    version = definition.pluginVersion,
                    runtime = definition.runtime,
                    handler = definition.handlers.startTurn,
                    args = args
                ).collect { chunk ->
                    val eventObj = extractChunkEvent(chunk) ?: return@collect
                    if (emitMappedEvent(eventObj, streamState) { forward(it) }) terminalEmitting = true
                }
                if (!terminalEmitting) { forward(AgentEvent.Completed); terminalEmitting = true }
            } catch (e: PluginProcessException) {
                if (e.code in STREAM_FALLBACK_CODES) {
                    runViaEventBus()
                } else {
                    throw e
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            runStatus = "cancelled"
            withContext(NonCancellable) {
                runCatching {
                    invokeWorkflow(definition.handlers.cancelTurn, buildJsonObject {
                        put("sessionId", context.sessionId.orEmpty()); put("turnId", turnId); put("reason", "cancelled")
                    }, 10_000L)
                }
            }
            throw e
        } catch (e: Exception) {
            runStatus = "error"
            runErrorCode = "PLUGIN_WORKFLOW_FAILED"
            forward(AgentEvent.Failed(e.message ?: "Plugin workflow failed", "PLUGIN_WORKFLOW_FAILED"))
        } finally {
            if (hookSessionId != null) {
                runCatching {
                    hookDispatcher.dispatchRunFinished(
                        sessionId = hookSessionId,
                        runId = hookRunId,
                        mode = context.mode.name,
                        scope = hookScope,
                        agentName = hookAgentName,
                        status = runStatus,
                        toolCalls = toolCallIds.size,
                        errorCode = runErrorCode
                    )
                }
            }
            if (attachmentRunOpen) {
                withContext(NonCancellable) { runCatching { attachmentRegistry.closeRun(pluginId, turnId) } }
            }
        }
    }

    private fun extractChunkEvent(chunk: BinaryStreamChunk): JsonObject? {
        if (chunk.meta.containsKey("type")) return chunk.meta
        val nested = chunk.meta["event"] as? JsonObject
        if (nested != null) return nested
        if (chunk.payload.isNotEmpty()) {
            val text = chunk.payload.toString(Charsets.UTF_8)
            return runCatching { JSON.parseToJsonElement(text) as? JsonObject }.getOrNull()
        }
        return null
    }

    private fun buildAttachmentMaterials(context: AgentContext): List<PluginWorkflowAttachmentRegistry.Material> {
        val materials = context.inputAttachments.map { attachment ->
            val local = attachment.localPath.takeIf { it.isNotBlank() }
            val fallback = attachment.containerPath.takeIf { it.isNotBlank() }
            PluginWorkflowAttachmentRegistry.Material(
                fileName = attachment.fileName,
                mimeType = attachment.mimeType,
                localPath = local ?: fallback,
                isImage = attachment.isImage
            )
        }.toMutableList()
        val coveredPaths = context.inputAttachments
            .flatMap { listOf(it.containerPath, it.localPath) }
            .filter { it.isNotBlank() }
            .toMutableSet()
        val coveredInline = HashSet<String>()
        context.inputImages.forEachIndexed { index, image ->
            val path = image.path.trim()
            if (path.isNotEmpty() && path in coveredPaths) return@forEachIndexed
            if (path.isNotEmpty() && !coveredPaths.add(path)) return@forEachIndexed
            val inline = image.base64Data.takeIf { it.isNotBlank() }
            if (inline != null && !coveredInline.add(inline)) return@forEachIndexed
            val localPath = path.takeIf { it.isNotBlank() && java.io.File(it).isFile }
            if (localPath == null && inline == null) return@forEachIndexed
            val name = path.substringAfterLast('/').takeIf { it.isNotBlank() }
                ?: "image-${index + 1}.${imageExtension(image.mimeType)}"
            materials += PluginWorkflowAttachmentRegistry.Material(
                fileName = name,
                mimeType = image.mimeType,
                localPath = localPath,
                inlineBase64 = inline?.takeIf { localPath == null },
                isImage = true
            )
        }
        return materials
    }

    private fun imageExtension(mimeType: String): String = when (mimeType.trim().lowercase(Locale.ROOT)) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        "image/gif" -> "gif"
        else -> "jpg"
    }

    private fun buildRecentMessages(history: List<AgentMessage>): JsonArray {
        val trimmed = if (history.size > MAX_RECENT_MESSAGES) history.takeLast(MAX_RECENT_MESSAGES) else history
        return buildJsonArray {
            for (msg in trimmed) {
                when (msg) {
                    is AgentMessage.UserMessage -> add(buildJsonObject {
                        put("id", msg.id)
                        put("role", "user")
                        put("content", truncateText(msg.content, MAX_HISTORY_TEXT_CHARS))
                    })
                    is AgentMessage.AssistantMessage -> add(buildJsonObject {
                        put("id", msg.id)
                        put("role", "assistant")
                        put("content", truncateText(msg.content, MAX_HISTORY_TEXT_CHARS))
                        if (msg.reasoning.isNotBlank()) {
                            put("reasoning", truncateText(msg.reasoning, MAX_HISTORY_TEXT_CHARS))
                        }
                        if (msg.toolCalls.isNotEmpty()) {
                            put("toolCalls", buildJsonArray {
                                for (tc in msg.toolCalls) {
                                    add(buildJsonObject {
                                        put("id", tc.id)
                                        put("name", tc.name)
                                        val argsJson = JsonObject(tc.arguments)
                                        val serialized = argsJson.toString()
                                        if (serialized.length > MAX_TOOL_ARGS_CHARS) {
                                            put("arguments", serialized.take(MAX_TOOL_ARGS_CHARS))
                                            put("argumentsTruncated", true)
                                        } else {
                                            put("arguments", argsJson)
                                        }
                                    })
                                }
                            })
                        }
                    })
                    is AgentMessage.ToolResultMessage -> add(buildJsonObject {
                        put("id", msg.messageId)
                        put("role", "tool")
                        put("toolName", msg.toolName)
                        put("toolCallId", msg.id)
                        put("content", truncateText(msg.modelResult ?: msg.result, MAX_HISTORY_TEXT_CHARS))
                    })
                }
            }
        }
    }

    private fun truncateText(text: String, maxChars: Int): String =
        if (text.length <= maxChars) text else text.take(maxChars)

    private suspend fun persistWorkflowState(raw: JsonElement?, emit: suspend (AgentEvent) -> Unit) {
        val serialized = when (raw) {
            null, JsonNull -> null
            is JsonPrimitive -> if (raw.isString) raw.content else raw.toString()
            else -> raw.toString()
        }
        emit(AgentEvent.WorkflowStateChanged(serialized))
    }

    private fun encodeWorkflowStateElement(raw: String): JsonElement {
        val trimmed = raw.trim()
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            val parsed = runCatching { Json.parseToJsonElement(trimmed) }.getOrNull()
            if (parsed != null) return parsed
        }
        return JsonPrimitive(raw)
    }

    private suspend fun emitMappedEvent(
        eventObj: JsonObject,
        state: TurnStreamState,
        emit: suspend (AgentEvent) -> Unit
    ): Boolean {
        fun str(key: String): String? = (eventObj[key] as? JsonPrimitive)?.contentOrNull
        fun int(key: String): Int? = (eventObj[key] as? JsonPrimitive)?.intOrNull
        fun bool(key: String): Boolean? = (eventObj[key] as? JsonPrimitive)?.booleanOrNull

        when (str("type")) {
            "assistant.delta" -> {
                val msgId = state.resolveMessageId(str("messageId"))
                val accumulated = str("accumulated")
                val text = if (accumulated != null) {
                    state.assistantBuffer.setLength(0)
                    state.assistantBuffer.append(accumulated)
                    accumulated
                } else {
                    val delta = str("text") ?: str("delta").orEmpty()
                    state.assistantBuffer.append(delta)
                    state.assistantBuffer.toString()
                }
                emit(AgentEvent.AssistantDelta(accumulated = text, messageId = msgId))
            }
            "reasoning.delta" -> {
                val msgId = state.resolveMessageId(str("messageId"))
                val accumulated = str("accumulated")
                val text = if (accumulated != null) {
                    state.reasoningBuffer.setLength(0)
                    state.reasoningBuffer.append(accumulated)
                    accumulated
                } else {
                    val delta = str("text") ?: str("delta").orEmpty()
                    state.reasoningBuffer.append(delta)
                    state.reasoningBuffer.toString()
                }
                emit(AgentEvent.ReasoningDelta(accumulated = text, messageId = msgId))
            }
            "assistant.message" -> {
                val msgId = state.resolveMessageId(str("messageId"))
                val content = str("content") ?: state.assistantBuffer.toString()
                val reasoning = str("reasoning") ?: state.reasoningBuffer.toString()
                val toolCalls = parseToolCalls(eventObj["toolCalls"] as? JsonArray)
                val usage = eventObj["usage"] as? JsonObject
                val inputTokens = int("inputTokens") ?: (usage?.get("input") as? JsonPrimitive)?.intOrNull ?: 0
                val outputTokens = int("outputTokens") ?: (usage?.get("output") as? JsonPrimitive)?.intOrNull ?: 0
                val cachedInputTokens = int("cachedInputTokens")
                    ?: (usage?.get("cachedInput") as? JsonPrimitive)?.intOrNull ?: 0
                if (eventObj.containsKey("workflowState") && state.sessionId != null) {
                    persistWorkflowState(eventObj["workflowState"], emit)
                }
                emit(AgentEvent.AssistantText(
                    content = content,
                    toolCalls = toolCalls,
                    reasoning = reasoning,
                    signature = str("signature").orEmpty(),
                    inputTokens = inputTokens,
                    outputTokens = outputTokens,
                    cachedInputTokens = cachedInputTokens,
                    thinkingBlocksJson = str("thinkingBlocksJson").orEmpty(),
                    messageId = msgId
                ))
                state.resetTurnBuffers()
            }
            "tool.preparing" -> {
                val toolName = str("toolName") ?: return false
                emit(AgentEvent.ToolCallPreparing(toolName = toolName))
            }
            "tool.started" -> {
                val id = str("callId") ?: str("id") ?: return false
                val name = str("toolName") ?: return false
                val argsPreview = str("argsPreview") ?: elementToArgsPreview(eventObj["arguments"])
                state.toolNames[id] = name
                state.toolBuffers.remove(id)
                emit(AgentEvent.ToolCallStarted(id, name, argsPreview))
            }
            "tool.progress" -> {
                val id = str("callId") ?: str("id") ?: return false
                val name = str("toolName") ?: state.toolNames[id].orEmpty()
                val accumulated = str("accumulated")
                val text = if (accumulated != null) {
                    state.toolBuffers[id] = StringBuilder(accumulated)
                    accumulated
                } else {
                    val chunk = str("chunk") ?: str("text").orEmpty()
                    state.toolBuffers.getOrPut(id) { StringBuilder() }.append(chunk).toString()
                }
                emit(AgentEvent.ToolCallProgress(id, name, text))
            }
            "tool.finished", "tool.completed" -> {
                val id = str("callId") ?: str("id") ?: return false
                val name = str("toolName") ?: state.toolNames[id].orEmpty()
                val status = str("status")?.lowercase(Locale.ROOT)
                val isError = bool("isError") ?: (status == "error")
                val errorText = str("error")?.takeIf { it.isNotBlank() }
                val resultText = if (isError && errorText != null) errorText else elementToText(eventObj["result"]) ?: errorText.orEmpty()
                state.toolBuffers.remove(id)
                emit(AgentEvent.ToolCallFinished(
                    id = id,
                    toolName = name,
                    result = resultText,
                    isError = isError,
                    argsPreview = str("argsPreview")
                ))
            }
            "retrying" -> {
                val attempt = int("attempt") ?: 1
                val maxRetries = int("maxRetries") ?: 1
                val statusCode = int("statusCode")
                emit(AgentEvent.Retrying(
                    attempt = attempt,
                    maxRetries = maxRetries,
                    error = RetryErrorInfo(
                        kind = parseRetryErrorKind(str("kind"), str("code"), statusCode),
                        statusCode = statusCode
                    )
                ))
            }
            "keySwitched" -> {
                val index = int("newIndex") ?: int("index") ?: 1
                val total = int("total") ?: 1
                emit(AgentEvent.KeySwitched(newIndex = index, total = total))
            }
            "contextUsage" -> {
                val inputTokens = int("inputTokens") ?: 0
                val inputBudget = int("inputBudget") ?: int("contextLimit") ?: 0
                emit(AgentEvent.ContextUsage(inputTokens, inputBudget, bool("estimated") ?: false))
            }
            "compaction.started" -> emit(AgentEvent.CompactionStarted(int("estimatedTokens") ?: 0))
            "compaction.finished" -> {
                if (eventObj.containsKey("workflowState") && state.sessionId != null) {
                    persistWorkflowState(eventObj["workflowState"], emit)
                }
                emit(AgentEvent.CompactionFinished)
            }
            "compaction.failed" -> {
                emit(AgentEvent.CompactionFailed(str("message") ?: str("reason") ?: "Compaction failed"))
            }
            "modeChanged" -> {
                val modeStr = str("mode") ?: return false
                val newMode = AgentMode.entries.firstOrNull { it.name.equals(modeStr, ignoreCase = true) } ?: return false
                emit(AgentEvent.ModeChanged(newMode, str("reason").orEmpty()))
            }
            "turn.failed", "workflow.failed", "failed", "error" -> {
                emit(AgentEvent.Failed(str("error") ?: str("message") ?: "Plugin workflow failed", str("code")))
                return true
            }
            "turn.completed", "workflow.completed", "completed" -> {
                if (eventObj.containsKey("workflowState") && state.sessionId != null) {
                    persistWorkflowState(eventObj["workflowState"], emit)
                }
                emit(AgentEvent.Completed); return true
            }
            "turn.cancelled", "workflow.cancelled" -> {
                emit(AgentEvent.Failed(str("reason") ?: "cancelled", "CANCELLED")); return true
            }
        }
        return false
    }

    private fun parseToolCalls(array: JsonArray?): List<ToolCall> = array?.mapNotNull { el ->
        val o = el as? JsonObject ?: return@mapNotNull null
        val id = (o["id"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
        val name = (o["name"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
        val arguments = when (val raw = o["arguments"]) {
            is JsonObject -> raw.mapValues { it.value }
            is JsonPrimitive -> (raw.contentOrNull?.let { runCatching { Json.parseToJsonElement(it) }.getOrNull() } as? JsonObject)?.mapValues { it.value }.orEmpty()
            else -> emptyMap()
        }
        ToolCall(id, name, arguments)
    }.orEmpty()

    private fun elementToText(el: JsonElement?): String? = when (el) {
        null, JsonNull -> null
        is JsonPrimitive -> el.content
        else -> el.toString()
    }

    private fun elementToArgsPreview(el: JsonElement?): String = when (el) {
        null, JsonNull -> ""
        is JsonPrimitive -> el.content
        else -> el.toString()
    }.let { if (it.length > 500) it.take(500) + "…" else it }

    private fun parseRetryErrorKind(kind: String?, code: String?, statusCode: Int?): RetryErrorKind {
        val normalized = (kind ?: code).orEmpty().lowercase(Locale.ROOT)
        return when {
            normalized == "rate_limit" || normalized.contains("rate_limit") || statusCode == 429 -> RetryErrorKind.RATE_LIMIT
            normalized == "server_overloaded" || normalized.contains("overload") || statusCode == 503 -> RetryErrorKind.SERVER_OVERLOADED
            normalized == "server_error" || normalized == "internal_error" || (statusCode != null && statusCode >= 500) -> RetryErrorKind.SERVER_ERROR
            normalized == "timeout" || normalized.contains("timeout") -> RetryErrorKind.TIMEOUT
            normalized == "connection_refused" -> RetryErrorKind.CONNECTION_REFUSED
            normalized == "dns_failed" -> RetryErrorKind.DNS_FAILED
            normalized == "connection_reset" -> RetryErrorKind.CONNECTION_RESET
            normalized == "ssl_error" -> RetryErrorKind.SSL_ERROR
            normalized == "network" -> RetryErrorKind.NETWORK
            else -> RetryErrorKind.UNKNOWN
        }
    }

    private class TurnStreamState(val sessionId: String?) {
        var activeMessageId: String? = null
        val assistantBuffer = StringBuilder()
        val reasoningBuffer = StringBuilder()
        val toolNames = mutableMapOf<String, String>()
        val toolBuffers = mutableMapOf<String, StringBuilder>()

        fun resolveMessageId(candidate: String?): String {
            if (!candidate.isNullOrBlank()) {
                activeMessageId = candidate
                return candidate
            }
            return activeMessageId ?: UUID.randomUUID().toString().also { activeMessageId = it }
        }

        fun resetTurnBuffers() {
            assistantBuffer.setLength(0)
            reasoningBuffer.setLength(0)
        }
    }

    override suspend fun compactSession(sessionId: String, onEvent: suspend (AgentEvent) -> Unit): Boolean {
        val handler = definition.handlers.compact ?: return false
        onEvent(AgentEvent.CompactionStarted(0))
        return runCatching {
            val res = invokeWorkflow(handler, buildJsonObject { put("sessionId", sessionId) })
            if (res.containsKey("workflowState")) persistWorkflowState(res["workflowState"], onEvent)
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
    private companion object {
        const val MAX_RECENT_MESSAGES = 20
        const val MAX_HISTORY_TEXT_CHARS = 4_000
        const val MAX_TOOL_ARGS_CHARS = 4_000
        val STREAM_FALLBACK_CODES = setOf(
            "PLUGIN_IPC_UNAVAILABLE",
            "PLUGIN_IPC_NOT_CONNECTED",
            "PLUGIN_IPC_CLOSED"
        )
        val JSON = Json { ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false }
    }

}
