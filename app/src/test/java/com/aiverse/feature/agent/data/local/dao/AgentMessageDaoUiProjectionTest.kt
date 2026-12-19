package com.aiverse.feature.agent.data.local.dao

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aiverse.feature.agent.data.local.database.AgentDatabase
import com.aiverse.feature.agent.data.local.entity.AgentMessageEntity
import com.aiverse.feature.agent.presentation.MessageRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 聊天页分页查询的列投影：只读 UI 需要的列，跳过回放专用大字段。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE, application = Application::class)
class AgentMessageDaoUiProjectionTest {

    private lateinit var db: AgentDatabase
    private lateinit var dao: AgentMessageDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AgentDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = db.agentMessageDao()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun pagedQuery_mapsUiColumnsWithoutReplayOnlyFields() = runTest {
        dao.insert(
            AgentMessageEntity(
                id = "a1", sessionId = "s", role = "ASSISTANT", content = "reply", timestamp = 1,
                reasoning = "thinking",
                toolCallsJson = """[{"id":"c1","name":"bash","arguments":"{\"command\":\"ls\"}"}]""",
                signature = "sig",
                thinkingBlocksJson = """[{"type":"thinking","thinking":"..."}]""",
                ttfbMillis = 120,
                generationMillis = 800
            )
        )
        dao.insert(
            AgentMessageEntity(
                id = "t1", sessionId = "s", role = "TOOL", content = "out", timestamp = 2,
                toolCallId = "c1", toolName = "bash", toolArgs = """{"command":"ls"}""", isError = true
            )
        )

        val rows = dao.getMessagesBySessionPaged("s", 30).first()

        assertEquals(listOf("a1", "t1"), rows.map { it.id })
        assertEquals("thinking", rows[0].reasoning)
        assertEquals(120, rows[0].ttfbMillis)
        assertEquals(800, rows[0].generationMillis)
        assertEquals("bash", rows[1].toolName)
        assertEquals("""{"command":"ls"}""", rows[1].toolArgs)
        assertEquals(true, rows[1].isError)
        assertEquals(MessageRole.TOOL, rows[1].toUIMessage().role)
        assertEquals(true, rows[1].toUIMessage().isError)
        assertTrue(dao.getMessagesBySessionPaged("other", 30).first().isEmpty())
    }
}