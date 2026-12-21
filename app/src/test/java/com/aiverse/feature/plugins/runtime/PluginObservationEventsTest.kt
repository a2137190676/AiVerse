package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.container.BackendExecutionContext
import com.aiverse.feature.agent.domain.session.ExternalSessionObservation
import com.aiverse.feature.agent.domain.session.SessionUseCase
import com.aiverse.feature.agent.data.local.entity.ChatSessionEntity
import com.aiverse.feature.workspace.data.repository.WorkspaceRepository
import com.aiverse.feature.workspace.domain.model.Workspace
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

class PluginObservationEventsTest {

    private val workspaceA = Workspace(name = "a", path = "/a", id = "a", backendId = "local")
    private val workspaceB = Workspace(name = "b", path = "/b", id = "b", backendId = "local")

    private val workspaceRepository = mockk<WorkspaceRepository>().apply {
        every { current } returns MutableStateFlow(workspaceA)
        every { workspaces } returns MutableStateFlow(listOf(workspaceA, workspaceB))
    }
    private val sessions = mockk<SessionUseCase>().apply {
        coEvery { getSessionById(any()) } answers {
            val id = firstArg<String>()
            mockk<ChatSessionEntity>(relaxed = true) {
                every { workspacePath } returns if (id == "s-b") "/b" else "/a"
            }
        }
    }
    private val events = PluginObservationEvents(workspaceRepository, sessions)

    @Test
    fun sessionCreated_bindsWorkspaceOfSession() = runTest {
        val deferred = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.sessionCreated("s-a", source = "user")

        val event = deferred.await()
        assertEquals("chat.session.created", event.name)
        assertEquals(events.workspaceRefOf(workspaceA), event.workspaceRef)
        assertEquals("user", event.payload["source"]?.toString()?.trim('"'))
    }

    @Test
    fun modelChanged_includesPreviousValues() = runTest {
        val deferred = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.modelChanged("s-a", "p-old", "m-old", "p-new", "m-new")

        val payload = deferred.await().payload
        assertEquals("\"p-old\"", payload["previousProviderId"].toString())
        assertEquals("\"m-old\"", payload["previousModel"].toString())
        assertEquals("\"p-new\"", payload["providerId"].toString())
        assertEquals("\"m-new\"", payload["model"].toString())
    }

    @Test
    fun modeChanged_skipsNoopAndCarriesPreviousMode() = runTest {
        val deferred = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.modeChanged("s-a", "BUILD", "BUILD")
        events.modeChanged("s-a", "BUILD", "PLAN", source = "user")

        val payload = deferred.await().payload
        assertEquals("\"BUILD\"", payload["previousMode"].toString())
        assertEquals("\"PLAN\"", payload["mode"].toString())
        assertEquals("\"user\"", payload["source"].toString())
    }

    @Test
    fun captureWorkspaceRefForSession_usesSessionWorkspace() {
        runTest {
            assertEquals(events.workspaceRefOf(workspaceB), events.captureWorkspaceRefForSession("s-b"))
            assertEquals(events.workspaceRefOf(workspaceA), events.captureWorkspaceRefForSession("s-a"))
        }
    }

    @Test
    fun workspaceRef_isStableForSameWorkspace() {
        assertEquals(events.workspaceRefOf(workspaceA), events.workspaceRefOf(workspaceA.copy(name = "renamed-label")))
    }

    @Test
    fun captureWorkspaceRef_usesBoundBackgroundWorkspaceOverUiCurrent() = runTest {
        val background = Workspace(
            name = "bg",
            path = "/background",
            id = "bg",
            backendId = "plugin:demo"
        )
        assertEquals(events.workspaceRefOf(workspaceA), events.captureWorkspaceRef())

        withContext(BackendExecutionContext.bind(background)) {
            assertEquals(events.workspaceRefOf(background), events.captureWorkspaceRef())
            assertEquals(events.workspaceRefOf(background), events.captureWorkspaceRefForSession("s-a"))
        }
    }

    @Test
    fun boundContextWithoutWorkspace_doesNotFallBackToForeground() = runTest {
        val deferred = async(start = CoroutineStart.UNDISPATCHED) {
            withTimeoutOrNull(100) { events.changes.first() }
        }
        yield()
        withContext(BackendExecutionContext.bind(null)) {
            assertNull(events.captureWorkspaceRef())
            events.sessionCreated("s-a", source = "user")
            events.modelChanged("s-a", "p-old", "m-old", "p-new", "m-new")
        }
        assertNull(deferred.await())
    }

    @Test
    fun boundBackgroundSessionCreated_emitsBoundWorkspace() = runTest {
        val background = Workspace(
            name = "bg",
            path = "/background",
            id = "bg",
            backendId = "plugin:demo"
        )
        val deferred = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        withContext(BackendExecutionContext.bind(background)) {
            events.sessionCreated("background-session", source = "subagent")
        }

        val event = deferred.await()
        assertEquals(events.workspaceRefOf(background), event.workspaceRef)
        assertEquals("subagent", event.payload["source"]?.toString()?.trim('"'))
    }

