package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreUpsertReplaceTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("src", "sid", testUiMessage(id = "m1", content = "old"))
        store.upsert("src", "sid", testUiMessage(id = "m1", content = "new"))
        val loaded = store.load("src", "sid")
        assertEquals(1, loaded.size)
        assertEquals("new", loaded.single().content)
    }
}
