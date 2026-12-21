package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextLimitsNegativeTest {
    @Test fun negativeReturnsEmpty() { assertEquals("", "abc".truncateToUtf8Bytes(-1)) }
}
