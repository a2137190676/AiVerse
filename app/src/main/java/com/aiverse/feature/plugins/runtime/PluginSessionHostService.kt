package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.plugins.domain.PluginHostException
import com.aiverse.feature.plugins.domain.PluginHostPaths
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.newmodel.pluginContributionName
import com.aiverse.feature.plugins.domain.session.PluginSessionSummary
import com.aiverse.feature.plugins.domain.LocalizedText
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * 插件进程侧的会话 UI 宿主 API。
 *
 * 插件通过 `host.sessionSource.*` 把异步拿到的会话列表、加载态和「正在思考」文案推给宿主；
 * 宿主只校验来源插件与 sessionSource 声明，不替插件主动拉取数据。
 */
@Singleton
class PluginSessionHostService @Inject constructor(
    private val pluginManager: PluginManager,
    private val registry: PluginSessionRegistry,
    private val eventBus: PluginSessionEventBus,
    private val workflowMessageStore: PluginSessionWorkflowMessageStore
) {

    fun setSessions(pluginId: String, params: JsonObject): JsonElement {
        val (pluginName, source) = requireSource(pluginId, params)
        val rawSessions = (params["sessions"] ?: params["items"]) as? JsonArray
            ?: throw PluginHostException("PARAM_INVALID", "sessions is required")
        val sourceKey = pluginContributionName(pluginId, source.localId)
        val sourceTitle = source.title.resolve(Locale.getDefault().toLanguageTag()).ifBlank { source.localId }
        val sessions = rawSessions.mapNotNull { raw ->
            parseSession(raw as? JsonObject, pluginId, pluginName, source, sourceKey, sourceTitle)
        }.take(MAX_SESSIONS)
        registry.setSessions(pluginId, source.localId, sessions)
        return ok(count = sessions.size)
    }

    /** 上游 `host.sessions.upsert`：按 sessionId 新增或覆盖指定会话，不动其它已有会话。 */
    fun upsertSessions(pluginId: String, params: JsonObject): JsonElement {
        val (pluginName, source) = requireSource(pluginId, params)
        val rawSessions = (params["sessions"] ?: params["items"]) as? JsonArray
            ?: throw PluginHostException("PARAM_INVALID", "sessions is required")
        val sourceKey = pluginContributionName(pluginId, source.localId)
        val sourceTitle = source.title.resolve(Locale.getDefault().toLanguageTag()).ifBlank { source.localId }
        val sessions = rawSessions.mapNotNull { raw ->
            parseSession(raw as? JsonObject, pluginId, pluginName, source, sourceKey, sourceTitle)
        }.take(MAX_SESSIONS)
        registry.upsertSessions(pluginId, source.localId, sessions)
        return ok(count = sessions.size)
    }

    /** 上游 `host.sessions.remove`：按 id 移除自己此前推送的会话。 */
    suspend fun removeSessions(pluginId: String, params: JsonObject): JsonElement {
        val (_, source) = requireSource(pluginId, params)
        val raw = params["sessionIds"] as? JsonArray
            ?: throw PluginHostException("PARAM_INVALID", "sessionIds is required")
        val ids = raw.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty) }
        registry.removeSessions(pluginId, source.localId, ids.toSet())
        val sourceKey = pluginContributionName(pluginId, source.localId)
        ids.forEach { id ->
            runCatching { workflowMessageStore.delete(sourceKey, id) }
        }
        return ok(count = ids.size)
    }

    fun setLoading(pluginId: String, params: JsonObject): JsonElement {
        val (_, source) = requireSource(pluginId, params)
        val loading = (params["loading"] as? JsonPrimitive)?.booleanOrNull
            ?: throw PluginHostException("PARAM_INVALID", "loading is required")
        registry.setLoading(pluginId, source.localId, loading)
        return ok()
    }

    fun setError(pluginId: String, params: JsonObject): JsonElement {
        val (_, source) = requireSource(pluginId, params)
        val error = when (val raw = params["error"]) {
            null, is JsonNull -> null
            is JsonPrimitive -> raw.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
            else -> null
        }?.take(MAX_ERROR_CHARS)
        registry.setError(pluginId, source.localId, error)
        return ok()
    }

    fun setThinking(pluginId: String, params: JsonObject): JsonElement {
        val (_, source) = requireSource(pluginId, params)
        val sessionId = PluginHostPaths.requireString(params, "sessionId").trim()
        val visible = (params["visible"] as? JsonPrimitive)?.booleanOrNull
            ?: throw PluginHostException("PARAM_INVALID", "visible is required")
        val text = if (visible) {
            (params["text"] as? JsonPrimitive)?.contentOrNull?.trim()
                ?.takeIf { it.isNotEmpty() }?.take(MAX_THINKING_CHARS)
                ?: DEFAULT_THINKING_TEXT
        } else {
            null
        }
        val sourceKey = pluginContributionName(pluginId, source.localId)
        registry.setThinking(sourceKey, sessionId, text)
        return ok()
    }

    suspend fun setMessages(pluginId: String, params: JsonObject): JsonElement {
        val (_, source) = requireSource(pluginId, params)
        val sessionId = PluginHostPaths.requireString(params, "sessionId")
        val page = params["page"] as? JsonObject
            ?: throw PluginHostException("PARAM_INVALID", "page is required")
        val messages = page["messages"] as? JsonArray
            ?: throw PluginHostException("PARAM_INVALID", "page.messages is required")
        if (messages.size > 100 || page.toString().length > 4 * 1024 * 1024) {
            throw PluginHostException("PARAM_INVALID", "page is too large")
        }
        eventBus.publish("${pluginContributionName(pluginId, source.localId)}|$sessionId", buildJsonObject {
            put("type", "snapshot")
            put("page", page)
            params["revision"]?.let { put("revision", it) }
        })
        return ok()
    }

    suspend fun pushEvent(pluginId: String, params: JsonObject): JsonElement {
        val (_, source) = requireSource(pluginId, params)
        val sessionId = PluginHostPaths.requireString(params, "sessionId")
        val type = PluginHostPaths.requireString(params, "type")
        if (type !in setOf("tool-start", "tool-output", "tool-end", "message", "turn-end")) {
            throw PluginHostException("PARAM_INVALID", "unsupported session event")
        }
        if (params.toString().length > 1024 * 1024) {
            throw PluginHostException("PARAM_INVALID", "event is too large")
        }
        if (type.startsWith("tool-")) PluginHostPaths.requireString(params, "callId")
        eventBus.publish("${pluginContributionName(pluginId, source.localId)}|$sessionId", params)
        return ok()
    }

    private data class ResolvedSource(
        val localId: String,
        val title: LocalizedText,
        val pluginVersion: String
    )

    private fun requireSource(
        pluginId: String,
        params: JsonObject
    ): Pair<String, ResolvedSource> {
        pluginManager.ensureLoaded()
        val plugin = pluginManager.plugins.value.firstOrNull { it.id == pluginId && it.isActive }
            ?: throw PluginHostException("PLUGIN_INACTIVE", "plugin is not active: $pluginId")
        val rawSource = (params["sourceId"] ?: params["sourceKey"] as? JsonPrimitive)?.let {
            (it as? JsonPrimitive)?.contentOrNull
        }?.trim()?.takeIf { it.isNotEmpty() }
            ?: throw PluginHostException("PARAM_MISSING", "missing parameter: sourceId")
        val sourceId = rawSource.substringAfterLast(':')
        val content = plugin.content ?: throw PluginHostException("SESSION_SOURCE_NOT_FOUND", "session source not declared: $sourceId")
        val legacy = content.sessionSources.firstOrNull { it.localId == sourceId || it.key == rawSource }
        val modern = content.sessions.firstOrNull { it.localId == sourceId || it.key == rawSource }
        val source = when {
            legacy != null -> ResolvedSource(legacy.localId, legacy.title, legacy.pluginVersion)
            modern != null -> ResolvedSource(modern.localId, modern.title, modern.pluginVersion)
            else -> throw PluginHostException("SESSION_SOURCE_NOT_FOUND", "session source not declared: $sourceId")
        }
        val pluginName = runCatching {
            plugin.manifest?.name?.resolve(Locale.getDefault().toLanguageTag())
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: plugin.id
        val sourceTitle = source.title.resolve(Locale.getDefault().toLanguageTag()).ifBlank { source.localId }
        registry.ensureSource(
            pluginId = pluginId,
            pluginName = pluginName,
            sourceKey = pluginContributionName(pluginId, source.localId),
            title = sourceTitle
        )
        return pluginName to source
    }

    private fun parseSession(
        row: JsonObject?,
        pluginId: String,
        pluginName: String,
        source: ResolvedSource,
        sourceKey: String,
        sourceTitle: String
    ): PluginSessionSummary? {
        if (row == null) return null
        val prefix = "$sourceKey|"
        val rawId = row.string("sessionId") ?: row.string("id")
        val sessionId = rawId?.let { if (it.startsWith(prefix)) it.removePrefix(prefix) else it }
            ?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val hostName = row.string("hostName").orEmpty()
        val workspaceTitle = row.string("workspaceTitle").orEmpty()
        val group = row.string("group").orEmpty().ifBlank {
            listOf(hostName, workspaceTitle).filter { it.isNotBlank() }.joinToString(" · ")
                .ifBlank { sourceTitle }
        }
        val status = row.string("status").orEmpty().ifBlank {
            if (row.bool("running") == true) "running" else "idle"
        }
        return PluginSessionSummary(
            id = "$sourceKey|$sessionId",
            sessionId = sessionId,
            sourceKey = sourceKey,
            sourceTitle = sourceTitle,
            pluginId = pluginId,
            pluginName = pluginName,
            pluginVersion = source.pluginVersion,
            title = row.string("title").orEmpty().ifBlank { UNTITLED_SESSION }.take(MAX_TITLE_CHARS),
            status = status,
            running = row.bool("running") == true || status == "running",
            updatedAt = row.long("updatedAt"),
            group = group.take(MAX_GROUP_CHARS),
            hostName = hostName.take(MAX_GROUP_CHARS),
            workspaceTitle = workspaceTitle.take(MAX_GROUP_CHARS),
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

    private fun parseSessionMode(raw: String?): String? {
        val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return com.aiverse.feature.agent.domain.model.AgentMode.entries
            .firstOrNull { it.name.equals(trimmed, ignoreCase = true) }?.name
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.booleanOrNull

    private fun JsonObject.long(key: String): Long? =
        (this[key] as? JsonPrimitive)?.longOrNull

    private fun ok(count: Int? = null): JsonElement = buildJsonObject {
        put("ok", true)
        if (count != null) put("count", count)
    }

    companion object {
        private const val MAX_SESSIONS = 1000
        private const val MAX_TITLE_CHARS = 200
        private const val MAX_GROUP_CHARS = 200
        private const val MAX_ERROR_CHARS = 1000
        private const val MAX_THINKING_CHARS = 200

        /**
         * 插件没给思考文案时的占位；UI 应优先用 `plugin_sessions_thinking_default`
         * 本地化文案，这里仅作服务层兜底，避免返回空字符串。
         */
        const val DEFAULT_THINKING_TEXT = "…"

        /** 标题缺省占位；UI 应优先用 `plugin_sessions_untitled` 本地化文案。 */
        const val UNTITLED_SESSION = "…"
    }
}
