package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.plugins.domain.InstalledPlugin
import com.aiverse.feature.plugins.domain.LocalizedText
import com.aiverse.feature.plugins.domain.PluginExecutionBackendCapabilitiesRef
import com.aiverse.feature.plugins.domain.PluginExecutionBackendHandlersRef
import com.aiverse.feature.plugins.domain.PluginHostException
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.newmodel.PluginContent
import com.aiverse.feature.plugins.domain.newmodel.PluginExecutionBackendDefinition
import com.aiverse.feature.plugins.domain.newmodel.PluginRuntime
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class PluginWorkspaceHostServiceTest {
    private val runtimeRef = PluginRuntime(
        pluginId = "demo.cloud",
        type = "node",
        installDir = File("/tmp/demo"),
        entryFile = File("/tmp/demo/main.js"),
        command = listOf("node", "main.js")
    )
    private val backend = PluginExecutionBackendDefinition(
        pluginId = "demo.cloud",
        localId = "sandbox",
        name = LocalizedText(mapOf("default" to "Cloud")),
        description = LocalizedText(mapOf("default" to "")),
        capabilities = PluginExecutionBackendCapabilitiesRef(),
        handlers = PluginExecutionBackendHandlersRef(fs = "fs", exec = "exec"),
        runtime = runtimeRef,
        pluginVersion = "1.0.0"
    )

    private fun service(
        registry: PluginWorkspaceRegistry = PluginWorkspaceRegistry(),
        models: PluginWorkspaceModelRegistry = PluginWorkspaceModelRegistry()
    ): PluginWorkspaceHostService {
        val plugin = mockk<InstalledPlugin>(relaxed = true) {
            every { id } returns "demo.cloud"
            every { isActive } returns true
            every { content } returns PluginContent(executionBackends = listOf(backend))
        }
        val manager = mockk<PluginManager>(relaxed = true) {
            every { ensureLoaded() } just Runs
            every { plugins } returns MutableStateFlow(listOf(plugin))
        }
        return PluginWorkspaceHostService(manager, registry, models)
    }

    private fun params(text: String) = Json.parseToJsonElement(text) as JsonObject

    @Test
    fun setDefaultModel_scopesByWorkspaceWithBackendFallbackAndRejectsForeignOwnership() {
        val models = PluginWorkspaceModelRegistry()
        val service = service(models = models)
        val providerId = "plugin:demo.cloud:main"

        val backendLevel = service.setDefaultModel("demo.cloud", params("""
            {"backendId":"demo.cloud:sandbox","providerId":"$providerId","model":"gpt-5"}
        """))
        assertEquals("gpt-5", backendLevel.jsonObject["model"]?.jsonPrimitive?.content)
        assertEquals(providerId, backendLevel.jsonObject["providerId"]?.jsonPrimitive?.content)
        service.setDefaultModel("demo.cloud", params("""
            {"backendId":"demo.cloud:sandbox","workspaceId":"ws-1","providerId":"$providerId","model":"o3"}
        """))

        assertEquals(providerId to "o3", models.defaultModelFor("demo.cloud:sandbox", "ws-1")?.let { it.providerId to it.model })
        assertEquals(providerId to "gpt-5", models.defaultModelFor("demo.cloud:sandbox", "ws-2")?.let { it.providerId to it.model })
        assertNull(models.defaultModelFor("demo.cloud:other", "ws-1"))

        try {
            service.setDefaultModel("demo.cloud", params("""
                {"backendId":"demo.cloud:sandbox","providerId":"plugin:other.plugin:main","model":"gpt-5"}
            """))
            fail("expected FORBIDDEN for foreign provider")
        } catch (e: PluginHostException) {
            assertEquals("FORBIDDEN", e.code)
        }
        try {
            service.setDefaultModel("demo.cloud", params("""
                {"backendId":"demo.cloud:other","providerId":"$providerId","model":"gpt-5"}
            """))
            fail("expected FORBIDDEN for foreign backend")
        } catch (e: PluginHostException) {
            assertEquals("FORBIDDEN", e.code)
        }
        try {
            service.setDefaultModel("demo.cloud", params("""
                {"backendId":"demo.cloud:sandbox","providerId":"$providerId","model":" "}
            """))
            fail("expected PARAM_INVALID for blank model")
        } catch (e: PluginHostException) {
            assertEquals("PARAM_INVALID", e.code)
        }
    }
}
