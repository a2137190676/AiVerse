package com.aiverse.feature.plugins.domain.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryWorkflowCopyTest {
    @Test
    fun scenario() {
        val s = testPluginSessionSummary()
        assertEquals("demo:flow", s.copy(workflowId = "demo:flow").workflowId)
    }
}
