package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertTrue
import org.junit.Test
class StreamBudgetOverflowTest {
    @Test fun rejectsOverflow() {
        val error = runCatching { StreamBudget(2).apply { add("abc") } }.exceptionOrNull()
        assertTrue(error is StreamApiException)
    }
}
