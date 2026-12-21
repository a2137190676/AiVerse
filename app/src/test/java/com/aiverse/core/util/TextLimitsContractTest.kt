package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class TextLimitsContractTest {
    @Test fun nonPositiveLimitProducesEmptyString() {
        assertEquals("", "abc".truncateToUtf8Bytes(0))
        assertEquals("", "abc".truncateToUtf8Bytes(-1))
        assertEquals("", "".truncateToUtf8Bytes(10))
    }

    @Test fun asciiCountsOneBytePerChar() {
        assertEquals("abc", "abc".truncateToUtf8Bytes(3))
        assertEquals("ab", "abc".truncateToUtf8Bytes(2))
        assertEquals("abc", "abc".truncateToUtf8Bytes(100))
    }

    @Test fun chineseCharactersAreNeverCutMidSequence() {
        assertEquals("中", "中文".truncateToUtf8Bytes(3))
        assertEquals("中", "中文".truncateToUtf8Bytes(5))
        assertEquals("中文", "中文".truncateToUtf8Bytes(6))
        assertEquals("", "中".truncateToUtf8Bytes(2))
    }

    @Test fun twoByteCharactersUseTwoBytes() {
        assertEquals("é", "éx".truncateToUtf8Bytes(2))
        assertEquals("", "éx".truncateToUtf8Bytes(1))
        assertEquals("éx", "éx".truncateToUtf8Bytes(3))
    }

    @Test fun surrogatePairEmojiCountedAsSixBytesAndNotSplit() {
        assertEquals("", "😀".truncateToUtf8Bytes(5))
        assertEquals("😀", "😀".truncateToUtf8Bytes(6))
        assertEquals("a😀", "a😀z".truncateToUtf8Bytes(7))
        assertEquals("a", "a😀z".truncateToUtf8Bytes(6))
    }

    @Test fun illegalLoneSurrogateIsTreatedAsThreeByteChar() {
        val lone = "\uD83D"
        assertEquals("", lone.truncateToUtf8Bytes(2))
        assertEquals(lone, lone.truncateToUtf8Bytes(3))
    }

    @Test fun exactFullFitReturnsSameInstance() {
        val s = "hello世界"
        assertSame(s, s.truncateToUtf8Bytes(11))
        assertEquals("hello世", s.truncateToUtf8Bytes(8))
    }
}
