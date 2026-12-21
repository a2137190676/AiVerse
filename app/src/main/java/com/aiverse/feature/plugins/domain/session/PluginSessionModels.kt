package com.aiverse.feature.plugins.domain.session

import com.aiverse.feature.plugins.domain.PluginExternalSessionHandlersRef
import com.aiverse.feature.plugins.domain.PluginSessionSourceHandlersRef
import com.aiverse.feature.plugins.domain.newmodel.PluginRuntime
import kotlinx.serialization.json.JsonElement

/** 已解析且可调用的插件会话源；runtime 仅服务层使用，不进入 UI 状态。 */
data class PluginSessionSource(
    val key: String,
    val pluginId: String,
    val pluginVersion: String,
    val pluginName: String,
    val title: String,
    val handlers: PluginSessionSourceHandlersRef,
    val runtime: PluginRuntime,
    /** 旧版 `sessionSources` 为 `legacy`（ui.invoke）；新版 `sessions` 为 `sessions`（sessions.invoke）。 */
    val protocol: String = PROTOCOL_LEGACY,
    val externalHandlers: PluginExternalSessionHandlersRef? = null
) {
    companion object {
        const val PROTOCOL_LEGACY = "legacy"
        const val PROTOCOL_SESSIONS = "sessions"
    }
}

/** 外部会话列表的一行。sessionId 是插件返回的 opaque 值，App 只保存与回传。 */
data class PluginSessionSummary(
    val id: String,
    val sessionId: String,
    val sourceKey: String,
    val sourceTitle: String,
    val pluginId: String,
    val pluginName: String,
    val pluginVersion: String,
    val title: String,
    val status: String,
    val running: Boolean,
    val updatedAt: Long?,
    val group: String,
    val hostName: String,
    val workspaceTitle: String,
    val capabilities: List<String> = emptyList(),
    /** 外部会话声明的插件提供商局部 ID 与模型；仅 `executionMode = "remote"` 会话使用。 */
    val providerId: String? = null,
    val model: String? = null,
    /** 外部会话执行模式：宿主主导（默认，空）或远程提供商流式（"remote"）。 */
    val executionMode: String? = null,
    val isPinned: Boolean = false,
    /** 外部会话绑定的插件工作流 id；由插件在会话行声明，宿主校验归属后使用。 */
    val workflowId: String? = null,
    /** 外部会话当前模式（BUILD/PLAN 等）；宿主切换时写入，用于 modeChanged 的 previousMode。 */
    val mode: String? = null,
    /** 使用者为该外部会话选择的思考强度；随外部会话摘要回传，并在宿主切换时通知插件。 */
    val reasoningEffort: String? = null
)

sealed interface PluginMessageBlock {
    data class Text(val text: String) : PluginMessageBlock
    data class Reasoning(val text: String) : PluginMessageBlock
    data class Tool(
        val callId: String?,
        val name: String,
        val status: String,
        val input: String?,
        val output: String?
    ) : PluginMessageBlock

    data class Attachment(
        val kind: String?,
        val name: String?,
        val mimeType: String?,
        val path: String?,
        /** 插件声明的稳定附件 ID；未声明时宿主不提供 readAttachment。 */
        val id: String? = null,
        val size: Long? = null
    ) : PluginMessageBlock

    data class Notice(val text: String) : PluginMessageBlock
}

data class PluginSessionMessage(
    val id: String,
    val role: String,
    val createdAt: Long?,
    val status: String,
    val blocks: List<PluginMessageBlock>
)

data class PluginSessionPage(
    val sessionId: String,
    val title: String,
    val status: String,
    val messages: List<PluginSessionMessage>,
    val hasMore: Boolean,
    val nextCursor: JsonElement?
)

/** 外部会话历史附件按块读取的结果；仅由宿主从已加载消息登记的身份发起。 */
data class PluginSessionAttachmentChunk(
    val data: ByteArray,
    val offset: Long,
    val size: Long,
    val eof: Boolean,
    val mimeType: String? = null
) {
    override fun equals(other: Any?): Boolean =
        other is PluginSessionAttachmentChunk &&
            data.contentEquals(other.data) &&
            offset == other.offset &&
            size == other.size &&
            eof == other.eof &&
            mimeType == other.mimeType

    override fun hashCode(): Int {
        var result = data.contentHashCode()
        result = 31 * result + offset.hashCode()
        result = 31 * result + size.hashCode()
        result = 31 * result + eof.hashCode()
        result = 31 * result + (mimeType?.hashCode() ?: 0)
        return result
    }
}

data class PluginSessionListResult(
    val sessions: List<PluginSessionSummary>,
    val errors: List<String> = emptyList()
)

data class PluginSessionGroup(
    val pluginId: String,
    val pluginName: String,
    val sessions: List<PluginSessionSummary>,
    /** 插件正在异步加载会话列表；侧栏数量位置显示转圈。 */
    val loading: Boolean = false,
    /** 最近一次会话列表加载错误；仅作诊断，不阻塞分组展示。 */
    val error: String? = null
)
