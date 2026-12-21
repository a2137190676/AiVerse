package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeDoesNotDedupBlankContentTest {
    @Test
    fun scenario() {
        val replay = listOf(testUiMessage(id="r", role=MessageRole.ASSISTANT, content=""))
        val persisted = listOf(testUiMessage(id="p", role=MessageRole.ASSISTANT, content=""))
        assertEquals(listOf("r","p"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
