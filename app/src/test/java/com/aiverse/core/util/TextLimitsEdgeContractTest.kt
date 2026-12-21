package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextLimitsEdgeContractTest {
    @Test fun limitZeroAlwaysEmpty() { assertEquals("", "x".truncateToUtf8Bytes(0)) }
    @Test fun limitMinusOneAlwaysEmpty() { assertEquals("", "x".truncateToUtf8Bytes(-1)) }
    @Test fun limitMinIntAlwaysEmpty() { assertEquals("", "中".truncateToUtf8Bytes(Int.MIN_VALUE)) }
    @Test fun maxIntKeepsWholeString() { val s = "abc中文😀"; assertEquals(s, s.truncateToUtf8Bytes(Int.MAX_VALUE)) }
    @Test fun emptyStringAlwaysEmpty() { assertEquals("", "".truncateToUtf8Bytes(3)) }
    @Test fun oneByteKeepsAsciiOnly() { assertEquals("a", "a中".truncateToUtf8Bytes(1)) }
    @Test fun twoBytesKeepsTwoAscii() { assertEquals("ab", "ab中".truncateToUtf8Bytes(2)) }
    @Test fun threeBytesKeepsChineseNotAsciiPlusPartial() { assertEquals("中", "中a".truncateToUtf8Bytes(3)) }
    @Test fun threeBytesDropsLeadingAsciiPlusPartialChinese() { assertEquals("a", "a中".truncateToUtf8Bytes(3)) }
    @Test fun fourBytesKeepsAsciiAndChinese() { assertEquals("a中", "a中b".truncateToUtf8Bytes(4)) }
    @Test fun fiveBytesKeepsAsciiAndChinese() { assertEquals("a中b", "a中b".truncateToUtf8Bytes(5)) }
    @Test fun sixBytesKeepsEmojiAlone() { assertEquals("😀", "😀x".truncateToUtf8Bytes(6)) }
    @Test fun fiveBytesDropsEmoji() { assertEquals("", "😀x".truncateToUtf8Bytes(5)) }
    @Test fun sevenBytesKeepsAsciiAndEmoji() { assertEquals("a😀", "a😀x".truncateToUtf8Bytes(7)) }
    @Test fun sixBytesKeepsAsciiDropsEmoji() { assertEquals("a", "a😀x".truncateToUtf8Bytes(6)) }
    @Test fun latinEAcuteNeedsTwoBytes() { assertEquals("", "é".truncateToUtf8Bytes(1)) }
    @Test fun latinEAcuteFitsTwoBytes() { assertEquals("é", "é".truncateToUtf8Bytes(2)) }
    @Test fun latinEAcutePlusAsciiFitsThreeBytes() { assertEquals("éa", "éab".truncateToUtf8Bytes(3)) }
    @Test fun loneLowSurrogateIsThreeBytes() { assertEquals("", "\uDE00".truncateToUtf8Bytes(2)) }
    @Test fun loneLowSurrogateFitsThreeBytes() { assertEquals("\uDE00", "\uDE00".truncateToUtf8Bytes(3)) }
    @Test fun highSurrogateFollowedByNonLowCountsSeparately() { assertEquals("\uD83D", "\uD83Da".truncateToUtf8Bytes(3)) }
    @Test fun newlineAndSpaceAreAscii() { assertEquals(" \n", " \n中".truncateToUtf8Bytes(2)) }
}
