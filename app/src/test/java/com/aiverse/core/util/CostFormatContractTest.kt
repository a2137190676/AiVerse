package com.aiverse.core.util

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CostFormatContractTest {
    private val old = Locale.getDefault()
    private fun withLocale(locale: Locale, block: () -> Unit) {
        Locale.setDefault(locale)
        try { block() } finally { Locale.setDefault(old) }
    }

    @Test fun zeroAndNegativeCostsAreZero() {
        assertEquals("$0.00", formatCostUsd(0.0))
        assertEquals("$0.00", formatCostUsd(-0.0))
        assertEquals("$0.00", formatCostUsd(-1.5))
    }

    @Test fun tinyPositiveCostsAreFolded() {
        assertEquals("<$0.0001", formatCostUsd(0.00001))
        assertEquals("<$0.0001", formatCostUsd(0.00009999))
    }

    @Test fun smallCostsUseFourDecimals() = withLocale(Locale.US) {
        assertEquals("$0.0001", formatCostUsd(0.0001))
        assertEquals("$0.0012", formatCostUsd(0.00123))
        assertEquals("$0.0099", formatCostUsd(0.0099))
    }

    @Test fun normalCostsUseTwoDecimals() = withLocale(Locale.US) {
        assertEquals("$0.01", formatCostUsd(0.01))
        assertEquals("$1.23", formatCostUsd(1.234))
        assertEquals("$1234.57", formatCostUsd(1234.567))
    }

    @Test fun boundaryBetweenTinyAndFourDecimals() = withLocale(Locale.US) {
        assertEquals("<$0.0001", formatCostUsd(0.000099999))
        assertEquals("$0.0001", formatCostUsd(0.0001))
        assertTrue(formatCostUsd(Double.MAX_VALUE).startsWith("$"))
    }
}
