package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CostFormatFoldTest {
    @Test fun foldsTinyCost() { assertEquals("<$0.0001", formatCostUsd(0.00001)) }
}
