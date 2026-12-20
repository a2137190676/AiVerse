package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
class TextLimitsAsciiTest {
    @Test fun truncatesAscii() { assertEquals("abc", "abcdef".truncateToUtf8Bytes(3)) }
}
