package com.aiverse.core.util

import org.junit.Assert.assertTrue
import org.junit.Test
class CostFormatLargeTest {
    @Test fun formatsLarge() { assertTrue(formatCostUsd(12.5).startsWith("$")) }
}
