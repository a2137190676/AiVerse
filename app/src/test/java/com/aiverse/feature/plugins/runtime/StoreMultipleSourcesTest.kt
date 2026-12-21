package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreMultipleSourcesTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("s1", "sid", testUiMessage(id = "one"))
        store.upsert("s2", "sid", testUiMessage(id = "two"))
        assertEquals("one", store.load("s1", "sid").single().id)
        assertEquals("two", store.load("s2", "sid").single().id)
    }
}
