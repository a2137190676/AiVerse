package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextLimitsEmojiTruncatedTest {
    @Test fun emojiFollowedByAscii() { assertEquals("😀a", "😀ab".truncateToUtf8Bytes(7)) }
}
