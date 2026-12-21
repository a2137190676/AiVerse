package com.aiverse.feature.agent.presentation.component

import org.junit.Assert.assertNull
import org.junit.Test
class TextBudgetCacheRejectOversizeTest {
    @Test fun rejectsTooLarge() { val c = TextBudgetCache<String, String>(2, 1) { _, v -> v.length.toLong() }; c.put("a", "123"); assertNull(c["a"]) }
}
