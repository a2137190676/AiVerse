package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.plugins.data.PluginRecord
import com.aiverse.feature.plugins.domain.InstalledPlugin
import com.aiverse.feature.plugins.domain.LocalizedText
import com.aiverse.feature.plugins.domain.PluginInstallOrigin
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.PluginManifest
import com.aiverse.feature.plugins.domain.newmodel.PluginExternalSessionDefinition
import com.aiverse.feature.plugins.domain.newmodel.PluginSessionSourceDefinition
import com.aiverse.feature.plugins.domain.PluginExternalSessionHandlersRef
import com.aiverse.feature.plugins.domain.PluginSessionSourceHandlersRef
import com.aiverse.feature.plugins.domain.newmodel.PluginContent
import com.aiverse.feature.plugins.domain.newmodel.PluginRuntime
import com.aiverse.feature.plugins.domain.session.PluginMessageBlock
import java.io.File
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSessionSourceServiceTest {

    @Test
    fun listAndRead_parsePluginPayload() = runBlocking {
        val pluginManager = mockk<PluginManager>(relaxed = true)
        val runtimeManager = mockk<PluginRuntimeManager>(relaxed = true)
        val runtime = PluginRuntime(
            pluginId = "test.remote",
            type = "javascript",
            installDir = File("."),
            entryFile = File("main.js"),
            command = listOf("node", "main.js")
        )
        val handlers = PluginSessionSourceHandlersRef(
            listSessions = "sessionSource.listSessions",
            readSession = "sessionSource.readSession",
            sendMessage = "sessionSource.sendMessage",
            interruptSession = "sessionSource.interruptSession",
            createSession = "sessionSource.createSession"
        )
        val content = PluginContent(
            runtime = runtime,
            sessionSources = listOf(
                PluginSessionSourceDefinition(
                    pluginId = "test.remote",
                    localId = "remote",
                    title = LocalizedText.single("Remote"),
                    handlers = handlers,
                    pluginVersion = "1.0.0"
                )
            )
        )
        val record = PluginRecord(
            id = "test.remote",
            version = "1.0.0",
            enabled = true,
            installedAt = 0L,
            origin = "local",
            archiveSha256 = "",
            manifestSha256 = ""
        )
        val installed = InstalledPlugin(
            manifest = mockk<PluginManifest>(relaxed = true),
            installDir = File("."),
            enabled = true,
            content = content,
            source = PluginInstallOrigin(kind = record.origin),
            record = record
        )
        every { pluginManager.plugins } returns MutableStateFlow(listOf(installed))
        every { pluginManager.ensureLoaded() } returns Unit

        val listJson = buildJsonObject {
            put("sessions", buildJsonArray {
                add(buildJsonObject {
                    put("sessionId", "session-1")
                    put("title", "Session 1")
                    put("status", "idle")
                    put("updatedAt", 123L)
                    put("hostName", "Host")
                    put("workspaceTitle", "Workspace")
                    put("group", "Host · Workspace")
                    put("capabilities", buildJsonArray { add(JsonPrimitive("read")); add(JsonPrimitive("send")) })
                    put("workflowId", "test.remote:remote:chat-flow")
                })
            })
        }
        val readJson = buildJsonObject {
            put("sessionId", "session-1")
            put("title", "Session 1")
            put("status", "running")
            put("hasMore", false)
            put("messages", buildJsonArray {
                add(buildJsonObject {
                    put("id", "message-1")
                    put("role", "assistant")
                    put("createdAt", 456L)
                    put("status", "done")
                    put("blocks", buildJsonArray {
                        add(buildJsonObject {
                            put("type", "text")
                            put("text", "hello")
                        })
                    })
                })
            })
        }
        coEvery {
            runtimeManager.invoke(any(), any(), any(), any(), any(), any(), any())
        } answers {
            if (arg<String>(3) == handlers.listSessions) listJson else readJson
        }

        val service = PluginSessionSourceService(pluginManager, runtimeManager, PluginSessionRegistry(), PluginSessionWorkflowMessageStore(newStoreDirectory()))
        val listed = service.listSessions()
        assertEquals(1, listed.sessions.size)
        assertEquals("test.remote:remote", listed.sessions.single().sourceKey)
        assertEquals("Session 1", listed.sessions.single().title)
        assertEquals("test.remote:remote:chat-flow", listed.sessions.single().workflowId)

        val page = service.readSession("test.remote:remote", "session-1")
        assertEquals(1, page.messages.size)
        assertEquals("hello", (page.messages.single().blocks.single() as PluginMessageBlock.Text).text)
        assertTrue(page.messages.single().id == "message-1")
    }

    @Test
    fun modernSession_readsAttachmentChunkFromRegisteredIdentity() = runBlocking {
        val pluginManager = mockk<PluginManager>(relaxed = true)
        val runtimeManager = mockk<PluginRuntimeManager>(relaxed = true)
        val runtime = PluginRuntime(
            pluginId = "test.remote",
            type = "javascript",
            installDir = File("."),
            entryFile = File("main.js"),
            command = listOf("node", "main.js")
        )
        val handlers = PluginExternalSessionHandlersRef(
            readMessages = "sessions.read",
            readAttachment = "sessions.readAttachment"
        )
        val content = PluginContent(
            runtime = runtime,
            sessions = listOf(
                PluginExternalSessionDefinition(
                    pluginId = "test.remote",
                    localId = "remote",
                    title = LocalizedText.single("Remote"),
                    description = LocalizedText.single("Remote sessions"),
                    handlers = handlers,
                    runtime = runtime,
                    pluginVersion = "1.0.0"
                )
            )
        )
        val record = PluginRecord(
            id = "test.remote",
            version = "1.0.0",
            enabled = true,
            installedAt = 0L,
            origin = "local",
            archiveSha256 = "",
            manifestSha256 = ""
        )
        val installed = InstalledPlugin(
            manifest = mockk<PluginManifest>(relaxed = true),
            installDir = File("."),
            enabled = true,
            content = content,
            source = PluginInstallOrigin(kind = record.origin),
            record = record
        )
        every { pluginManager.plugins } returns MutableStateFlow(listOf(installed))
        every { pluginManager.ensureLoaded() } returns Unit

        val readJson = buildJsonObject {
            put("sessionId", "session-1")
            put("messages", buildJsonArray {
                add(buildJsonObject {
                    put("id", "message-1")
                    put("role", "user")
                    put("status", "done")
                    put("blocks", buildJsonArray {
                        add(buildJsonObject {
                            put("type", "attachment")
                            put("id", "attachment-1")
                            put("kind", "image")
                            put("name", "shot.png")
                            put("mimeType", "image/png")
                            put("size", 5L)
                        })
                    })
                })
            })
        }
        val chunkJson = buildJsonObject {
            put("data", "aGVsbG8=")
            put("offset", 0L)
            put("size", 5L)
            put("eof", true)
            put("mimeType", "image/png")
        }
        var capturedReadAttachmentArgs: JsonObject? = null
        coEvery {
            runtimeManager.invoke(any(), any(), any(), any(), any(), any(), any())
        } answers {
            when (arg<String>(3)) {
                "sessions.readAttachment" -> {
                    capturedReadAttachmentArgs = arg<JsonObject>(4)
                    chunkJson
                }
                else -> readJson
            }
        }

        val service = PluginSessionSourceService(pluginManager, runtimeManager, PluginSessionRegistry(), PluginSessionWorkflowMessageStore(newStoreDirectory()))
        assertTrue(service.supportsAttachmentRead("test.remote:remote"))

        val page = service.readSession("test.remote:remote", "test.remote:remote|session-1")
        val attachment = page.messages.single().blocks
            .filterIsInstance<PluginMessageBlock.Attachment>()
            .single()
        assertEquals("attachment-1", attachment.id)

        val chunk = service.readAttachment(
            sourceKey = "test.remote:remote",
            sessionId = "test.remote:remote|session-1",
            messageId = "message-1",
            attachmentId = "attachment-1",
            offset = 0L,
            maxBytes = 1024
        )
        assertEquals("hello", String(chunk.data))
        assertEquals(0L, chunk.offset)
        assertEquals(5L, chunk.size)
        assertTrue(chunk.eof)
        assertEquals("image/png", chunk.mimeType)
        assertEquals(
            "session-1",
            (capturedReadAttachmentArgs?.get("sessionId") as? JsonPrimitive)?.content
        )
        assertEquals(
            "attachment-1",
            (capturedReadAttachmentArgs?.get("attachmentId") as? JsonPrimitive)?.content
        )
    }
}
