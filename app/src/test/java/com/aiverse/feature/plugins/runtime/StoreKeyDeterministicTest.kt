package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreKeyDeterministicTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        val a = PluginSessionWorkflowMessageStore(dir)
        assertEquals(a.keyOf("src", "sid"), a.keyOf("src", "sid"))
        assertEquals(64, a.keyOf("src", "sid").length)
    }
}
