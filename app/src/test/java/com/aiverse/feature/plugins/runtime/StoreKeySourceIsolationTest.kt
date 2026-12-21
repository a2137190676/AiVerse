package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.presentation.MessageRole
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreKeySourceIsolationTest {
    @Test
    fun scenario() = runBlocking {
        val dir = newStoreDirectory()
        assertEquals(false, PluginSessionWorkflowMessageStore(newStoreDirectory()).keyOf("src1", "sid") == PluginSessionWorkflowMessageStore(newStoreDirectory()).keyOf("src2", "sid"))
    }
}
