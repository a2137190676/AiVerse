package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreOverwriteKeepsOtherMessagesTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("src", "sid", testUiMessage(id = "a"))
        store.upsert("src", "sid", testUiMessage(id = "b"))
        store.upsert("src", "sid", testUiMessage(id = "a", content = "updated"))
        assertEquals(listOf("a", "b"), store.load("src", "sid").map { it.id })
    }
}
