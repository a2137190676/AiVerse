package com.aiverse.feature.plugins.domain.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryOptionalFieldsTest {
    @Test
    fun scenario() {
        val s = testPluginSessionSummary().copy(providerId = "p", model = "m")
        assertEquals("p", s.providerId)
        assertEquals("m", s.model)
    }
}