    @Test
    fun externalSessionEvents_useProvidedWorkspacePath() = runTest {
        val created = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.sessionCreated("external-1", source = "plugin", workspacePath = "/b")
        val createdEvent = created.await()
        assertEquals(events.workspaceRefOf(workspaceB), createdEvent.workspaceRef)
        assertEquals("\"plugin\"", createdEvent.payload["source"].toString())

        val selected = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.sessionSelected("previous-1", "external-1", workspacePath = "/b")
        val selectedEvent = selected.await()
        assertEquals("chat.session.selected", selectedEvent.name)
        assertEquals(events.workspaceRefOf(workspaceB), selectedEvent.workspaceRef)

        val model = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.modelChanged("external-1", "p-old", "m-old", "p-new", "m-new", workspacePath = "/b")
        assertEquals(events.workspaceRefOf(workspaceB), model.await().workspaceRef)

        val mode = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.modeChanged("external-1", "PLAN", "BUILD", source = "user", workspacePath = "/b")
        val modePayload = mode.await().payload
        assertEquals("\"user\"", modePayload["source"].toString())
        assertEquals("\"PLAN\"", modePayload["previousMode"].toString())
        assertEquals("\"BUILD\"", modePayload["mode"].toString())
    }

    @Test
    fun reasoningEffortChanged_emitsOnlyOnActualChangeAndCarriesMetadata() = runTest {
        val received = async(start = CoroutineStart.UNDISPATCHED) { events.changes.take(2).toList() }
        events.reasoningEffortChanged("s1", "MEDIUM", "HIGH", workspacePath = "/a")
        events.reasoningEffortChanged("s1", "HIGH", "HIGH", workspacePath = "/a")
        events.reasoningEffortChanged("external-1", "HIGH", "LOW", workspacePath = "/a", external = ExternalSessionObservation("demo.source", "demo.source:codex"))

        val emitted = withTimeout(5_000L) { received.await() }
        assertEquals(listOf("chat.reasoning_effort.changed", "chat.reasoning_effort.changed"), emitted.map { it.name })
        assertEquals(JsonPrimitive("MEDIUM"), emitted[0].payload["previousEffort"])
        assertEquals(JsonPrimitive("HIGH"), emitted[0].payload["effort"])
        assertEquals(null, emitted[0].external)
        assertEquals(JsonPrimitive("HIGH"), emitted[1].payload["previousEffort"])
        assertEquals(JsonPrimitive("LOW"), emitted[1].payload["effort"])
        assertEquals("demo.source", emitted[1].external?.pluginId)
    }

    @Test
    fun deletionEditAndRewindEventsCarryOnlyMetadata() = runTest {
        val received = async(start = CoroutineStart.UNDISPATCHED) { events.changes.take(4).toList() }

        events.sessionDeleted("s1", "/a", null)
        events.sessionRewound("s1", "m1", "both", "/a", null)
        events.messageEdited("s1", "m2", null, "/a", null)
        events.messagesDeleted("s1", listOf("m1", "m2"), "/a", null)

        val emitted = withTimeout(5_000L) { received.await() }
        assertEquals(
            listOf("chat.session.deleted", "chat.session.rewound", "chat.message.edited", "chat.messages.deleted"),
            emitted.map { it.name }
        )
        assertEquals(setOf("sessionId"), emitted[0].payload.keys)
        assertTrue(emitted[0].sessionGone)
        assertEquals("/a", emitted[0].workspacePath)
        assertEquals(JsonPrimitive("m1"), emitted[1].payload["messageId"])
        assertEquals(JsonPrimitive("both"), emitted[1].payload["option"])
        assertEquals(setOf("sessionId", "messageId"), emitted[2].payload.keys)
        assertEquals(
            JsonArray(listOf(JsonPrimitive("m1"), JsonPrimitive("m2"))),
            emitted[3].payload["messageIds"]
        )
    }

    @Test
    fun externalEditCarriesSourceAndContentButLocalDoesNot() = runTest {
        val external = ExternalSessionObservation("demo.source", "demo.source:codex")
        val received = async(start = CoroutineStart.UNDISPATCHED) { events.changes.take(2).toList() }
        events.messageEdited("external-1", "m1", "新内容", "/b", external)
        events.messageEdited("s-a", "m2", null, "/b", null)

        val emitted = withTimeout(5_000L) { received.await() }
        assertEquals("新内容", emitted[0].payload["content"]?.jsonPrimitive?.content)
        assertEquals(external, emitted[0].external)
        assertEquals(null, emitted[1].payload["content"])
        assertEquals(null, emitted[1].external)
    }

    @Test
    fun approvalChanged_carriesKindAndStatus() = runTest {
        val deferred = async(start = CoroutineStart.UNDISPATCHED) { events.changes.first() }
        yield()
        events.approvalChanged("s-a", "req-1", "plan", "cancelled")

        val event = deferred.await()
        assertEquals("chat.approval.changed", event.name)
        assertEquals("\"req-1\"", event.payload["requestId"].toString())
        assertEquals("\"plan\"", event.payload["kind"].toString())
        assertEquals("\"cancelled\"", event.payload["status"].toString())
    }
}
