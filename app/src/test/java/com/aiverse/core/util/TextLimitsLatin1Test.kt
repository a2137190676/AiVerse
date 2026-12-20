package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextLimitsLatin1Test {
    @Test fun twoByteCharacterFits() { assertEquals("é", "é".truncateToUtf8Bytes(2)) }
}
