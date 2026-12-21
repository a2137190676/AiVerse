package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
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
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSessionHostCleanupAndModeTest {

    private fun installed(): InstalledPlugin {
        val manifest = mockk<PluginManifest>(relaxed = true)
        every { manifest.id } returns "test.modern"
        val runtime = PluginRuntime("test.modern", "javascript", File("."), File("main.js"), listOf("node", "main.js"))
        val handlers = PluginExternalSessionHandlersRef(refresh = "refresh", readMessages = "read")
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
        val record = PluginRecord("test.modern", "1.0.0", enabled = true, installedAt = 0L, origin = "local", archiveSha256 = "", manifestSha256 = "")
        return InstalledPlugin(manifest, File("."), enabled = true, content = content, source = PluginInstallOrigin("local"), record = record)
    }

    @Test
    fun setSessionsParsesModeAndRemoveDeletesWorkflowMessages() = runBlocking {
        val pluginManager = mockk<PluginManager>(relaxed = true)
        every { pluginManager.plugins } returns MutableStateFlow(listOf(installed()))
        every { pluginManager.ensureLoaded() } returns Unit
        val registry = PluginSessionRegistry()
        val store = PluginSessionWorkflowMessageStore(newStoreDirectory())
        val service = PluginSessionHostService(pluginManager, registry, PluginSessionEventBus(), store)

        service.setSessions("test.modern", buildJsonObject {
            put("sourceId", "remote")
            put("sessions", buildJsonArray {
                add(buildJsonObject {
                    put("sessionId", "s-1")
                    put("title", "One")
                    put("mode", "plan")
                })
            })
        })
        val session = registry.findSession("test.modern:remote|s-1")!!
        assertEquals("PLAN", session.mode)

        store.upsert(session.sourceKey, session.sessionId, testUiMessage(id = "user-1", role = MessageRole.USER, content = "hi"))
        store.upsert("other.plugin:remote", "s-1", testUiMessage(id = "other", role = MessageRole.USER, content = "keep"))
        assertEquals(1, store.load(session.sourceKey, session.sessionId).size)

        service.removeSessions("test.modern", buildJsonObject {
            put("sourceId", "remote")
            put("sessionIds", buildJsonArray { add(kotlinx.serialization.json.JsonPrimitive("s-1")) })
        })
        assertNull(registry.findSession("test.modern:remote|s-1"))
        assertTrue(store.load(session.sourceKey, session.sessionId).isEmpty())
        assertEquals(1, store.load("other.plugin:remote", "s-1").size)
    }

    @Test
    fun deleteByPluginRemovesOnlyThatPluginFiles() = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("demo.one:remote", "s1", testUiMessage(id = "a"))
        store.upsert("demo.one:remote", "s2", testUiMessage(id = "b"))
        store.upsert("demo.two:remote", "s1", testUiMessage(id = "c"))

        store.deleteByPlugin("demo.one")

        assertTrue(store.load("demo.one:remote", "s1").isEmpty())
        assertTrue(store.load("demo.one:remote", "s2").isEmpty())
        assertEquals(listOf("c"), store.load("demo.two:remote", "s1").map { it.id })
        assertTrue(dir.listFiles().orEmpty().none { it.name.endsWith(".json") && store.load("demo.one:remote", "s1").any() })
    }
}
