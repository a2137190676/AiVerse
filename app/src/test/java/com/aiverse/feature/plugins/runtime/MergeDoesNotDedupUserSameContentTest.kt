package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeDoesNotDedupUserSameContentTest {
    @Test
    fun scenario() {
        val replay = listOf(testUiMessage(id="r", role=MessageRole.USER, content="same"))
        val persisted = listOf(testUiMessage(id="p", role=MessageRole.USER, content="same"))
        assertEquals(listOf("r","p"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
