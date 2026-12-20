package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreSpecialCharactersRoundTripTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        val store = PluginSessionWorkflowMessageStore(dir)
        store.upsert("src", "sid", testUiMessage(content = "中文\n\"quoted\" <>&"))
        assertEquals("中文\n\"quoted\" <>&", PluginSessionWorkflowMessageStore(dir).load("src", "sid").single().content)
    }
}
