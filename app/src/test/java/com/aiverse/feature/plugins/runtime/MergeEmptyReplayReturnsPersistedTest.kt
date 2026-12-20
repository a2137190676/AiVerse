package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeEmptyReplayReturnsPersistedTest {
    @Test
    fun scenario() {
        val replay = emptyList<com.aiverse.feature.agent.presentation.AgentUIMessage>()
        val persisted = listOf(testUiMessage(id="p"))
        assertEquals(listOf("p"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
