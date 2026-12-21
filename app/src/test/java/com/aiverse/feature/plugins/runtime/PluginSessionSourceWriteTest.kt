package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.plugins.data.PluginRecord
import com.aiverse.feature.plugins.domain.InstalledPlugin
import com.aiverse.feature.plugins.domain.LocalizedText
import com.aiverse.feature.plugins.domain.PluginExternalSessionHandlersRef
import com.aiverse.feature.plugins.domain.PluginInstallOrigin
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.PluginManifest
import com.aiverse.feature.plugins.domain.newmodel.PluginContent
import com.aiverse.feature.plugins.domain.newmodel.PluginExternalSessionDefinition
import com.aiverse.feature.plugins.domain.newmodel.PluginRuntime
import com.aiverse.feature.plugins.domain.session.PluginMessageBlock
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PluginSessionSourceWriteTest {

    private val runtime = PluginRuntime(
        pluginId = "test.modern",
        type = "javascript",
        installDir = File("."),
        entryFile = File("main.js"),
        command = listOf("node", "main.js")
    )

    private val handlers = PluginExternalSessionHandlersRef(
        refresh = "sessions.refresh",
        readMessages = "sessions.read",
        createSession = "sessions.create",
        deleteSession = "sessions.delete",
        renameSession = "sessions.rename",
        pinSession = "sessions.pin",
        readAttachment = "sessions.attachment"
    )

    private fun installed(): InstalledPlugin {
        val manifest = mockk<PluginManifest>(relaxed = true)
        every { manifest.id } returns "test.modern"
        val content = PluginContent(
            runtime = runtime,
            sessions = listOf(
                PluginExternalSessionDefinition(
                    pluginId = "test.modern",
                    localId = "remote",
                    title = LocalizedText.single("Remote"),
                    description = LocalizedText.single(""),
                    handlers = handlers,
                    runtime = runtime,
                    pluginVersion = "1.0.0"
                )
            )
        )
        val record = PluginRecord(
            id = "test.modern",
            version = "1.0.0",
            enabled = true,
            installedAt = 0L,
            origin = "local",
            archiveSha256 = "",
            manifestSha256 = ""
        )
        return InstalledPlugin(
            manifest = manifest,
            installDir = File("."),
            enabled = true,
            content = content,
            source = PluginInstallOrigin(kind = record.origin),
            record = record
        )
    }

    @Test
    fun writeHandlers_updateRegistryAndReadAttachment() = runBlocking {
        val pluginManager = mockk<PluginManager>(relaxed = true)
        val runtimeManager = mockk<PluginRuntimeManager>(relaxed = true)
        every { pluginManager.plugins } returns MutableStateFlow(listOf(installed()))
        every { pluginManager.ensureLoaded() } returns Unit
        val registry = PluginSessionRegistry()
        val store = PluginSessionWorkflowMessageStore(newStoreDirectory())
        val service = PluginSessionSourceService(pluginManager, runtimeManager, registry, store)
        service.syncDeclaredSources()

        val readJson = buildJsonObject {
            put("sessionId", "s-1")
            put("messages", buildJsonArray {
                add(buildJsonObject {
                    put("id", "m-1")
                    put("role", "assistant")
                    put("blocks", buildJsonArray {
                        add(buildJsonObject {
                            put("type", "image")
                            put("id", "att-1")
                            put("name", "a.txt")
                            put("mimeType", "text/plain")
                            put("size", 5L)
                        })
                    })
                })
            })
        }
        coEvery {
            runtimeManager.invoke(any(), any(), any(), any(), any(), any(), any())
        } answers {
            when (arg<String>(3)) {
                "sessions.read" -> readJson
                "sessions.create" -> buildJsonObject {
                    put("session", buildJsonObject {
                        put("sessionId", "s-new")
                        put("title", "New")
                        put("mode", "plan")
                    })
                }
                "sessions.rename" -> buildJsonObject { put("title", "Renamed") }
                "sessions.pin" -> buildJsonObject { put("isPinned", true) }
                "sessions.delete" -> buildJsonObject { put("ok", true) }
                "sessions.attachment" -> buildJsonObject {
                    put("data", "aGVsbG8=")
                    put("offset", 0L)
                    put("size", 5L)
                    put("eof", true)
                    put("mimeType", "text/plain")
                }
                else -> buildJsonObject {}
            }
        }

        val page = service.readSession("test.modern:remote", "s-1")
        val attachment = page.messages.single().blocks.single() as PluginMessageBlock.Attachment
        assertEquals("att-1", attachment.id)
        assertArrayEquals("hello".toByteArray(), service.readAttachment("test.modern:remote", "s-1", "m-1", "att-1").data)

        val created = service.createSession("test.modern:remote", "New")
        assertEquals("s-new", created.sessionId)
        assertEquals("New", registry.findSession(created.id)?.title)
        assertEquals("PLAN", registry.findSession(created.id)?.mode)

        service.renameSession("test.modern:remote", "s-new", "Renamed")
        assertEquals("Renamed", registry.findSession(created.id)?.title)

        service.pinSession("test.modern:remote", "s-new", true)
        assertEquals(true, registry.findSession(created.id)?.isPinned)

        store.upsert(created.sourceKey, created.sessionId, testUiMessage(id = "persisted-user", role = com.aiverse.feature.agent.presentation.MessageRole.USER, content = "hi"))
        assertEquals(1, store.load(created.sourceKey, created.sessionId).size)
        assertEquals(true, service.deleteSession("test.modern:remote", "s-new"))
        assertNull(registry.findSession(created.id))
        assertEquals(0, store.load(created.sourceKey, created.sessionId).size)
    }
}
