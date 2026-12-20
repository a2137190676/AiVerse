package com.aiverse.feature.plugins.runtime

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
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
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
}
