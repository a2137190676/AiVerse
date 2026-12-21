package com.aiverse.feature.agent.domain.session

import android.content.Context
import com.aiverse.feature.agent.data.local.dao.AgentMessageDao
import com.aiverse.feature.agent.data.local.dao.ChatSessionDao
import com.aiverse.feature.agent.data.local.entity.ChatSessionEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionUseCaseDeleteEventsTest {

    private fun session(id: String, parentId: String? = null, path: String = "/ws") = ChatSessionEntity(
        id = id,
        title = "t",
        createdAt = 0L,
        updatedAt = 0L,
        workspacePath = path,
        parentId = parentId
    )

    @Test
    fun deleteSessionNotifiesRootAndCascadedChildren() = runTest {
        val chatDao = mockk<ChatSessionDao>(relaxed = true)
        val messageDao = mockk<AgentMessageDao>(relaxed = true)
        val events = mockk<ChatObservationEvents>(relaxed = true)
        coEvery { chatDao.getById("root") } returns session("root")
        coEvery { chatDao.getSubSessionsByParentOnce("root") } returns listOf(session("child", "root"))
        val useCase = SessionUseCase(chatDao, messageDao, mockk<Context>(relaxed = true), events)

        val deleted = useCase.deleteSession("root")

        assertEquals(listOf("root", "child"), deleted)
        coVerify(exactly = 1) { messageDao.deleteBySession("root") }
        coVerify(exactly = 1) { messageDao.deleteBySession("child") }
        coVerify(exactly = 1) { events.sessionDeleted("root", "/ws", null) }
        coVerify(exactly = 1) { events.sessionDeleted("child", "/ws", null) }
    }

    @Test
    fun deleteSessionMissingRootStillNotifiesChildren() = runTest {
        val chatDao = mockk<ChatSessionDao>(relaxed = true)
        val messageDao = mockk<AgentMessageDao>(relaxed = true)
        val events = mockk<ChatObservationEvents>(relaxed = true)
        coEvery { chatDao.getById("root") } returns null
        coEvery { chatDao.getSubSessionsByParentOnce("root") } returns listOf(session("child", "root"))
        val useCase = SessionUseCase(chatDao, messageDao, mockk<Context>(relaxed = true), events)

        useCase.deleteSession("root")

        coVerify(exactly = 0) { events.sessionDeleted("root", any(), any()) }
        coVerify(exactly = 1) { events.sessionDeleted("child", "/ws", null) }
    }
}
