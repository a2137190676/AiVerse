package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreDeleteOnlyTargetSessionTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("src", "s1", testUiMessage(id = "keep"))
        store.upsert("src", "s2", testUiMessage(id = "drop"))
        store.delete("src", "s2")
        assertEquals(listOf("keep"), store.load("src", "s1").map { it.id })
        assertTrue(store.load("src", "s2").isEmpty())
    }
}
