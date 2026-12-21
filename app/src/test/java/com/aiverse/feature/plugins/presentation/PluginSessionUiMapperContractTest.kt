package com.aiverse.feature.plugins.presentation

import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.presentation.MessageRole
import com.aiverse.feature.plugins.domain.session.PluginMessageBlock
import com.aiverse.feature.plugins.domain.session.PluginSessionMessage
import com.aiverse.feature.plugins.domain.session.PluginSessionSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSessionUiMapperContractTest {
    private val context = PluginSessionUiMapper.AttachmentContext(
        sourceKey = "src", pluginId = "p", sessionId = "s", selectionToken = "tok", readSupported = true
    )

    @Test fun textNoticeAndReasoningAreMergedIntoOneAssistantBubble() {
        val msg = PluginSessionMessage(
            id = "m1", role = "assistant", createdAt = 10L, status = "done",
            blocks = listOf(
                PluginMessageBlock.Reasoning("think "),
                PluginMessageBlock.Text("hello "),
                PluginMessageBlock.Notice("notice"),
                PluginMessageBlock.Reasoning("again")
            )
        )
        val ui = PluginSessionUiMapper.toUiMessages(msg)
        assertEquals(1, ui.size)
        assertEquals(MessageRole.ASSISTANT, ui[0].role)
        assertEquals("hello notice", ui[0].content)
        assertEquals("think \nagain", ui[0].reasoning)
        assertEquals(10L, ui[0].timestamp)
    }

    @Test fun roleMappingCoversUserToolAndUnknown() {
        fun roleOf(r: String) = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage(id = "m", role = r, createdAt = 0L, status = "done", blocks = listOf(PluginMessageBlock.Text("x")))
        ).single().role
        assertEquals(MessageRole.USER, roleOf("user"))
        assertEquals(MessageRole.TOOL, roleOf("tool"))
        assertEquals(MessageRole.ASSISTANT, roleOf("assistant"))
        assertEquals(MessageRole.ASSISTANT, roleOf("system"))
        assertEquals(MessageRole.ASSISTANT, roleOf("other"))
    }

    @Test fun emptyBlocksStillProduceBubbleWithCurrentTimestamp() {
        val before = System.currentTimeMillis()
        val ui = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage(id = "empty", role = "assistant", createdAt = null, status = "done", blocks = emptyList())
        ).single()
        assertEquals("", ui.content)
        assertNull(ui.reasoning)
        assertTrue(ui.timestamp >= before && ui.timestamp <= System.currentTimeMillis())
    }

    @Test fun messageWithOnlyReasoningProducesBubble() {
        val ui = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage("m", "assistant", 1L, "done", listOf(PluginMessageBlock.Reasoning("only")))
        ).single()
        assertEquals("only", ui.reasoning)
        assertEquals("", ui.content)
    }

    @Test fun toolBlocksBecomeSeparateToolMessagesAfterMainBubble() {
        val msg = PluginSessionMessage("m", "assistant", 5L, "done", listOf(
            PluginMessageBlock.Text("calling"),
            PluginMessageBlock.Tool("c1", "read_file", "ok", "{\"a\":1}", "content"),
            PluginMessageBlock.Tool(null, "write", "error", null, null)
        ))
        val ui = PluginSessionUiMapper.toUiMessages(msg)
        assertEquals(3, ui.size)
        assertEquals(MessageRole.ASSISTANT, ui[0].role)
        assertEquals("remote-tool-c1", ui[1].id)
        assertEquals(MessageRole.TOOL, ui[1].role)
        assertEquals("read_file", ui[1].toolName)
        assertEquals("content", ui[1].content)
        assertEquals("{\"a\":1}", ui[1].toolArgs)
        assertFalse(ui[1].isError)
        assertEquals("m-tool-1", ui[2].id)
        assertEquals(MessageRole.TOOL, ui[2].role)
        assertTrue(ui[2].isError)
        assertEquals("", ui[2].content)
        assertEquals("", ui[2].toolArgs)
    }

    @Test fun attachmentWithoutContextFallsBackToPlaceholderText() {
        val msg = PluginSessionMessage("m", "user", 1L, "done", listOf(
            PluginMessageBlock.Text("see"),
            PluginMessageBlock.Attachment("file", "a.pdf", "application/pdf", "/tmp/a.pdf", "att1", 12L)
        ))
        val ui = PluginSessionUiMapper.toUiMessages(msg).single()
        assertTrue(ui.content.contains("see"))
        assertTrue(ui.content.contains("[附件：a.pdf]"))
        assertTrue(ui.attachments.isEmpty())
        val unnamed = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage("m", "user", 1L, "done", listOf(PluginMessageBlock.Attachment("file", null, null, null, null, null)))
        ).single()
        assertTrue(unnamed.content.contains("[附件]"))
    }

    @Test fun attachmentMapsWhenReadSupportedAndIdPresent() {
        val msg = PluginSessionMessage("m", "user", 1L, "done", listOf(
            PluginMessageBlock.Text("see"),
            PluginMessageBlock.Attachment("image", "a.png", "image/png", "/tmp/a.png", "att-1", 99L)
        ))
        val ui = PluginSessionUiMapper.toUiMessages(msg, context).single()
        assertEquals("see", ui.content)
        assertEquals(1, ui.attachments.size)
        val a = ui.attachments[0]
        assertEquals("a.png", a.fileName)
        assertEquals("/tmp/a.png", a.containerPath)
        assertEquals("image/png", a.mimeType)
        assertEquals(99L, a.sizeBytes)
        assertTrue(a.isImage)
        assertEquals("src", a.externalSourceKey)
        assertEquals("p", a.externalPluginId)
        assertEquals("s", a.externalSessionId)
        assertEquals("m", a.externalMessageId)
        assertEquals("att-1", a.externalAttachmentId)
        assertEquals("tok", a.externalSelectionToken)
    }

    @Test fun attachmentUnsupportedOrMissingIdFallsBackToText() {
        val msg = PluginSessionMessage("m", "user", 1L, "done", listOf(
            PluginMessageBlock.Attachment("file", "a.txt", "text/plain", "/a", "att-1", 1L)
        ))
        val unsupported = PluginSessionUiMapper.toUiMessages(msg, context.copy(readSupported = false)).single()
        assertTrue(unsupported.attachments.isEmpty())
        assertTrue(unsupported.content.contains("[附件：a.txt]"))
        val missingId = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage("m", "user", 1L, "done", listOf(PluginMessageBlock.Attachment("file", "a.txt", "text/plain", "/a", "  ", 1L))), context
        ).single()
        assertTrue(missingId.attachments.isEmpty())
    }

    @Test fun nonImageAttachmentIsMarkedNotImageButImageMimeWins() {
        val file = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage("m", "user", 1L, "done", listOf(PluginMessageBlock.Attachment("file", "a.bin", "application/octet-stream", "/a", "id", 1L))), context
        ).single().attachments.single()
        assertFalse(file.isImage)
        assertEquals(1L, file.sizeBytes)
        val byMime = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage("m", "user", 1L, "done", listOf(PluginMessageBlock.Attachment("file", "a.png", "IMAGE/PNG", "/a", "id", 1L))), context
        ).single().attachments.single()
        assertTrue(byMime.isImage)
    }

    @Test fun attachmentOnlyMessageStillProducesBubbleWhenMapped() {
        val ui = PluginSessionUiMapper.toUiMessages(
            PluginSessionMessage("m", "user", 1L, "done", listOf(PluginMessageBlock.Attachment("image", "a.png", "image/png", "/a", "id", null))), context
        )
        assertEquals(1, ui.size)
        assertEquals("", ui[0].content)
        assertEquals(0L, ui[0].attachments.single().sizeBytes)
    }

    private fun summary(pluginId: String, pluginName: String, id: String, mode: String? = null, updatedAt: Long? = null) = PluginSessionSummary(
        id = id, sessionId = id, sourceKey = "k", sourceTitle = "t", pluginId = pluginId, pluginName = pluginName,
        pluginVersion = "1.0", title = "Title $id", status = "idle", running = false, updatedAt = updatedAt,
        group = "", hostName = "", workspaceTitle = "", mode = mode
    )

    @Test fun toGroupsPreservesInputOrderAndFirstPluginName() {
        val groups = PluginSessionUiMapper.toGroups(listOf(
            summary("b", "Plugin B", "1"), summary("a", "Plugin A", "2"), summary("b", "Plugin B2", "3")
        ))
        assertEquals(listOf("b", "a"), groups.map { it.pluginId })
        assertEquals(listOf("1", "3"), groups[0].sessions.map { it.id })
        assertEquals("Plugin B", groups[0].pluginName)
        assertEquals("2", groups[1].sessions.single().id)
        assertTrue(PluginSessionUiMapper.toGroups(emptyList()).isEmpty())
    }

    @Test fun toChatSessionUsesUpdatedAtAndLocaleSafeModeFallback() {
        val s = PluginSessionUiMapper.toChatSession(summary("p", "P", "id1", mode = "PLAN", updatedAt = 123L))
        assertEquals("id1", s.id)
        assertEquals("Title id1", s.title)
        assertEquals(123L, s.createdAt)
        assertEquals(123L, s.updatedAt)
        assertEquals("", s.workspacePath)
        assertEquals(AgentMode.PLAN, s.mode)
        val fallback = PluginSessionUiMapper.toChatSession(summary("p", "P", "id2", mode = "BOGUS", updatedAt = null))
        assertEquals(AgentMode.BUILD, fallback.mode)
        assertEquals(0L, fallback.createdAt)
        val noMode = PluginSessionUiMapper.toChatSession(summary("p", "P", "id3"))
        assertEquals(AgentMode.BUILD, noMode.mode)
        val effort = PluginSessionUiMapper.toChatSession(summary("p", "P", "id4").copy(reasoningEffort = "high"))
        assertEquals(com.aiverse.feature.agent.domain.model.ReasoningEffort.HIGH, effort.reasoningEffort)
        val defaultEffort = PluginSessionUiMapper.toChatSession(summary("p", "P", "id5"))
        assertEquals(com.aiverse.feature.agent.domain.model.ReasoningEffort.MEDIUM, defaultEffort.reasoningEffort)
    }
}
