package com.aiverse.feature.agent.presentation.component

import org.junit.Assert.assertNull
import org.junit.Test

class TextBudgetCacheMissingTest {
    @Test fun missingReturnsNull() { val c = TextBudgetCache<String, String>(2, 10) { _, v -> v.length.toLong() }; assertNull(c["missing"]) }
}
