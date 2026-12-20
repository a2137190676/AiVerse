package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeEmptyPersistedReturnsReplayTest {
    @Test
    fun scenario() {
        val replay = listOf(AgentUIMessage(id="a",role=MessageRole.ASSISTANT,content="x",timestamp=1L))
        val persisted = emptyList<com.aiverse.feature.agent.presentation.AgentUIMessage>()
        assertEquals(listOf("a"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
