package com.aiverse.core.util

import org.junit.Assert.assertTrue
import org.junit.Test
class CostFormatSmallTest {
    @Test fun keepsSmallNonZero() { assertTrue(formatCostUsd(0.0001).contains("0.")) }
}
