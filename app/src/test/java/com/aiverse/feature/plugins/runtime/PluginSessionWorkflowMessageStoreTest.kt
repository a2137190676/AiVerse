package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSessionWorkflowMessageStoreTest {
    private val dir = Files.createTempDirectory("plugin-workflow-store").toFile()

    @Test
    fun upsertAndReloadPersistAcrossStoreInstancesKeyedBySourceAndSession() = runBlocking {
        val store = PluginSessionWorkflowMessageStore(dir)
        val assistant = AgentUIMessage(
            id = "assistant-1",
            role = MessageRole.ASSISTANT,
            content = "hello",
            timestamp = 100L,
            reasoning = "think"
        )
        val tool = AgentUIMessage(
            id = "workflow-tool-1",
            role = MessageRole.TOOL,
            content = "ok",
            timestamp = 101L,
            toolName = "Bash",
            toolArgs = "{\"cmd\":\"ls\"}"
        )
        store.upsert("demo:remote", "session-1", assistant)
        store.upsert("demo:remote", "session-1", tool)
        store.upsert("demo:remote", "session-2", assistant.copy(id = "other"))

        val reopened = PluginSessionWorkflowMessageStore(dir)
        val loaded = reopened.load("demo:remote", "session-1")
        assertEquals(listOf("assistant-1", "workflow-tool-1"), loaded.map { it.id })
        assertEquals("hello", loaded[0].content)
        assertEquals("think", loaded[0].reasoning)
        assertEquals(MessageRole.TOOL, loaded[1].role)
        assertEquals("Bash", loaded[1].toolName)
        assertEquals(listOf("other"), reopened.load("demo:remote", "session-2").map { it.id })
    }

    @Test
    fun mergeSkipsMessagesAlreadyReplayedByPluginPage() {
        val replay = listOf(
            AgentUIMessage(id = "replay-1", role = MessageRole.ASSISTANT, content = "same"),
            AgentUIMessage(id = "replay-2", role = MessageRole.USER, content = "ask")
        )
        val persisted = listOf(
            AgentUIMessage(id = "replay-1", role = MessageRole.ASSISTANT, content = "same"),
            AgentUIMessage(id = "host-1", role = MessageRole.ASSISTANT, content = "same"),
            AgentUIMessage(id = "host-tool", role = MessageRole.TOOL, content = "result"),
            AgentUIMessage(id = "host-2", role = MessageRole.ASSISTANT, content = "unique")
        )
        val merged = mergePersistedWorkflowMessages(replay, persisted)
        assertEquals(listOf("replay-1", "replay-2", "host-tool", "host-2"), merged.map { it.id })
        assertTrue(merged.none { it.id == "host-1" })
    }
}
