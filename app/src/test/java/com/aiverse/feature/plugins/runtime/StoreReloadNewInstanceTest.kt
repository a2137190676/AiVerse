package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreReloadNewInstanceTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        PluginSessionWorkflowMessageStore(dir).upsert("src", "sid", testUiMessage(id = "persisted"))
        assertEquals("persisted", PluginSessionWorkflowMessageStore(dir).load("src", "sid").single().id)
    }
}
