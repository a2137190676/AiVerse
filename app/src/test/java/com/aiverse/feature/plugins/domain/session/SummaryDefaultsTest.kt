package com.aiverse.feature.plugins.domain.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryDefaultsTest {
    @Test
    fun scenario() {
        val s = testPluginSessionSummary()
        assertNull(s.workflowId)
        assertNull(s.mode)
        assertTrue(s.capabilities.isEmpty())
    }
}
