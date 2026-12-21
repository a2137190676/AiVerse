package com.aiverse.feature.agent.presentation.component

import org.junit.Assert.assertNull
import org.junit.Test
class TextBudgetCacheEvictByCountTest {
    @Test fun evictsOldest() { val c = TextBudgetCache<String, String>(1, 10) { _, v -> v.length.toLong() }; c.put("a", "1"); c.put("b", "2"); assertNull(c["a"]) }
}
