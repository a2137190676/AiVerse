package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeDedupsAssistantSameContentTest {
    @Test
    fun scenario() {
        val replay = listOf(testUiMessage(id="r", role=MessageRole.ASSISTANT, content="same"))
        val persisted = listOf(testUiMessage(id="p", role=MessageRole.ASSISTANT, content="same"))
        assertEquals(listOf("r"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
