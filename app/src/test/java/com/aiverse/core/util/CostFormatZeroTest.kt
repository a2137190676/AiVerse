package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
class CostFormatZeroTest {
    @Test fun formatsZero() { assertEquals("$0.00", formatCostUsd(0.0)) }
}
