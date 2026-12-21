package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextLimitsEmojiTest {
    @Test
    fun doesNotSplitSurrogatePair() {
        assertEquals("", "😀".truncateToUtf8Bytes(5))
        assertEquals("😀", "😀".truncateToUtf8Bytes(6))
    }
}
