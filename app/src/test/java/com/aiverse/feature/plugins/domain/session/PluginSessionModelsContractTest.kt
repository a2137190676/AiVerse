package com.aiverse.feature.plugins.domain.session

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSessionModelsContractTest {
    @Test fun summaryDefaultsMatchBuiltinOrLegacySessions() {
        val s = PluginSessionSummary(
            id = "x:remote|1", sessionId = "1", sourceKey = "x:remote", sourceTitle = "Remote",
            pluginId = "x", pluginName = "X", pluginVersion = "1", title = "T", status = "idle",
            running = false, updatedAt = null, group = "g", hostName = "h", workspaceTitle = "w"
        )
        assertTrue(s.capabilities.isEmpty())
        assertNull(s.providerId)
        assertNull(s.model)
        assertNull(s.executionMode)
        assertFalse(s.isPinned)
        assertNull(s.workflowId)
        assertNull(s.mode)
    }

    @Test fun summaryExternalOverridesCopyIndependently() {
        val s = PluginSessionSummary(
            id = "id", sessionId = "s", sourceKey = "k", sourceTitle = "t", pluginId = "p",
            pluginName = "pn", pluginVersion = "v", title = "T", status = "busy", running = true,
            updatedAt = 5L, group = "g", hostName = "h", workspaceTitle = "w"
        )
        val remote = s.copy(providerId = "p1", model = "m", executionMode = "remote", workflowId = "p:f", mode = "PLAN", isPinned = true)
        assertEquals("p1", remote.providerId)
        assertEquals("m", remote.model)
        assertEquals("remote", remote.executionMode)
        assertEquals("p:f", remote.workflowId)
        assertEquals("PLAN", remote.mode)
        assertTrue(remote.isPinned)
        assertNull(s.mode)
        assertEquals(remote, remote.copy())
    }

    @Test fun messageBlockTypesPreserveValues() {
        assertEquals(PluginMessageBlock.Text("a"), PluginMessageBlock.Text("a"))
        assertEquals(PluginMessageBlock.Reasoning("r"), PluginMessageBlock.Reasoning("r"))
        assertEquals(PluginMessageBlock.Notice("n"), PluginMessageBlock.Notice("n"))
        val tool = PluginMessageBlock.Tool("c", "read", "ok", "{}", "out")
        assertEquals("read", tool.name)
        assertEquals("c", tool.callId)
        val att = PluginMessageBlock.Attachment("image", "a.png", "image/png", "/a")
        assertNull(att.id)
        assertNull(att.size)
        assertEquals("image/png", att.copy(id = "att1", size = 10).mimeType)
    }

    @Test fun sessionMessageAndPageDefaults() {
        val msg = PluginSessionMessage("id", "user", null, "done", listOf(PluginMessageBlock.Text("hi")))
        assertNull(msg.createdAt)
        val page = PluginSessionPage("s", "T", "idle", listOf(msg), false, null)
        assertFalse(page.hasMore)
        assertNull(page.nextCursor)
        assertEquals(1, page.messages.size)
        val p2 = page.copy(hasMore = true, nextCursor = JsonPrimitive("c"))
        assertTrue(p2.hasMore)
        assertEquals(JsonPrimitive("c"), p2.nextCursor)
    }

    @Test fun attachmentChunkByteArrayEquality() {
        val a = PluginSessionAttachmentChunk(byteArrayOf(1, 2), 0, 2, false, "image/png")
        val b = PluginSessionAttachmentChunk(byteArrayOf(1, 2), 0, 2, false, "image/png")
        val c = PluginSessionAttachmentChunk(byteArrayOf(1, 3), 0, 2, false, "image/png")
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
        assertTrue(a != c)
        val eof = a.copy(eof = true, offset = 2)
        assertTrue(eof.eof)
        assertEquals(2L, eof.offset)
    }

    @Test fun listResultAndGroupDefaultErrors() {
        val r = PluginSessionListResult(emptyList())
        assertTrue(r.errors.isEmpty())
        val g = PluginSessionGroup("p", "P", emptyList())
        assertFalse(g.loading)
        assertNull(g.error)
        assertTrue(g.sessions.isEmpty())
        assertEquals(2, PluginSessionListResult(emptyList(), listOf("a", "b")).errors.size)
    }

    @Test fun sourceProtocolConstantsAreStable() {
        assertEquals("legacy", PluginSessionSource.PROTOCOL_LEGACY)
        assertEquals("sessions", PluginSessionSource.PROTOCOL_SESSIONS)
        assertTrue(PluginSessionSource.PROTOCOL_LEGACY != PluginSessionSource.PROTOCOL_SESSIONS)
    }
}
