package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergePreservesPersistedOrderTest {
    @Test
    fun scenario() {
        val replay = emptyList<com.aiverse.feature.agent.presentation.AgentUIMessage>()
        val persisted = listOf(testUiMessage(id="p1"), testUiMessage(id="p2"))
        assertEquals(listOf("p1","p2"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
