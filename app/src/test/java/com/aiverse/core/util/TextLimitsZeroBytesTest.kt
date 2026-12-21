package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
class TextLimitsZeroBytesTest {
    @Test fun zeroIsEmpty() { assertEquals("", "abc".truncateToUtf8Bytes(0)) }
}
