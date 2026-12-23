package com.aiverse.feature.agent.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinnedMessagesTest {

    @Test
    fun tagLabel_takesFirstTwoGlyphs() {
        assertEquals("你好", pinnedTagLabel("你好，世界"))
        assertEquals("He", pinnedTagLabel("Hello world"))
        assertEquals("😀a", pinnedTagLabel("😀abc"))
    }

    @Test
    fun tagLabel_stripsLeadingMarkdownMarkers() {
        assertEquals("标题", pinnedTagLabel("# 标题内容"))
        assertEquals("列表", pinnedTagLabel("- 列表内容"))
        assertEquals("有序", pinnedTagLabel("1. 有序列表"))
        assertEquals("引用", pinnedTagLabel("> 引用内容"))
        assertEquals("加粗", pinnedTagLabel("**加粗文本**"))
        assertEquals("正文", pinnedTagLabel("```\n正文开头"))
        assertEquals("正文", pinnedTagLabel("---\n正文开头"))
    }

    @Test
    fun tagLabel_imageAndAttachmentFallbacks() {
        assertEquals("图片", pinnedTagLabel("![alt](file:///tmp/a.png)"))
        assertEquals("图片", pinnedTagLabel("", listOf(attachment(isImage = true))))
        assertEquals("附件", pinnedTagLabel("", listOf(attachment(isImage = false))))
        assertEquals("附件", pinnedTagLabel("", listOf(attachment(true), attachment(false))))
        assertEquals("消息", pinnedTagLabel("", emptyList()))
    }

    @Test
    fun pinnableIds_includeUserMessagesAndFinalResultsOnly() {
        val messages = listOf(
            AgentUIMessage(id = "u1", role = MessageRole.USER, content = "你好"),
            AgentUIMessage(id = "a1", role = MessageRole.ASSISTANT, content = "中间过程"),
            AgentUIMessage(id = "a2", role = MessageRole.ASSISTANT, content = "最终回复"),
            AgentUIMessage(
                id = "u2",
                role = MessageRole.USER,
                content = "$BACKGROUND_NOTIFICATION_PREFIX 后台完成"
            ),
            AgentUIMessage(id = "u3", role = MessageRole.USER, content = ""),
            AgentUIMessage(
                id = "u4",
                role = MessageRole.USER,
                content = "",
                attachments = listOf(attachment(isImage = true))
            )
        )
        val ids = pinnableMessageIds(messages, resultMessageIds = setOf("a2"))
        assertTrue("u1" in ids)
        assertTrue("a2" in ids)
        assertTrue("u4" in ids)
        assertTrue("a1" !in ids)
        assertTrue("u2" !in ids)
        assertTrue("u3" !in ids)
    }

    @Test
    fun pinnedLimit_isEight() {
        assertEquals(8, MAX_PINNED_MESSAGES)
    }

    private fun attachment(isImage: Boolean) = AgentAttachment(
        fileName = if (isImage) "a.png" else "a.txt",
        containerPath = "/tmp/a",
        localPath = "/tmp/a",
        mimeType = if (isImage) "image/png" else "text/plain",
        sizeBytes = 1L,
        isImage = isImage
    )
}
