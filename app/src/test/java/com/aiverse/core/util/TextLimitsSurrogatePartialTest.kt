package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextLimitsSurrogatePartialTest {
    @Test fun dropsTrailingEmojiWhenOnlyFiveBytesLeft() {
        assertEquals("abc", "abc😀".truncateToUtf8Bytes(8))
    }
}
