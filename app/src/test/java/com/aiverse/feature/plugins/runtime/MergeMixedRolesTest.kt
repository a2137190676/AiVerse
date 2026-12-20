package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeMixedRolesTest {
    @Test
    fun scenario() {
        val replay = listOf(testUiMessage(id="a", role=MessageRole.ASSISTANT, content="x"))
        val persisted = listOf(testUiMessage(id="t", role=MessageRole.TOOL, content="x"))
        assertEquals(listOf("a","t"), mergePersistedWorkflowMessages(replay, persisted).map { it.id })
    }
}
