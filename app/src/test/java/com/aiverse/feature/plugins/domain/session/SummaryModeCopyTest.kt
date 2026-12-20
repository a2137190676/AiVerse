package com.aiverse.feature.plugins.domain.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryModeCopyTest {
    @Test
    fun scenario() {
        val s = testPluginSessionSummary(mode = "BUILD")
        assertEquals("PLAN", s.copy(mode = "PLAN").mode)
    }
}
