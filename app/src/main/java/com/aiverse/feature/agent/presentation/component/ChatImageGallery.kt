package com.aiverse.feature.agent.presentation.component

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.aiverse.core.ui.ImageViewerRequest
import com.aiverse.feature.agent.presentation.AgentAttachment
import com.aiverse.feature.agent.presentation.AgentUIMessage

/**
 * 当前会话已加载消息里的图片画廊（issue #775）。
 *
 * 按消息顺序收集用户、助手与工具消息里的全部图片附件，不区分发送方；外部插件附件没有
 * 本地 / 容器源，继续走插件回读，不纳入画廊。缺失文件仍保留在 [items] 里占一个位置，
 * 查看器会渲染加载失败占位，不跳过也不破坏序号。
 */
@Immutable
internal data class ChatImageGallery(
    val items: List<AgentAttachment>,
    private val messageBases: Map<String, Int>
) {
    /**
     * 把某条消息中第 [attachmentOrdinal] 个附件映射到画廊下标。
     * [attachments] 是该消息完整的附件列表（包含非图片项）；非图片或外部附件返回 null。
     */
    fun indexOf(
        messageId: String?,
        attachmentOrdinal: Int,
        attachments: List<AgentAttachment>
    ): Int? {
        if (messageId == null) return null
        val base = messageBases[messageId] ?: return null
        val attachment = attachments.getOrNull(attachmentOrdinal) ?: return null
        if (!attachment.isImage || attachment.hasExternalSource) return null
        val localOffset = attachments.take(attachmentOrdinal).count { it.isImage && !it.hasExternalSource }
        val index = base + localOffset
        return index.takeIf { it in items.indices && items[it] == attachment }
    }

    fun requestAt(index: Int): ImageViewerRequest? {
        if (items.isEmpty()) return null
        return ImageViewerRequest(
            items = items.map { it.toViewerItem() },
            initialIndex = index.coerceIn(0, items.lastIndex)
        )
    }

    fun requestFor(
        messageId: String?,
        attachmentOrdinal: Int,
        attachments: List<AgentAttachment>
    ): ImageViewerRequest? {
        val index = indexOf(messageId, attachmentOrdinal, attachments) ?: return null
        return requestAt(index)
    }
}

internal fun buildChatImageGallery(messages: List<AgentUIMessage>): ChatImageGallery {
    val items = ArrayList<AgentAttachment>()
    val bases = HashMap<String, Int>()
    messages.forEach { message ->
        val images = message.attachments.filter { it.isImage && !it.hasExternalSource }
        if (images.isNotEmpty()) {
            bases[message.id] = items.size
            items += images
        }
    }
    return ChatImageGallery(items = items, messageBases = bases)
}

/** 聊天消息附件点击时读取当前会话图片画廊；为 null 时退回单图查看（例如待发送附件、Markdown 图）。 */
internal val LocalChatImageGallery = staticCompositionLocalOf<ChatImageGallery?> { null }