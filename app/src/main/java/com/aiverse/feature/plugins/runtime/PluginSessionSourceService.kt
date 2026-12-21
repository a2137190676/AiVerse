package com.aiverse.feature.plugins.runtime

import com.aiverse.core.util.FileLogger
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.session.PluginMessageBlock
import com.aiverse.feature.plugins.domain.session.PluginSessionAttachment
import com.aiverse.feature.plugins.domain.session.PluginSessionAttachmentChunk
import com.aiverse.feature.plugins.domain.session.PluginSessionGroup
import com.aiverse.feature.plugins.domain.session.PluginSessionListResult
import com.aiverse.feature.plugins.domain.session.PluginSessionMessage
import com.aiverse.feature.plugins.domain.session.PluginSessionPage
import com.aiverse.feature.plugins.domain.session.PluginSessionSource
import com.aiverse.feature.plugins.domain.session.PluginSessionSummary
import java.util.Base64
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * 把插件声明的 `sessionSources` 变成宿主可消费的外部会话/消息。
 *
 * 只负责调用插件 handler、校验并归一化 JSON；不把任何外部消息写入 Room。插件停用后
 * [listSessions] 自然返回空列表，不会留下孤儿会话。
 */
@Singleton
class PluginSessionSourceService @Inject constructor(
    private val pluginManager: PluginManager,
    private val runtimeManager: PluginRuntimeManager,
    private val registry: PluginSessionRegistry,
    private val workflowMessageStore: PluginSessionWorkflowMessageStore
) {
    private data class AttachmentIdentity(
        val pluginId: String,
        val sourceKey: String,
        val sessionId: String,
        val messageId: String,
        val attachmentId: String,
        val mimeType: String?,
        val size: Long
    )

    private val attachmentLock = Any()
    private val attachmentIndex = object : LinkedHashMap<String, AttachmentIdentity>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AttachmentIdentity>?): Boolean =
            size > MAX_TRACKED_ATTACHMENTS
    }

    /** 侧栏直接消费的插件分组；插件清单同步后立即出现占位，会话列表由插件异步推送。 */
    val sessionGroups: StateFlow<List<PluginSessionGroup>>
        get() = registry.groups

    /** 当前启用且声明了会话源的插件数量；侧栏入口据此决定是否显示。 */
    fun sourceCount(): Int = activeSources().size

    /** 把当前生效的插件会话源同步成侧栏占位分组（不等待插件返回任何会话数据）。 */
    suspend fun syncDeclaredSources() {
        pluginManager.ensureLoaded()
        registry.syncSources(activeSources())
    }

    /**
     * 通知插件刷新会话列表。插件应立即返回，随后通过 `host.sessionSource.setSessions`
     * 异步推送结果；未声明 refresh handler 的插件标记为加载失败，避免侧栏一直转圈。
     *
     * 错误以稳定码形式写入 [PluginSessionGroup.error]，由 UI 层解析成本地化文案。
     */
    suspend fun requestRefresh() {
        pluginManager.ensureLoaded()
        for (source in activeSources()) {
            val handler = source.handlers.refresh
            if (handler == null) {
                // 新版 sessions 允许不声明 refresh；由插件主动推送，不视为错误。
                if (source.protocol != PluginSessionSource.PROTOCOL_SESSIONS) {
                    registry.setError(
                        pluginId = source.pluginId,
                        sourceId = source.key.substringAfterLast(':'),
                        error = ERROR_REFRESH_UNSUPPORTED
                    )
                }
                continue
            }
            runCatching {
                val response = if (source.protocol == PluginSessionSource.PROTOCOL_SESSIONS) {
                    invokeExternal(
                        source = source,
                        handler = handler,
                        args = buildJsonObject {
                            put("sourceId", source.key.substringAfterLast(':'))
                            put("sourceKey", source.key)
                        },
                        timeoutMs = REFRESH_TIMEOUT_MS
                    )
                } else {
                    invoke(
                        source = source,
                        handler = handler,
                        args = buildJsonObject { put("sourceId", source.key.substringAfterLast(':')) },
                        timeoutMs = REFRESH_TIMEOUT_MS
                    )
                }
                if (source.protocol == PluginSessionSource.PROTOCOL_SESSIONS) {
                    val parsed = parseSessions(source, response)
                    if (parsed.isNotEmpty()) {
                        registry.setSessions(source.pluginId, source.key.substringAfterLast(':'), parsed)
                    }
                }
            }.onFailure {
                FileLogger.w(TAG, "sessionSource.refresh failed: ${source.key}", it)
                registry.setError(
                    pluginId = source.pluginId,
                    sourceId = source.key.substringAfterLast(':'),
                    error = "$ERROR_REFRESH_FAILED:${it.message ?: it.javaClass.simpleName}"
                )
            }
        }
    }

    suspend fun listSessions(): PluginSessionListResult {
        pluginManager.ensureLoaded()
        val sources = activeSources()
        if (sources.isEmpty()) return PluginSessionListResult(emptyList())

        val sessions = mutableListOf<PluginSessionSummary>()
        val errors = mutableListOf<String>()
        for (source in sources) {
            if (source.protocol == PluginSessionSource.PROTOCOL_SESSIONS) continue
            try {
                val response = invoke(
                    source = source,
                    handler = source.handlers.listSessions,
                    args = buildJsonObject {
                        put("offset", 0)
                        put("limit", 200)
                    }
                )
                sessions += parseSessions(source, response)
                errors += parseErrors(response)
            } catch (error: Exception) {
                FileLogger.w(TAG, "listSessions failed: ${source.key}", error)
                errors += "${source.title}:${error.message ?: error.javaClass.simpleName}"
            }
        }
        sessions.sortWith(compareByDescending<PluginSessionSummary> { it.updatedAt ?: 0L }
            .thenBy { it.title })
        return PluginSessionListResult(sessions, errors)
    }

    suspend fun readSession(
        sourceKey: String,
        sessionId: String,
        cursor: JsonElement? = null,
        maxMessages: Int = 50
    ): PluginSessionPage {
        val source = activeSources().firstOrNull { it.key == sourceKey }
            ?: throw IllegalStateException("PLUGIN_SESSION_SOURCE_NOT_FOUND")
        val response = if (source.protocol == PluginSessionSource.PROTOCOL_SESSIONS) {
            val prefix = "${source.key}|"
            val rawSessionId = if (sessionId.startsWith(prefix)) sessionId.removePrefix(prefix) else sessionId
            invokeExternal(
                source = source,
                handler = source.handlers.readSession,
                args = buildJsonObject {
                    put("sourceId", source.key.substringAfterLast(':'))
                    put("sourceKey", source.key)
                    put("sessionId", rawSessionId)
                    cursor?.let { put("cursor", it) }
                    put("maxMessages", maxMessages.coerceIn(1, 100))
                }
            )
        } else {
            invoke(
                source = source,
                handler = source.handlers.readSession,
                args = buildJsonObject {
                    put("sessionId", sessionId)
                    cursor?.let { put("cursor", it) }
                    put("maxMessages", maxMessages.coerceIn(1, 100))
                }
            )
        }
        val page = parsePage(response, sessionId)
        if (source.protocol == PluginSessionSource.PROTOCOL_SESSIONS) {
            rememberAttachments(source, stripCompositePrefix(source.key, sessionId), page.messages)
        }
        return page
    }

    internal fun parsePage(response: JsonElement, sessionId: String): PluginSessionPage {
        val root = response as? JsonObject ?: throw IllegalStateException("PLUGIN_SESSION_INVALID_RESPONSE")
        val messages = ((root["messages"] ?: root["items"]) as? JsonArray).orEmpty()
            .mapNotNull { parseMessage(it as? JsonObject) }
        val sessionObj = root["session"] as? JsonObject
        return PluginSessionPage(
            sessionId = root.string("sessionId") ?: sessionId,
            title = sessionObj?.string("title") ?: root.string("title").orEmpty(),
            status = sessionObj?.string("status") ?: root.string("status").orEmpty(),
            messages = messages,
            hasMore = root.bool("hasMore") == true,
            nextCursor = root["nextCursor"]?.takeUnless { it is JsonNull }
        )
    }

    /**
     * 向外部会话发送一条用户消息。
     *
     * 宿主生成 operationId（幂等键）随请求透传；返回 JSON 只表示插件已接受/入队，
     * 真正的消息与运行状态仍需调用方继续 [readSession] 拉取。插件未声明 sendMessage
     * handler 时抛出 `PLUGIN_SESSION_SEND_UNSUPPORTED`，由上层转成可展示错误。
     */
    suspend fun sendMessage(
        sourceKey: String,
        sessionId: String,
        message: String,
        attachments: List<PluginSessionAttachment> = emptyList()
    ): JsonElement {
        require(message.isNotBlank()) { "PLUGIN_SESSION_MESSAGE_EMPTY" }
        require(message.length <= MAX_MESSAGE_CHARS) { "PLUGIN_SESSION_MESSAGE_TOO_LONG" }
        val validAttachments = attachments
            .filter { it.name.isNotBlank() && it.path.isNotBlank() }
            .take(MAX_ATTACHMENTS)
        val source = activeSources().firstOrNull { it.key == sourceKey }
            ?: throw IllegalStateException("PLUGIN_SESSION_SOURCE_NOT_FOUND")
        if (source.protocol == PluginSessionSource.PROTOCOL_SESSIONS) {
            throw IllegalStateException("PLUGIN_SESSION_SEND_UNSUPPORTED")
        }
        val handler = source.handlers.sendMessage
            ?: throw IllegalStateException("PLUGIN_SESSION_SEND_UNSUPPORTED")
        return invoke(
            source = source,
            handler = handler,
            args = buildSessionSendArgs(
                sessionId = sessionId,
                message = message,
                operationId = UUID.randomUUID().toString().replace("-", "").take(32),
                attachments = validAttachments
            )
        )
    }

    suspend fun interruptSession(sourceKey: String, sessionId: String) {
        val source = activeSources().firstOrNull { it.key == sourceKey }
            ?: throw IllegalStateException("PLUGIN_SESSION_SOURCE_NOT_FOUND")
        val handler = source.handlers.interruptSession
            ?: throw IllegalStateException("PLUGIN_SESSION_INTERRUPT_UNSUPPORTED")
        invoke(source, handler, buildJsonObject { put("sessionId", sessionId) })
    }

    /** 新建外部会话。旧版 `sessionSources` 与新版 `sessions` 均支持 createSession。 */
    suspend fun createSession(sourceKey: String, title: String? = null): PluginSessionSummary {
        val source = requireSource(sourceKey)
        if (source.protocol == PluginSessionSource.PROTOCOL_LEGACY) {
            val handler = source.handlers.createSession
                ?: throw IllegalStateException("PLUGIN_SESSION_CREATE_UNSUPPORTED")
            val response = invoke(
                source = source,
                handler = handler,
                args = buildJsonObject {
                    title?.trim()?.takeIf { it.isNotEmpty() }?.let { put("title", it) }
                }
            )
            val root = response as? JsonObject
                ?: throw IllegalStateException("PLUGIN_SESSION_INVALID_RESPONSE")
            val row = (root["session"] as? JsonObject) ?: root
            val summary = parseSingleSession(source, row)
                ?: throw IllegalStateException("PLUGIN_SESSION_INVALID_RESPONSE")
            registry.upsertSessions(source.pluginId, source.key.substringAfterLast(':'), listOf(summary))
            return summary
        }
        val handler = source.externalHandlers?.createSession
            ?: throw IllegalStateException("PLUGIN_SESSION_CREATE_UNSUPPORTED")
        val response = invokeSessionsSource(
            source = source,
            handler = handler,
            args = buildJsonObject {
                put("sourceId", localIdOf(source))
                put("sourceKey", source.key)
                title?.trim()?.takeIf { it.isNotEmpty() }?.let { put("title", it) }
            }
        )
        val root = response as? JsonObject
            ?: throw IllegalStateException("PLUGIN_SESSION_INVALID_RESPONSE")
        val row = (root["session"] as? JsonObject) ?: root
        val summary = parseSingleSession(source, row)
            ?: throw IllegalStateException("PLUGIN_SESSION_INVALID_RESPONSE")
        registry.upsertSessions(source.pluginId, localIdOf(source), listOf(summary))
        return summary
    }

    suspend fun deleteSession(sourceKey: String, sessionId: String): Boolean {
        val source = requireSource(sourceKey)
        val handler = source.externalHandlers?.deleteSession
            ?: throw IllegalStateException("PLUGIN_SESSION_DELETE_UNSUPPORTED")
        val rawSessionId = stripCompositePrefix(source.key, sessionId)
        val response = invokeSessionsSource(
            source = source,
            handler = handler,
            args = buildJsonObject {
                put("sourceId", localIdOf(source))
                put("sourceKey", source.key)
                put("sessionId", rawSessionId)
            }
        )
        val root = response as? JsonObject
        val ok = root?.bool("ok") ?: root?.bool("deleted") ?: true
        if (ok) {
            registry.removeSessions(source.pluginId, localIdOf(source), setOf(rawSessionId))
            forgetAttachments(source.key, rawSessionId)
            withContext(Dispatchers.IO) {
                runCatching { workflowMessageStore.delete(source.key, rawSessionId) }
            }
        }
        return ok
    }

    suspend fun renameSession(sourceKey: String, sessionId: String, title: String): PluginSessionSummary? {
        require(title.isNotBlank()) { "PLUGIN_SESSION_TITLE_EMPTY" }
        val source = requireSource(sourceKey)
        val handler = source.externalHandlers?.renameSession
            ?: throw IllegalStateException("PLUGIN_SESSION_RENAME_UNSUPPORTED")
        val rawSessionId = stripCompositePrefix(source.key, sessionId)
        val response = invokeSessionsSource(
            source = source,
            handler = handler,
            args = buildJsonObject {
                put("sourceId", localIdOf(source))
                put("sourceKey", source.key)
                put("sessionId", rawSessionId)
                put("title", title)
            }
        )
        val root = response as? JsonObject
        val sessionObj = root?.get("session") as? JsonObject
        val resolvedTitle = sessionObj?.string("title") ?: root?.string("title") ?: title
        val resolvedUpdatedAt = sessionObj?.long("updatedAt") ?: root?.long("updatedAt")
        val compositeId = "${source.key}|$rawSessionId"
        val existing = registry.findSession(compositeId)
        if (existing != null) {
            registry.updateSession(source.key, rawSessionId) { current ->
                current.copy(title = resolvedTitle, updatedAt = resolvedUpdatedAt ?: current.updatedAt)
            }
        } else if (sessionObj != null) {
            parseSingleSession(source, sessionObj)?.let {
                registry.upsertSessions(source.pluginId, localIdOf(source), listOf(it))
            }
        }
        return registry.findSession(compositeId)
    }

    suspend fun pinSession(sourceKey: String, sessionId: String, pinned: Boolean): PluginSessionSummary? {
        val source = requireSource(sourceKey)
        val handler = source.externalHandlers?.pinSession
            ?: throw IllegalStateException("PLUGIN_SESSION_PIN_UNSUPPORTED")
        val rawSessionId = stripCompositePrefix(source.key, sessionId)
        val response = invokeSessionsSource(
            source = source,
            handler = handler,
            args = buildJsonObject {
                put("sourceId", localIdOf(source))
                put("sourceKey", source.key)
                put("sessionId", rawSessionId)
                put("pinned", pinned)
                put("isPinned", pinned)
            }
        )
        val root = response as? JsonObject
        val sessionObj = root?.get("session") as? JsonObject
        val resolvedPinned = sessionObj?.bool("isPinned") ?: sessionObj?.bool("pinned")
            ?: root?.bool("isPinned") ?: root?.bool("pinned") ?: pinned
        val compositeId = "${source.key}|$rawSessionId"
        val existing = registry.findSession(compositeId)
        if (existing != null) {
            registry.updateSession(source.key, rawSessionId) { current ->
                current.copy(isPinned = resolvedPinned)
            }
        } else if (sessionObj != null) {
            parseSingleSession(source, sessionObj)?.let {
                registry.upsertSessions(source.pluginId, localIdOf(source), listOf(it))
            }
        }
        return registry.findSession(compositeId)
    }

    /** 宿主侧为用户选择的工作流 id 做内存覆盖；重新推送会话列表时插件仍可覆盖。 */
    fun updateWorkflowId(sourceKey: String, sessionId: String, workflowId: String?) {
        registry.updateSession(sourceKey, sessionId) { current ->
            current.copy(workflowId = workflowId)
        }
    }

    /** 宿主侧记录用户为外部会话选择的思考强度；随摘要保留并在下次拉取前供工作流/UI 使用。 */
    fun updateReasoningEffort(sourceKey: String, sessionId: String, reasoningEffort: String) {
        registry.updateSession(sourceKey, sessionId) { current ->
            current.copy(reasoningEffort = reasoningEffort)
        }
    }

    /** 查找当前启用且声明了该 sourceKey 的会话来源；插件停用或来源移除后返回 null。 */
    fun findSource(sourceKey: String): PluginSessionSource? =
        activeSources().firstOrNull { it.key == sourceKey }

    /** 该来源是否提供历史附件读取；未声明时 UI 保持文本降级。 */
    fun supportsAttachmentRead(sourceKey: String): Boolean =
        findSource(sourceKey)?.externalHandlers?.readAttachment?.isNotBlank() == true

    /**
     * 按块读取已加载历史消息中的附件。只接受当前来源、当前会话与已登记的消息附件身份；
     * 不接受插件给出的 path / url。
     */
    suspend fun readAttachment(
        sourceKey: String,
        sessionId: String,
        messageId: String,
        attachmentId: String,
        offset: Long = 0L,
        maxBytes: Int = MAX_ATTACHMENT_CHUNK_BYTES
    ): PluginSessionAttachmentChunk {
        val source = requireSource(sourceKey)
        val rawSessionId = stripCompositePrefix(source.key, sessionId)
        val handler = source.externalHandlers?.readAttachment
            ?: throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_UNSUPPORTED")
        if (messageId.isBlank() || messageId.length > MAX_ATTACHMENT_ID_CHARS ||
            attachmentId.isBlank() || attachmentId.length > MAX_ATTACHMENT_ID_CHARS
        ) {
            throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_NOT_FOUND")
        }
        if (offset < 0) throw IllegalStateException("PLUGIN_SESSION_PARAM_INVALID")
        val key = attachmentKey(source.key, rawSessionId, messageId, attachmentId)
        val identity = synchronized(attachmentLock) { attachmentIndex[key] }
            ?: throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_NOT_FOUND")
        if (identity.pluginId != source.pluginId) {
            throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_NOT_FOUND")
        }
        val chunkLimit = maxBytes.coerceIn(1, MAX_ATTACHMENT_CHUNK_BYTES)
        val response = invokeSessionsSource(
            source = source,
            handler = handler,
            args = buildJsonObject {
                put("sourceId", localIdOf(source))
                put("sourceKey", source.key)
                put("sessionId", rawSessionId)
                put("messageId", messageId)
                put("attachmentId", attachmentId)
                put("offset", offset)
                put("maxBytes", chunkLimit)
            },
            timeoutMs = ATTACHMENT_READ_TIMEOUT_MS
        )
        return parseAttachmentChunk(response, identity, offset, chunkLimit)
    }

    /** 实时订阅块若携带本地历史中没有的附件，也登记到同一索引。 */
    fun registerWatchAttachments(sourceKey: String, sessionId: String, messages: List<PluginSessionMessage>) {
        if (messages.isEmpty()) return
        val source = activeSources().firstOrNull { it.key == sourceKey } ?: return
        if (!source.handlers.readSession.isNotBlank()) return
        rememberAttachments(source, stripCompositePrefix(source.key, sessionId), messages)
    }

    /**
     * 开始实时跟随一个外部会话：插件会把运行中的消息增量以 `plugin.event` 推给宿主。
     * 不是所有插件都实现，失败静默忽略并退化为轮询刷新。
     */
    suspend fun followSession(sourceKey: String, sessionId: String) {
        val source = activeSources().firstOrNull { it.key == sourceKey } ?: return
        val watchHandler = source.externalHandlers?.watchMessages
        runCatching {
            if (source.protocol == PluginSessionSource.PROTOCOL_SESSIONS) {
                if (watchHandler.isNullOrBlank()) return
                val prefix = "${source.key}|"
                val rawSessionId = if (sessionId.startsWith(prefix)) sessionId.removePrefix(prefix) else sessionId
                invokeExternal(
                    source = source,
                    handler = watchHandler,
                    args = buildJsonObject {
                        put("sourceId", source.key.substringAfterLast(':'))
                        put("sourceKey", source.key)
                        put("sessionId", rawSessionId)
                    }
                )
            } else {
                invoke(
                    source = source,
                    handler = HANDLER_FOLLOW,
                    args = buildJsonObject { put("sessionId", sessionId) }
                )
            }
        }.onFailure { FileLogger.w(TAG, "followSession failed: $sourceKey", it) }
    }

    /** 停止实时跟随；宿主离开会话时调用。 */
    suspend fun unfollowSession(sourceKey: String, sessionId: String) {
        val source = activeSources().firstOrNull { it.key == sourceKey } ?: return
        runCatching {
            invoke(
                source = source,
                handler = HANDLER_UNFOLLOW,
                args = buildJsonObject { put("sessionId", sessionId) }
            )
        }.onFailure { FileLogger.w(TAG, "unfollowSession failed: $sourceKey", it) }
    }

    private fun activeSources(): List<PluginSessionSource> {
        pluginManager.ensureLoaded()
        val languageTag = Locale.getDefault().toLanguageTag()
        return pluginManager.plugins.value
            .filter { it.isActive }
            .flatMap { plugin ->
                val runtime = plugin.content?.runtime ?: return@flatMap emptyList()
                val legacy = plugin.content.sessionSources.map { definition ->
                    PluginSessionSource(
                        key = definition.key,
                        pluginId = plugin.id,
                        pluginVersion = definition.pluginVersion,
                        pluginName = runCatching {
                            plugin.manifest?.name?.resolve(languageTag)
                        }.getOrNull()?.takeIf { it.isNotBlank() } ?: plugin.id,
                        title = definition.title.resolve(languageTag),
                        handlers = definition.handlers,
                        runtime = runtime,
                        protocol = PluginSessionSource.PROTOCOL_LEGACY
                    )
                }
                val modern = plugin.content.sessions.map { definition ->
                    PluginSessionSource(
                        key = definition.key,
                        pluginId = plugin.id,
                        pluginVersion = definition.pluginVersion,
                        pluginName = runCatching {
                            plugin.manifest?.name?.resolve(languageTag)
                        }.getOrNull()?.takeIf { it.isNotBlank() } ?: plugin.id,
                        title = definition.title.resolve(languageTag).ifBlank { definition.localId },
                        handlers = com.aiverse.feature.plugins.domain.PluginSessionSourceHandlersRef(
                            listSessions = "",
                            readSession = definition.handlers.readMessages,
                            refresh = definition.handlers.refresh
                        ),
                        runtime = runtime,
                        protocol = PluginSessionSource.PROTOCOL_SESSIONS,
                        externalHandlers = definition.handlers
                    )
                }
                legacy + modern
            }
    }

    private fun localIdOf(source: PluginSessionSource): String = source.key.substringAfterLast(':')

    private fun requireSource(sourceKey: String): PluginSessionSource =
        activeSources().firstOrNull { it.key == sourceKey }
            ?: throw IllegalStateException("PLUGIN_SESSION_SOURCE_NOT_FOUND")

    private fun stripCompositePrefix(sourceKey: String, sessionId: String): String {
        val prefix = "$sourceKey|"
        return if (sessionId.startsWith(prefix)) sessionId.removePrefix(prefix) else sessionId
    }

    private suspend fun invokeSessionsSource(
        source: PluginSessionSource,
        handler: String,
        args: JsonObject,
        timeoutMs: Long = SESSION_SOURCE_TIMEOUT_MS
    ): JsonElement = runtimeManager.invoke(
        pluginId = source.pluginId,
        version = source.pluginVersion,
        runtime = source.runtime,
        handler = handler,
        args = args,
        method = "sessions.invoke",
        timeoutMs = timeoutMs
    )

    private fun parseSingleSession(source: PluginSessionSource, row: JsonObject): PluginSessionSummary? {
        val prefix = "${source.key}|"
        val rawId = row.string("sessionId") ?: row.string("id") ?: return null
        val sessionId = if (rawId.startsWith(prefix)) rawId.removePrefix(prefix) else rawId
        if (sessionId.isBlank()) return null
        val hostName = row.string("hostName").orEmpty()
        val workspaceTitle = row.string("workspaceTitle").orEmpty()
        val group = row.string("group").orEmpty().ifBlank {
            listOf(hostName, workspaceTitle).filter { it.isNotBlank() }.joinToString(" · ")
                .ifBlank { source.title }
        }
        val status = row.string("status").orEmpty().ifBlank {
            if (row.bool("running") == true) "running" else "idle"
        }
        return PluginSessionSummary(
            id = "${source.key}|$sessionId",
            sessionId = sessionId,
            sourceKey = source.key,
            sourceTitle = source.title,
            pluginId = source.pluginId,
            pluginName = source.pluginName,
            pluginVersion = source.pluginVersion,
            title = row.string("title").orEmpty().ifBlank { PluginSessionHostService.UNTITLED_SESSION },
            status = status,
            running = row.bool("running") == true || status == "running",
            updatedAt = row.long("updatedAt"),
            group = group.take(200),
            hostName = hostName.take(200),
            workspaceTitle = workspaceTitle.take(200),
            capabilities = (row["capabilities"] as? JsonArray).orEmpty()
                .mapNotNull { (it as? JsonPrimitive)?.contentOrNull },
            providerId = row.string("providerId"),
            model = row.string("model"),
            executionMode = row.string("executionMode"),
            isPinned = row.bool("isPinned") == true || row.bool("pinned") == true,
            workflowId = row.string("workflowId")?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
            mode = parseSessionMode(row.string("mode")),
            reasoningEffort = row.string("reasoningEffort")?.trim()?.takeIf { it.isNotEmpty() }
        )
    }

    private fun rememberAttachments(
        source: PluginSessionSource,
        rawSessionId: String,
        messages: List<PluginSessionMessage>
    ) {
        if (source.externalHandlers?.readAttachment.isNullOrBlank()) return
        synchronized(attachmentLock) {
            for (message in messages) {
                message.blocks.filterIsInstance<PluginMessageBlock.Attachment>().forEach { block ->
                    val attachmentId = block.id?.trim()?.takeIf { it.isNotEmpty() } ?: return@forEach
                    if (attachmentId.length > MAX_ATTACHMENT_ID_CHARS) return@forEach
                    val key = attachmentKey(source.key, rawSessionId, message.id, attachmentId)
                    attachmentIndex[key] = AttachmentIdentity(
                        pluginId = source.pluginId,
                        sourceKey = source.key,
                        sessionId = rawSessionId,
                        messageId = message.id,
                        attachmentId = attachmentId,
                        mimeType = block.mimeType,
                        size = block.size ?: 0L
                    )
                }
            }
        }
    }

    private fun forgetAttachments(sourceKey: String, rawSessionId: String) {
        synchronized(attachmentLock) {
            attachmentIndex.entries.removeAll {
                it.value.sourceKey == sourceKey && it.value.sessionId == rawSessionId
            }
        }
    }

    private fun parseAttachmentChunk(
        element: JsonElement,
        identity: AttachmentIdentity,
        requestOffset: Long,
        maxBytes: Int
    ): PluginSessionAttachmentChunk {
        val obj = element as? JsonObject
            ?: throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        val raw = obj.string("data") ?: obj.string("base64") ?: obj.string("contentBase64")
            ?: throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        val bytes = try {
            Base64.getDecoder().decode(raw)
        } catch (e: IllegalArgumentException) {
            throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        }
        if (bytes.size > maxBytes) throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        val returnedOffset = obj.long("offset") ?: requestOffset
        if (returnedOffset != requestOffset) throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        val totalSize = obj.long("size") ?: obj.long("totalBytes") ?: identity.size
        if (totalSize < 0 || totalSize > MAX_ATTACHMENT_BYTES) {
            throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_TOO_LARGE")
        }
        val eof = obj.bool("eof") ?: (totalSize > 0L && requestOffset + bytes.size >= totalSize)
        val end = requestOffset + bytes.size
        if (totalSize > 0L && end > totalSize) throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        if (eof) {
            if (totalSize > 0L && end != totalSize) throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        } else {
            if (bytes.isEmpty()) throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
            if (totalSize > 0L && end >= totalSize) throw IllegalStateException("PLUGIN_SESSION_ATTACHMENT_INVALID")
        }
        val mimeType = (obj.string("mimeType") ?: identity.mimeType).orEmpty().trim().take(120)
        return PluginSessionAttachmentChunk(
            data = bytes,
            offset = requestOffset,
            size = totalSize,
            eof = eof,
            mimeType = mimeType.ifBlank { null }
        )
    }

    private fun attachmentKey(
        sourceKey: String,
        sessionId: String,
        messageId: String,
        attachmentId: String
    ): String = "$sourceKey\u0000$sessionId\u0000$messageId\u0000$attachmentId"

    private suspend fun invokeExternal(
        source: PluginSessionSource,
        handler: String,
        args: JsonObject,
        timeoutMs: Long = SESSION_SOURCE_TIMEOUT_MS
    ): JsonElement = runtimeManager.invoke(
        pluginId = source.pluginId,
        version = source.pluginVersion,
        runtime = source.runtime,
        handler = handler,
        args = args,
        method = "sessions.invoke",
        timeoutMs = timeoutMs
    )

    private suspend fun invoke(
        source: PluginSessionSource,
        handler: String,
        args: JsonObject,
        timeoutMs: Long = SESSION_SOURCE_TIMEOUT_MS
    ): JsonElement = runtimeManager.invoke(
        pluginId = source.pluginId,
        version = source.pluginVersion,
        runtime = source.runtime,
        handler = handler,
        args = args,
        method = "ui.invoke",
        timeoutMs = timeoutMs
    )

    private fun parseSessions(source: PluginSessionSource, response: JsonElement): List<PluginSessionSummary> {
        val root = response as? JsonObject ?: return emptyList()
        val array = root["sessions"] as? JsonArray ?: return emptyList()
        return array.mapNotNull { raw ->
            val row = raw as? JsonObject ?: return@mapNotNull null
            val prefix = "${source.key}|"
            val rawId = row.string("sessionId") ?: row.string("id")
            val sessionId = rawId?.let { if (it.startsWith(prefix)) it.removePrefix(prefix) else it } ?: return@mapNotNull null
            val hostName = row.string("hostName").orEmpty()
            val workspaceTitle = row.string("workspaceTitle").orEmpty()
            val group = row.string("group").orEmpty().ifBlank {
                listOf(hostName, workspaceTitle).filter { it.isNotBlank() }.joinToString(" · ")
                    .ifBlank { source.title }
            }
            val status = row.string("status").orEmpty().ifBlank {
                if (row.bool("running") == true) "running" else "idle"
            }
            PluginSessionSummary(
                id = "${source.key}|$sessionId",
                sessionId = sessionId,
                sourceKey = source.key,
                sourceTitle = source.title,
                pluginId = source.pluginId,
                pluginName = source.pluginName,
                pluginVersion = source.pluginVersion,
                title = row.string("title").orEmpty().ifBlank { PluginSessionHostService.UNTITLED_SESSION },
                status = status,
                running = row.bool("running") == true || status == "running",
                updatedAt = row.long("updatedAt"),
                group = group,
                hostName = hostName,
                workspaceTitle = workspaceTitle,
                capabilities = (row["capabilities"] as? JsonArray).orEmpty()
                    .mapNotNull { (it as? JsonPrimitive)?.contentOrNull },
                providerId = row.string("providerId"),
                model = row.string("model"),
                executionMode = row.string("executionMode"),
                isPinned = row.bool("isPinned") == true || row.bool("pinned") == true,
                workflowId = row.string("workflowId")?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
                mode = parseSessionMode(row.string("mode")),
                reasoningEffort = row.string("reasoningEffort")?.trim()?.takeIf { it.isNotEmpty() }
            )
        }
    }

    private fun parseSessionMode(raw: String?): String? {
        val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return AgentMode.entries.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }?.name
    }

    private fun parseErrors(response: JsonElement): List<String> {
        val root = response as? JsonObject ?: return emptyList()
        return (root["errors"] as? JsonArray).orEmpty().mapNotNull { raw ->
            when (raw) {
                is JsonObject -> raw.string("message")
                is JsonPrimitive -> raw.contentOrNull
                else -> null
            }
        }
    }

    internal fun parseMessage(row: JsonObject?): PluginSessionMessage? {
        if (row == null) return null
        val id = row.string("id") ?: return null
        val role = row.string("role") ?: "assistant"
        val rawBlocks = row["blocks"] as? JsonArray
        val blocks = if (rawBlocks != null) {
            rawBlocks.mapNotNull { parseBlock(it as? JsonObject) }
        } else {
            buildList {
                row.string("reasoning")?.takeIf { it.isNotBlank() }?.let { add(PluginMessageBlock.Reasoning(it)) }
                val content = row.string("content") ?: row.string("text")
                if (!content.isNullOrBlank()) add(PluginMessageBlock.Text(content))
                (row["toolCalls"] as? JsonArray).orEmpty().forEach { tc ->
                    val obj = tc as? JsonObject ?: return@forEach
                    add(PluginMessageBlock.Tool(
                        callId = obj.string("id") ?: obj.string("callId"),
                        name = obj.string("name") ?: "tool",
                        status = obj.string("status") ?: if (obj.bool("isError") == true) "error" else "success",
                        input = jsonText(obj["arguments"] ?: obj["args"]),
                        output = jsonText(obj["result"] ?: obj["output"])
                    ))
                }
                row.string("toolResult")?.let { add(PluginMessageBlock.Notice(it)) }
            }
        }
        if (blocks.isEmpty() && row.string("content").isNullOrBlank()) return null
        return PluginSessionMessage(
            id = id,
            role = role,
            createdAt = row.long("createdAt"),
            status = row.string("status") ?: "done",
            blocks = blocks
        )
    }

    private fun parseBlock(row: JsonObject?): PluginMessageBlock? {
        if (row == null) return null
        return when (row.string("type")) {
            "text" -> (row.string("text") ?: row.string("content"))?.takeIf { it.isNotBlank() }?.let(PluginMessageBlock::Text)
            "reasoning", "thinking" -> (row.string("text") ?: row.string("content"))?.takeIf { it.isNotBlank() }?.let(PluginMessageBlock::Reasoning)
            "tool", "tool_call", "toolcall" -> {
                val name = row.string("name") ?: row.string("toolName") ?: "tool"
                PluginMessageBlock.Tool(
                    callId = row.string("callId") ?: row.string("id"),
                    name = name,
                    status = row.string("status")?.ifBlank { null }
                        ?: if (row.bool("isError") == true) "error" else "success",
                    input = jsonText(row["arguments"] ?: row["args"] ?: row["input"]),
                    output = blocksText(row["result"] ?: row["output"])
                )
            }
            "attachment", "file", "image" -> PluginMessageBlock.Attachment(
                kind = row.string("kind") ?: row.string("type"),
                name = row.string("name") ?: row.string("fileName"),
                mimeType = row.string("mimeType") ?: row.string("mime"),
                path = row.string("path") ?: row.string("url"),
                id = row.string("id") ?: row.string("attachmentId"),
                size = row.long("size")
            )
            "notice", "system", "info" -> (row.string("text") ?: row.string("content") ?: row.string("message"))
                ?.takeIf { it.isNotBlank() }?.let(PluginMessageBlock::Notice)
            else -> row.string("text")?.takeIf { it.isNotBlank() }?.let(PluginMessageBlock::Text)
        }
    }

    private fun blocksText(element: JsonElement?): String? {
        val array = element as? JsonArray ?: return jsonText(element)
        val parts = array.mapNotNull { raw ->
            val block = raw as? JsonObject ?: return@mapNotNull jsonText(raw)
            block.string("text") ?: jsonText(block)
        }
        return parts.filter { it.isNotBlank() }.joinToString("\n").ifBlank { null }
    }

    private fun jsonText(element: JsonElement?): String? {
        if (element == null || element is JsonNull) return null
        if (element is JsonPrimitive) return element.contentOrNull
        return element.toString()
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.booleanOrNull

    private fun JsonObject.long(key: String): Long? =
        (this[key] as? JsonPrimitive)?.longOrNull

    companion object {
        private const val TAG = "PluginSessionSource"
        private const val SESSION_SOURCE_TIMEOUT_MS = 60_000L
        private const val REFRESH_TIMEOUT_MS = 20_000L

        /** 与插件 sessionSource.sendMessage 的入参上限保持一致。 */
        private const val MAX_MESSAGE_CHARS = 32_000

        /** 单条消息最多携带的附件数；与输入框的 pending 上限一致。 */
        private const val MAX_ATTACHMENTS = 8
        private const val MAX_TRACKED_ATTACHMENTS = 1024
        private const val MAX_ATTACHMENT_CHUNK_BYTES = 256 * 1024
        private const val MAX_ATTACHMENT_BYTES = 32L * 1024 * 1024
        private const val MAX_ATTACHMENT_ID_CHARS = 256
        private const val ATTACHMENT_READ_TIMEOUT_MS = 30_000L

        private const val HANDLER_FOLLOW = "sessionSource.follow"
        private const val HANDLER_UNFOLLOW = "sessionSource.unfollow"

        /** 稳定错误码：插件未声明 refresh handler / 刷新调用失败，UI 据此取本地化文案。 */
        const val ERROR_REFRESH_UNSUPPORTED = "SESSION_SOURCE_REFRESH_UNSUPPORTED"
        const val ERROR_REFRESH_FAILED = "SESSION_SOURCE_REFRESH_FAILED"
    }
}

/**
 * 组装 `sessionSource.sendMessage` 的 handler 入参。
 *
 * 附件只传元信息与只读路径，不内联字节：插件需要内容时自己调 `host.fs.readBinary`。
 * 没有附件时不写 `attachments` 字段，保持老插件收到的参数形状不变。
 */
internal fun buildSessionSendArgs(
    sessionId: String,
    message: String,
    operationId: String,
    attachments: List<PluginSessionAttachment>
): JsonObject = buildJsonObject {
    put("sessionId", sessionId)
    put("message", message)
    put("operationId", operationId)
    if (attachments.isNotEmpty()) {
        put(
            "attachments",
            buildJsonArray {
                attachments.forEach { attachment ->
                    add(
                        buildJsonObject {
                            put("name", attachment.name)
                            put("mimeType", attachment.mimeType)
                            put("size", attachment.sizeBytes)
                            put("path", attachment.path)
                        }
                    )
                }
            }
        )
    }
}
