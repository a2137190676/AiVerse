package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreKeySessionIsolationTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        assertEquals(false, PluginSessionWorkflowMessageStore(newStoreDirectory()).keyOf("src", "sid1") == PluginSessionWorkflowMessageStore(newStoreDirectory()).keyOf("src", "sid2"))
    }
}
