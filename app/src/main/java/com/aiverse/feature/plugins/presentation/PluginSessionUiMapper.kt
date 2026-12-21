package com.aiverse.feature.plugins.presentation

import com.aiverse.feature.agent.domain.model.ChatSession
import com.aiverse.feature.agent.domain.model.ReasoningEffort
import com.aiverse.feature.agent.presentation.AgentAttachment
import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import com.aiverse.feature.plugins.domain.session.PluginMessageBlock
import com.aiverse.feature.plugins.domain.session.PluginSessionGroup
import com.aiverse.feature.plugins.domain.session.PluginSessionMessage
import com.aiverse.feature.plugins.domain.session.PluginSessionSummary

/**
 * 插件会话模型 → 聊天 UI 模型的无状态映射。
 *
 * 插件消息不写入 Room，AIChatPanel 也不应认识 `PluginSessionMessage`：统一在这里转成
 * [AgentUIMessage]，让插件会话与本地会话共用同一套消息渲染。映射层不发起任何 IO。
 */
object PluginSessionUiMapper {

    /** 外部会话历史附件映射上下文；缺失或来源不支持读取时附件保持文本降级。 */
    data class AttachmentContext(
        val sourceKey: String,
        val pluginId: String,
        val sessionId: String,
        val selectionToken: String,
        val readSupported: Boolean
    )

    /**
     * 一条插件消息可展开成多条 UI 消息：正文/思考合成一条气泡，工具 block 各自成条。
     * 支持附件读取的来源把附件 block 映射为真实附件卡片，其余保持文本降级。
     */
    fun toUiMessages(
        message: PluginSessionMessage,
        attachmentContext: AttachmentContext? = null
    ): List<AgentUIMessage> {
        val attachments = mutableListOf<AgentAttachment>()
        val text = buildString {
            for (block in message.blocks) {
                when (block) {
                    is PluginMessageBlock.Text -> append(block.text)
                    is PluginMessageBlock.Notice -> append(block.text)
                    is PluginMessageBlock.Attachment -> {
                        val mapped = attachmentContext?.let { block.toAgentAttachment(message.id, it) }
                        if (mapped != null) {
                            attachments += mapped
                        } else {
                            append("\n[附件${block.name?.let { "：$it" } ?: ""}]")
                        }
                    }
                    is PluginMessageBlock.Reasoning, is PluginMessageBlock.Tool -> Unit
                }
            }
        }.trim()

        val reasoning = message.blocks
            .filterIsInstance<PluginMessageBlock.Reasoning>()
            .joinToString("\n") { it.text }
            .trim()
            .ifBlank { null }

        val role = when (message.role) {
            "user" -> MessageRole.USER
            "tool" -> MessageRole.TOOL
            else -> MessageRole.ASSISTANT
        }
        val timestamp = message.createdAt ?: System.currentTimeMillis()
        val result = mutableListOf<AgentUIMessage>()
        if (text.isNotEmpty() || reasoning != null || message.blocks.isEmpty() || attachments.isNotEmpty()) {
            result += AgentUIMessage(
                id = message.id,
                role = role,
                content = text,
                timestamp = timestamp,
                attachments = attachments,
                reasoning = reasoning
            )
        }
        message.blocks.filterIsInstance<PluginMessageBlock.Tool>().forEachIndexed { index, tool ->
            result += AgentUIMessage(
                id = tool.callId?.let { "remote-tool-$it" } ?: "${message.id}-tool-$index",
                role = MessageRole.TOOL,
                content = tool.output.orEmpty(),
                timestamp = timestamp,
                toolName = tool.name,
                toolArgs = tool.input.orEmpty(),
                isError = tool.status == "error"
            )
        }
        return result
    }

    private fun PluginMessageBlock.Attachment.toAgentAttachment(
        messageId: String,
        context: AttachmentContext
    ): AgentAttachment? {
        if (!context.readSupported) return null
        val attachmentId = id?.trim().orEmpty()
        if (attachmentId.isEmpty()) return null
        val mime = mimeType.orEmpty()
        return AgentAttachment(
            fileName = name.orEmpty(),
            containerPath = path.orEmpty(),
            localPath = "",
            mimeType = mime,
            sizeBytes = size ?: 0L,
            isImage = kind.equals("image", ignoreCase = true) || mime.startsWith("image/", ignoreCase = true),
            externalSourceKey = context.sourceKey,
            externalPluginId = context.pluginId,
            externalSessionId = context.sessionId,
            externalMessageId = messageId,
            externalAttachmentId = attachmentId,
            externalSelectionToken = context.selectionToken
        )
    }

    /** 批量转换；对话流按返回顺序拼接（翻页时由调用方决定 prepend / append）。 */
    fun toUiMessages(
        messages: List<PluginSessionMessage>,
        attachmentContext: AttachmentContext? = null
    ): List<AgentUIMessage> =
        messages.flatMap { toUiMessages(it, attachmentContext) }

    /**
     * 按 pluginId 分组。`groupBy` 使用 LinkedHashMap，组顺序与组内会话顺序都保持
     * [com.aiverse.feature.plugins.runtime.PluginSessionSourceService.listSessions] 的返回顺序。
     */
    fun toGroups(sessions: List<PluginSessionSummary>): List<PluginSessionGroup> =
        sessions.groupBy { it.pluginId }.map { (pluginId, groupSessions) ->
            PluginSessionGroup(
                pluginId = pluginId,
                pluginName = groupSessions.firstOrNull()?.pluginName.orEmpty(),
                sessions = groupSessions
            )
        }

    /**
     * 插件会话的合成 [ChatSession]：只供 AIChatPanel 顶栏标题/时间等只读展示，
     * 不对应任何 Room 行，因此 workspacePath 留空、其它字段取默认值。
     */
    fun toChatSession(session: PluginSessionSummary): ChatSession {
        val updatedAt = session.updatedAt ?: 0L
        return ChatSession(
            id = session.id,
            title = session.title,
            createdAt = updatedAt,
            updatedAt = updatedAt,
            workspacePath = "",
            mode = session.mode?.let { runCatching { com.aiverse.feature.agent.domain.model.AgentMode.valueOf(it) }.getOrNull() } ?: com.aiverse.feature.agent.domain.model.AgentMode.BUILD,
            reasoningEffort = session.reasoningEffort
                ?.takeIf { it.isNotBlank() }
                ?.let { value -> ReasoningEffort.entries.firstOrNull { it.name.equals(value, ignoreCase = true) } }
                ?: ReasoningEffort.MEDIUM
        )
    }
}
