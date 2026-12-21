package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginUpdateLogicContractTest {
    @Test fun newerPatchMinorMajorAreDetected() {
        assertTrue(PluginUpdateLogic.isNewer("1.0.1", "1.0.0"))
        assertTrue(PluginUpdateLogic.isNewer("1.1.0", "1.0.9"))
        assertTrue(PluginUpdateLogic.isNewer("2.0.0", "1.9.9"))
        assertTrue(PluginUpdateLogic.isNewer("10.0.0", "9.0.0"))
    }

    @Test fun equalOrOlderVersionsAreNotNewer() {
        assertFalse(PluginUpdateLogic.isNewer("1.0.0", "1.0.0"))
        assertFalse(PluginUpdateLogic.isNewer("1.0.0", "1.0.1"))
        assertFalse(PluginUpdateLogic.isNewer("1.9.9", "2.0.0"))
    }

    @Test fun missingOrUnparseableVersionsReturnFalse() {
        assertFalse(PluginUpdateLogic.isNewer(null, "1.0.0"))
        assertFalse(PluginUpdateLogic.isNewer("1.0.0", null))
        assertFalse(PluginUpdateLogic.isNewer(null, null))
        assertFalse(PluginUpdateLogic.isNewer("", "1.0.0"))
        assertFalse(PluginUpdateLogic.isNewer("abc", "1.0.0"))
        assertFalse(PluginUpdateLogic.isNewer("1.0.0", "abc"))
        assertFalse(PluginUpdateLogic.isNewer("v", "1.0.0"))
    }

    @Test fun semverPrereleaseAndPrefixesFollowSemVerOrdering() {
        assertTrue(PluginUpdateLogic.isNewer("1.0.0", "1.0.0-beta"))
        assertFalse(PluginUpdateLogic.isNewer("1.0.0-beta", "1.0.0"))
        assertTrue(PluginUpdateLogic.isNewer("v1.2.0", "1.1.0"))
        assertTrue(PluginUpdateLogic.isNewer("1.2.0", "v1.1.0"))
    }

    @Test fun versionOrZeroFallsBackToZeroTuple() {
        assertEquals(SemVer(0, 0, 0), PluginUpdateLogic.versionOrZero(null))
        assertEquals(SemVer(0, 0, 0), PluginUpdateLogic.versionOrZero("nonsense"))
        assertEquals(SemVer(2, 3, 4), PluginUpdateLogic.versionOrZero("2.3.4"))
        assertEquals(SemVer(1, 2, 0), PluginUpdateLogic.versionOrZero("v1.2"))
        assertEquals(PluginUpdateLogic.versionOrZero("1.0.0"), PluginUpdateLogic.versionOrZero("v1.0.0"))
    }

    @Test fun versionOrZeroResultsAreOrderable() {
        val values = listOf("1.0.0", null, "2.0.0", "bad", "1.10.0").map(PluginUpdateLogic::versionOrZero)
        assertEquals(listOf(0, 0, 1, 1, 2), values.sorted().map { it.major })
        assertTrue(PluginUpdateLogic.versionOrZero("1.10.0") > PluginUpdateLogic.versionOrZero("1.9.9"))
    }
}
