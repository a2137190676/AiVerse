package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CostFormatNegativeTest {
    @Test fun negativeTreatedAsZero() { assertEquals("$0.00", formatCostUsd(-1.0)) }
}
