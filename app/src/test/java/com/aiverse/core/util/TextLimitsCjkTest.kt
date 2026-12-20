package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
class TextLimitsCjkTest {
    @Test fun truncatesUtf8Boundary() { assertEquals("中", "中文".truncateToUtf8Bytes(3)) }
}
