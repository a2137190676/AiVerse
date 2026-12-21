package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeDedupsSameIdTest {
    @Test
    fun scenario() {
        val replay = listOf(testUiMessage(id="same", content="a"))
        val persisted = listOf(testUiMessage(id="same", content="b"))
        assertEquals(listOf("same"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
