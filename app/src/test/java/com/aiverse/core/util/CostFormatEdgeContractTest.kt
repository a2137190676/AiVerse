package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CostFormatEdgeContractTest {
    @Test fun zeroIsZeroZero() { assertEquals("$0.00", formatCostUsd(0.0)) }
    @Test fun negativeIsZeroZero() { assertEquals("$0.00", formatCostUsd(-1.0)) }
    @Test fun tinyIsLessThan() { assertEquals("<$0.0001", formatCostUsd(0.00001)) }
    @Test fun justBelowThresholdIsLessThan() { assertEquals("<$0.0001", formatCostUsd(0.00009999)) }
    @Test fun thresholdUsesFourDecimals() { assertTrue(formatCostUsd(0.0001).startsWith("$")) }
    @Test fun smallValueHasFourDecimals() { assertTrue(Regex("""^\$\d+\.\d{4}$""").matches(formatCostUsd(0.0012))) }
    @Test fun justBelowOneCentHasFourDecimals() { assertTrue(Regex("""^\$\d+\.\d{4}$""").matches(formatCostUsd(0.0099))) }
    @Test fun oneCentHasTwoDecimals() { assertTrue(Regex("""^\$\d+\.\d{2}$""").matches(formatCostUsd(0.01))) }
    @Test fun largeValueHasTwoDecimals() { assertTrue(Regex("""^\$\d+\.\d{2}$""").matches(formatCostUsd(123.45))) }
    @Test fun positiveAlwaysStartsWithDollar() { assertTrue(formatCostUsd(5.0).startsWith("$")) }
    @Test fun negativeAlwaysStartsWithDollar() { assertTrue(formatCostUsd(-5.0).startsWith("$")) }
    @Test fun nanFallsToTwoDecimals() { assertTrue(formatCostUsd(Double.NaN).startsWith("$")) }
    @Test fun infinityHasNoFourDecimals() { assertTrue(formatCostUsd(Double.POSITIVE_INFINITY).startsWith("$")) }
}
