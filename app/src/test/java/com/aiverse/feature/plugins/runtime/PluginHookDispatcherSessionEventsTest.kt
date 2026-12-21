package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.session.ExternalSessionObservation
import com.aiverse.feature.agent.domain.session.SessionUseCase
import com.aiverse.feature.plugins.data.PluginChatDisplayPermissionRepository
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.overlay.AppForegroundMonitor
import com.aiverse.feature.workspace.data.repository.WorkspaceRepository
import com.aiverse.feature.workspace.domain.model.Workspace
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class PluginHookDispatcherSessionEventsTest {

    private class Fixture(val workspacePath: String = "/gone") {
        val workspace = Workspace(name = "w", path = workspacePath, id = "w", backendId = "local")
        val workspaces = mockk<WorkspaceRepository>().apply {
            every { current } returns MutableStateFlow(workspace)
            every { workspaces } returns MutableStateFlow(listOf(workspace))
        }
        val sessions = mockk<SessionUseCase>(relaxed = true).apply {
            coEvery { getSessionById(any()) } returns null
        }
        val observations = PluginObservationEvents({ workspaces }, { sessions })
        val dispatcher: PluginHookDispatcher

        init {
            val pluginManager = mockk<PluginManager>(relaxed = true)
            every { pluginManager.plugins } returns MutableStateFlow(emptyList())
            val runtime = mockk<PluginRuntimeManager>(relaxed = true)
            val foreground = mockk<AppForegroundMonitor>()
            every { foreground.isForeground } returns MutableStateFlow(false)
            val permissions = mockk<PluginChatDisplayPermissionRepository>(relaxed = true)
            val registry = mockk<PluginSessionRegistry>(relaxed = true)
            every { registry.findSession(any()) } returns null
            dispatcher = PluginHookDispatcher(
                pluginManager = pluginManager,
                runtime = runtime,
                appForegroundMonitor = foreground,
                observations = observations,
                workspaces = workspaces,
                sessions = sessions,
                chatDisplayPermissions = permissions,
                pluginSessions = registry
            )
        }
    }

    @Test
    fun deletedSessionEventIsDeliveredWithoutRoomLookupAndPathChecked() = runBlocking {
        val f = Fixture("/gone")
        val events = mutableListOf<PluginObservationEvents.PageEvent>()
        val collector = async {
            f.observations.pageChanges.collect { if (it.name == "chat.session.deleted") events.add(it) }
        }
        delay(100)

        f.observations.sessionDeleted("removed", "/gone", null)
        f.observations.sessionDeleted("legacy-other", "/other", null)
        f.observations.sessionDeleted("legacy-same", "/gone/", null)
        withTimeout(3_000) {
            while (events.size < 2) delay(10)
        }
        collector.cancel()

        assertEquals(listOf("removed", "legacy-same"), events.map { it.payload["sessionId"]?.jsonPrimitive?.content })
        assertEquals(JsonPrimitive("local"), events.first().payload["sessionSource"])
    }

    @Test
    fun externalMutationEventsCarrySourceAndEditContent() = runBlocking {
        val f = Fixture("/w")
        val meta = ExternalSessionObservation("demo.source", "demo.source:codex")
        val events = mutableListOf<PluginObservationEvents.PageEvent>()
        val collector = async {
            f.observations.pageChanges.collect {
                if (it.name == "chat.message.edited" || it.name == "chat.session.deleted") events.add(it)
            }
        }
        delay(100)

        f.observations.messageEdited("demo.source:codex|s1", "m1", "新内容", "/w", meta)
        f.observations.sessionDeleted("demo.source:codex|s1", "/w", meta)
        withTimeout(3_000) {
            while (events.size < 2) delay(10)
        }
        collector.cancel()

        assertEquals(listOf("chat.message.edited", "chat.session.deleted"), events.map { it.name })
        val edit = events[0].payload
        assertEquals(JsonPrimitive("external"), edit["sessionSource"])
        assertEquals(JsonPrimitive("demo.source"), edit["pluginId"])
        assertEquals(JsonPrimitive("demo.source:codex"), edit["sourceKey"])
        assertEquals(JsonPrimitive("新内容"), edit["content"])
        assertEquals(JsonPrimitive("external"), events[1].payload["sessionSource"])
    }

    @Test
    fun externalReasoningEffortChangeCarriesSourceAndPreviousEffort() = runBlocking {
        val f = Fixture("/w")
        val meta = ExternalSessionObservation("demo.source", "demo.source:codex")
        val events = mutableListOf<PluginObservationEvents.PageEvent>()
        val collector = async {
            f.observations.pageChanges.collect {
                if (it.name == "chat.reasoning_effort.changed") events.add(it)
            }
        }
        delay(100)

        f.observations.reasoningEffortChanged("demo.source:codex|s1", "MEDIUM", "HIGH", "/w", meta)
        f.observations.reasoningEffortChanged("demo.source:codex|s1", "HIGH", "HIGH", "/w", meta)
        withTimeout(3_000) { while (events.isEmpty()) delay(10) }
        delay(100)
        collector.cancel()

        val event = events.single()
        assertEquals(JsonPrimitive("external"), event.payload["sessionSource"])
        assertEquals(JsonPrimitive("demo.source"), event.payload["pluginId"])
        assertEquals(JsonPrimitive("demo.source:codex"), event.payload["sourceKey"])
        assertEquals(JsonPrimitive("MEDIUM"), event.payload["previousEffort"])
        assertEquals(JsonPrimitive("HIGH"), event.payload["effort"])
    }
}
