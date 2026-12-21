package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreReasoningRoundTripTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("src", "sid", testUiMessage(id = "r", reasoning = "think"))
        assertEquals("think", PluginSessionWorkflowMessageStore(dir).load("src", "sid").single().reasoning)
    }
}
