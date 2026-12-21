package com.aiverse.feature.agent.presentation.component

import org.junit.Assert.assertEquals
import org.junit.Test
class TextBudgetCacheHitTest {
    @Test fun returnsStoredValue() { val c = TextBudgetCache<String, String>(2, 10) { _, v -> v.length.toLong() }; c.put("a", "1"); assertEquals("1", c["a"]) }
}
