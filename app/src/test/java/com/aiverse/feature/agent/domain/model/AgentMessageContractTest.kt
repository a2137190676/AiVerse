package com.aiverse.feature.agent.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentMessageContractTest {
    @Test fun userMessageDefaults() {
        val m = AgentMessage.UserMessage(content = "hi")
        assertEquals("hi", m.content)
        assertTrue(m.images.isEmpty())
        assertTrue(m.id.isNotBlank())
        assertTrue(m.id != AgentMessage.UserMessage(content = "hi").id)
    }

    @Test fun assistantMessageDefaults() {
        val m = AgentMessage.AssistantMessage(content = "ok")
        assertTrue(m.toolCalls.isEmpty())
        assertEquals("", m.reasoning)
        assertEquals("", m.signature)
        assertEquals("", m.thinkingBlocksJson)
        assertTrue(m.images.isEmpty())
        assertEquals(0, m.inputTokens)
    }

    @Test fun toolResultUsesExplicitMessageIdAndFallbackResult() {
        val m = AgentMessage.ToolResultMessage(toolName = "t", result = "full", messageId = "msg-1")
        assertEquals("msg-1", m.messageId)
        assertEquals("msg-1", (m as AgentMessage).id)
        assertEquals("full", m.result)
        assertEquals(null, m.modelResult)
    }

    @Test fun toolResultGeneratedMessageIdHasToolPrefix() {
        val m = AgentMessage.ToolResultMessage(toolName = "t", result = "r")
        assertTrue(m.messageId.startsWith("tool_"))
        assertEquals(m.messageId, (m as AgentMessage).id)
    }

    @Test fun agentMessageExtensionMatchesIds() {
        val u = AgentMessage.UserMessage(id = "u", content = "x")
        val a = AgentMessage.AssistantMessage(id = "a", content = "y")
        val t = AgentMessage.ToolResultMessage(id = "tid", toolName = "n", result = "z", messageId = "mid")
        assertEquals("u", u.id)
        assertEquals("a", a.id)
        assertEquals("tid", t.id)
        assertEquals("mid", t.messageId)
        assertEquals("mid", (t as AgentMessage).id)
    }

    @Test fun dataClassCopyAndInequality() {
        val a = AgentMessage.AssistantMessage(id = "a", content = "c", inputTokens = 5)
        assertEquals(a, a.copy())
        assertNotEquals(a, a.copy(inputTokens = 6))
        assertEquals("a", a.copy(content = "changed").id)
    }

    @Test fun imageAndAttachmentDefaults() {
        val img = AgentImage("image/png", "AAA")
        assertEquals("", img.path)
        val att = AgentFileAttachment("a.txt", "/w/a.txt", mimeType = "text/plain")
        assertEquals("", att.localPath)
        assertEquals(0L, att.sizeBytes)
        assertEquals(false, att.isImage)
        assertEquals(CONTEXT_COMPACTION_MARKER, "What did we do so far?")
        assertTrue(CONTEXT_SUMMARY_LEGACY_PREFIX.startsWith("【系统提示"))
    }

    @Test fun contextDefaultsAreSafeForNewSession() {
        val c = AgentContext(null, null, "/w", null)
        assertTrue(c.history.isEmpty())
        assertTrue(c.inputImages.isEmpty())
        assertTrue(c.inputAttachments.isEmpty())
        assertEquals(AgentMode.BUILD, c.mode)
        assertEquals(null, c.modeBeforePlan)
        assertEquals(null, c.goal)
        assertEquals("", c.workflowState.orEmpty())
    }
}
