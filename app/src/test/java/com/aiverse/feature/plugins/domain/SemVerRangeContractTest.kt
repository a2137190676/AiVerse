package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerRangeContractTest {
    private fun v(s: String) = SemVer.parse(s)!!
    private fun match(range: String, version: String) = SemVerRange.parse(range)!!.matches(v(version))

    @Test fun parseAcceptBasicAndPrereleaseAndBuildMetadata() {
        assertEquals(SemVer(1, 2, 3), SemVer.parse("1.2.3"))
        assertEquals(SemVer(1, 2, 3), SemVer.parse("  1.2.3  "))
        assertEquals(SemVer(1, 2, 3, listOf("alpha")), SemVer.parse("1.2.3-alpha"))
        assertEquals(SemVer(1, 2, 3, listOf("alpha", "1")), SemVer.parse("1.2.3-alpha.1"))
        assertEquals(SemVer(1, 2, 3), SemVer.parse("1.2.3+build.5"))
        assertEquals(SemVer(1, 2, 3, listOf("rc", "1")), SemVer.parse("1.2.3-rc.1+sha.abc"))
        assertEquals(SemVer(0, 0, 0), SemVer.parse("0.0.0"))
        assertEquals("1.2.3-rc.1", SemVer.parse("1.2.3-rc.1+meta")!!.toString())
        assertEquals("1.2.3", SemVer(1, 2, 3).toString())
    }

    @Test fun parseRejectsMalformedVersions() {
        listOf("", " ", "1", "1.2", "1.2.3.4", "v1.2.3", "01.2.3", "1.02.3", "1.2.03", "-1.2.3",
            "1.2.3-", "1.2.3+", "1.2.3-01", "1.2.3-a..b", "1.2.3-alpha_1", "1.2.3-前", "a.b.c",
            "99999999999999999999.0.0", "1.2.3+a..b").forEach { assertNull(it, SemVer.parse(it)) }
        assertNotNull(SemVer.parse("1.2.3-0"))
        assertNotNull(SemVer.parse("1.2.3-0a"))
        assertNotNull(SemVer.parse("1.2.3-00a"))
    }

    @Test fun compareMajorMinorPatchInOrder() {
        assertTrue(v("2.0.0") > v("1.99.99"))
        assertTrue(v("1.2.0") > v("1.1.99"))
        assertTrue(v("1.2.3") > v("1.2.2"))
        assertEquals(0, v("1.2.3").compareTo(v("1.2.3+other")))
        assertTrue(v("10.0.0") > v("9.999.999"))
    }

    @Test fun prereleaseLowerThanRelease() {
        assertTrue(v("1.0.0-alpha") < v("1.0.0"))
        assertTrue(v("1.0.0") > v("1.0.0-zzz"))
        assertTrue(v("1.0.0-alpha") < v("1.0.0-beta"))
        assertTrue(v("1.0.0-alpha.1") < v("1.0.0-alpha.2"))
        assertTrue(v("1.0.0-alpha.1") < v("1.0.0-alpha.10"))
        assertTrue(v("1.0.0-1") < v("1.0.0-alpha"))
        assertTrue(v("1.0.0-alpha") < v("1.0.0-alpha.1"))
        assertTrue(v("1.0.0-alpha.1") > v("1.0.0-1"))
    }

    @Test fun rangeParsingRejectsEmptyAndUnsupported() {
        assertNull(SemVerRange.parse(""))
        assertNull(SemVerRange.parse("   "))
        assertNull(SemVerRange.parse("1.x"))
        assertNull(SemVerRange.parse("*"))
        assertNull(SemVerRange.parse("^1.2"))
        assertNull(SemVerRange.parse("1.0.0 || 2.0.0"))
        assertNull(SemVerRange.parse(">=1.0.0 <"))
        assertNull(SemVerRange.parse(">= 1.0.0"))
        assertNull(SemVerRange.parse("^"))
        assertNull(SemVerRange.parse("~"))
    }

    @Test fun caretAllowsCompatibleMinorAndPatch() {
        assertTrue(match("^1.2.3", "1.2.3"))
        assertTrue(match("^1.2.3", "1.2.9"))
        assertTrue(match("^1.2.3", "1.9.0"))
        assertFalse(match("^1.2.3", "1.2.2"))
        assertFalse(match("^1.2.3", "2.0.0"))
        assertTrue(match("^0.2.3", "0.2.3"))
        assertTrue(match("^0.2.3", "0.2.9"))
        assertFalse(match("^0.2.3", "0.3.0"))
        assertTrue(match("^0.0.3", "0.0.3"))
        assertFalse(match("^0.0.3", "0.0.4"))
    }

    @Test fun tildeAllowsOnlyPatchWithinMinor() {
        assertTrue(match("~1.2.3", "1.2.3"))
        assertTrue(match("~1.2.3", "1.2.99"))
        assertFalse(match("~1.2.3", "1.2.2"))
        assertFalse(match("~1.2.3", "1.3.0"))
        assertFalse(match("~1.2.3", "2.0.0"))
        assertTrue(match("~0.0.3", "0.0.3"))
        assertFalse(match("~0.0.3", "0.0.4"))
    }

    @Test fun comparisonOperatorsBehaveAtBoundary() {
        assertTrue(match(">=1.2.3", "1.2.3"))
        assertFalse(match(">=1.2.3", "1.2.2"))
        assertTrue(match(">1.2.3", "1.2.4"))
        assertFalse(match(">1.2.3", "1.2.3"))
        assertTrue(match("<=1.2.3", "1.2.3"))
        assertFalse(match("<=1.2.3", "1.2.4"))
        assertTrue(match("<1.2.3", "1.2.2"))
        assertFalse(match("<1.2.3", "1.2.3"))
        assertTrue(match("=1.2.3", "1.2.3"))
        assertFalse(match("=1.2.3", "1.2.4"))
        assertTrue(match("1.2.3", "1.2.3"))
        assertFalse(match("1.2.3", "1.2.4"))
    }

    @Test fun multipleBoundsIntersect() {
        assertTrue(match(">=1.0.0 <2.0.0", "1.5.0"))
        assertFalse(match(">=1.0.0 <2.0.0", "2.0.0"))
        assertFalse(match(">=1.0.0 <2.0.0", "0.9.9"))
        assertTrue(match(">1.0.0 <=1.0.1", "1.0.1"))
        assertFalse(match(">1.0.0 <=1.0.1", "1.0.0"))
        assertFalse(match(">=2.0.0 <=1.0.0", "1.5.0"))
    }

    @Test fun rangeHandlesPrereleaseWithFullOrdering() {
        assertTrue(match(">=1.0.0-alpha", "1.0.0-alpha"))
        assertTrue(match(">=1.0.0-alpha", "1.0.0"))
        assertFalse(match(">=1.0.0", "1.0.0-alpha"))
        assertTrue(match("^1.0.0-alpha", "1.0.0-beta"))
        assertFalse(match("^1.0.0-alpha", "1.0.0-alpha.1"))
    }

    @Test fun rangeToleratesInnerWhitespaceAroundTokens() {
        assertTrue(match("  >=1.0.0    <2.0.0  ", "1.2.0"))
        assertNotNull(SemVerRange.parse("^1.2.3"))
        assertNotNull(SemVerRange.parse("~0.1.0 >=0.1.0 <=0.1.9"))
    }
}
