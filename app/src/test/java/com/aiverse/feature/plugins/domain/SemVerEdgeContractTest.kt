package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerEdgeContractTest {
    @Test fun majorOnlyFails() { assertNull(SemVer.parse("1")) }
    @Test fun minorOnlyFails() { assertNull(SemVer.parse("1.2")) }
    @Test fun leadingZeroMajorFails() { assertNull(SemVer.parse("01.0.0")) }
    @Test fun leadingZeroMinorFails() { assertNull(SemVer.parse("1.01.0")) }
    @Test fun leadingZeroPatchFails() { assertNull(SemVer.parse("1.0.01")) }
    @Test fun prereleaseLeadingZeroNumericFails() { assertNull(SemVer.parse("1.0.0-01")) }
    @Test fun prereleaseLeadingZeroAlphanumericAllowed() { assertEquals(SemVer(1, 0, 0, listOf("01a")), SemVer.parse("1.0.0-01a")) }
    @Test fun leadingVPrefixFails() { assertNull(SemVer.parse("v1.0.0")) }
    @Test fun prereleasePartsSplitByDot() { assertEquals(listOf("alpha", "beta", "1"), SemVer.parse("1.0.0-alpha.beta.1")!!.preRelease) }
    @Test fun buildMetadataDropped() { assertEquals(emptyList<String>(), SemVer.parse("1.0.0+build.1")!!.preRelease) }
    @Test fun toStringOmitsDroppedBuildMetadata() { assertEquals("1.0.0", SemVer.parse("1.0.0+b")!!.toString()) }
    @Test fun toStringIncludesPrerelease() { assertEquals("1.0.0-a.1", SemVer.parse("1.0.0-a.1+b")!!.toString()) }
    @Test fun patchIncrementIsNewer() { assertTrue(SemVer(1, 0, 1) > SemVer(1, 0, 0)) }
    @Test fun minorIncrementIsNewer() { assertTrue(SemVer(1, 1, 0) > SemVer(1, 0, 9)) }
    @Test fun majorIncrementIsNewer() { assertTrue(SemVer(2, 0, 0) > SemVer(1, 9, 9)) }
    @Test fun releaseGreaterThanAlpha() { assertTrue(SemVer(1, 0, 0) > SemVer(1, 0, 0, listOf("alpha"))) }
    @Test fun alphaGreaterThanNumericIdentifier() { assertTrue(SemVer(1, 0, 0, listOf("alpha")) > SemVer(1, 0, 0, listOf("1"))) }
    @Test fun numericIdentifiersCompareByValue() { assertTrue(SemVer(1, 0, 0, listOf("10")) > SemVer(1, 0, 0, listOf("2"))) }
    @Test fun longerPrereleaseWinsOnPrefix() { assertTrue(SemVer(1, 0, 0, listOf("a", "1")) > SemVer(1, 0, 0, listOf("a"))) }
    @Test fun caretZeroZeroOneRejectsNextPatch() { assertFalse(SemVerRange.parse("^0.0.1")!!.matches(SemVer(0, 0, 2))) }
    @Test fun tildeBoundsIncludeLowerExcludeUpper() { val r = SemVerRange.parse("~1.2.3")!!; assertTrue(r.matches(SemVer(1, 2, 3))); assertFalse(r.matches(SemVer(1, 3, 0))) }
    @Test fun emptyRangeRejected() { assertNull(SemVerRange.parse("")) }
    @Test fun unsupportedRangeRejected() { assertNull(SemVerRange.parse("1.x")) }
    @Test fun comparatorSortsAscending() { val list = listOf(SemVer(2,0,0), SemVer(1,0,0), SemVer(1,0,1)); assertEquals(listOf(SemVer(1,0,0), SemVer(1,0,1), SemVer(2,0,0)), list.sorted()) }
}
