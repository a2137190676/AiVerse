package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.repository.ProviderModelEvents
import com.aiverse.feature.agent.domain.session.SessionUseCase
import com.aiverse.feature.plugins.data.PluginChatDisplayPermissionRepository
import com.aiverse.feature.plugins.data.PluginRecord
import com.aiverse.feature.plugins.domain.InstalledPlugin
import com.aiverse.feature.plugins.domain.PluginHookEvents
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.newmodel.PluginContent
import com.aiverse.feature.plugins.domain.newmodel.PluginHook
import com.aiverse.feature.plugins.domain.newmodel.PluginRuntime
import com.aiverse.feature.plugins.overlay.AppForegroundMonitor
import com.aiverse.feature.workspace.data.repository.WorkspaceRepository
import com.aiverse.feature.workspace.domain.model.Workspace
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class PluginProviderModelEventsTest {

    @Test
    fun modelsChanged_skipsDispatcherWhenBothSetsAreEmpty() = runBlocking {
        val dispatcher = mockk<PluginHookDispatcher>(relaxed = true)
        val events: ProviderModelEvents = PluginProviderModelEvents(dispatcher)

        events.modelsChanged("plugin:demo.one:main", emptySet(), emptyList())

        coVerify(exactly = 0) { dispatcher.dispatchProviderModelsChanged(any(), any(), any()) }
    }

    @Test
    fun modelsChanged_forwardsAddedAndRemovedModels() = runBlocking {
        val dispatcher = mockk<PluginHookDispatcher>(relaxed = true)
        val events = PluginProviderModelEvents(dispatcher)

        events.modelsChanged("plugin:demo.one:main", listOf("gpt-5"), listOf("o3"))

        coVerify(exactly = 1) {
            dispatcher.dispatchProviderModelsChanged("plugin:demo.one:main", listOf("gpt-5"), listOf("o3"))
        }
    }

    @Test
    fun dispatchProviderModelsChanged_onlyInvokesTheOwningPluginWithSourceUser() = runBlocking {
        val runtimeRef = PluginRuntime(
            pluginId = "demo.one",
            type = "node",
            installDir = File("/tmp/demo"),
            entryFile = File("/tmp/demo/main.js"),
            command = listOf("node", "main.js")
        )
        val added = PluginHook("demo.one", "added", PluginHookEvents.PROVIDER_MODEL_ADDED, "hooks.added", runtimeRef)
        val removed = PluginHook("demo.one", "removed", PluginHookEvents.PROVIDER_MODEL_REMOVED, "hooks.removed", runtimeRef)
        val pluginRecord = mockk<PluginRecord> {
            every { version } returns "1.0.0"
        }
        val plugin = mockk<InstalledPlugin>(relaxed = true) {
            every { id } returns "demo.one"
            every { isActive } returns true
            every { content } returns PluginContent(hooks = listOf(added, removed))
            every { record } returns pluginRecord
        }
        val pluginManager = mockk<PluginManager>(relaxed = true) {
            every { ensureLoaded() } just Runs
            every { plugins } returns MutableStateFlow(listOf(plugin))
        }
        val runtime = mockk<PluginRuntimeManager>(relaxed = true) {
            coEvery {
                invoke(
                    any<String>(), any<String>(), any<PluginRuntime>(), any<String>(),
                    any<JsonObject>(), any<String>(), any<Long>()
                )
            } returns JsonObject(emptyMap())
        }
        val workspace = Workspace(name = "w", path = "/w", id = "w", backendId = "local")
        val workspaces = mockk<WorkspaceRepository>().apply {
            every { current } returns MutableStateFlow(workspace)
            every { workspaces } returns MutableStateFlow(listOf(workspace))
        }
        val sessions = mockk<SessionUseCase>(relaxed = true)
        val observations = PluginObservationEvents({ workspaces }, { sessions })
        val foreground = mockk<AppForegroundMonitor>().apply {
            every { isForeground } returns MutableStateFlow(false)
        }
        val dispatcher = PluginHookDispatcher(
            pluginManager = pluginManager,
            runtime = runtime,
            appForegroundMonitor = foreground,
            observations = observations,
            workspaces = workspaces,
            sessions = sessions,
            chatDisplayPermissions = mockk<PluginChatDisplayPermissionRepository>(relaxed = true),
            pluginSessions = mockk<PluginSessionRegistry>(relaxed = true)
        )

        dispatcher.dispatchProviderModelsChanged("plugin:demo.one:main", listOf("gpt-5"), listOf("o3"))
        dispatcher.dispatchProviderModelsChanged("openai", listOf("gpt-4"), emptyList())

        coVerify(timeout = 2_000) {
            runtime.invoke(
                pluginId = "demo.one",
                version = "1.0.0",
                runtime = runtimeRef,
                handler = "hooks.added",
                args = match {
                    it["providerId"]?.jsonPrimitive?.content == "plugin:demo.one:main" &&
                        it["model"]?.jsonPrimitive?.content == "gpt-5" &&
                        it["source"]?.jsonPrimitive?.content == "user"
                },
                method = "hook.invoke",
                timeoutMs = any()
            )
            runtime.invoke(
                pluginId = "demo.one",
                version = "1.0.0",
                runtime = runtimeRef,
                handler = "hooks.removed",
                args = match {
                    it["providerId"]?.jsonPrimitive?.content == "plugin:demo.one:main" &&
                        it["model"]?.jsonPrimitive?.content == "o3" &&
                        it["source"]?.jsonPrimitive?.content == "user"
                },
                method = "hook.invoke",
                timeoutMs = any()
            )
        }
        coVerify(exactly = 2) {
            runtime.invoke(
                any<String>(), any<String>(), any<PluginRuntime>(), any<String>(),
                any<JsonObject>(), any<String>(), any<Long>()
            )
        }
        assertEquals(2, listOf(added, removed).size)
    }
}
