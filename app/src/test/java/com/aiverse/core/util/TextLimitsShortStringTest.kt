package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
class TextLimitsShortStringTest {
    @Test fun keepsShort() { assertEquals("hi", "hi".truncateToUtf8Bytes(10)) }
}
