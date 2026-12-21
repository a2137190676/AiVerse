package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeDoesNotMutateInputsTest {
    @Test
    fun scenario() {
        val replay = listOf(testUiMessage(id="r", content="x"))
        val persisted = listOf(testUiMessage(id="p", content="y"))
        val replayCopy = replay.toList(); val persistedCopy = persisted.toList()
        mergePersistedWorkflowMessages(replay, persisted)
        assertEquals(replayCopy, replay); assertEquals(persistedCopy, persisted)
    }
}
