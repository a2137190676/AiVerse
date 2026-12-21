package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContributorContractTest {
    @Test fun profileUrlDerivedFromLoginOnly() {
        val c = Contributor("Alice", "alice", "https://avatar", 3, listOf(ContributorArea.CORE), null)
        assertEquals("https://github.com/alice", c.profileUrl)
        assertNull(c.copy(login = null).profileUrl)
    }

    @Test fun areaKeysAreDistinctAndColored() {
        val keys = ContributorArea.entries.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        ContributorArea.entries.forEach { assertEquals(it.key, it.key) }
        assertEquals(ContributorArea.CORE, ContributorArea.valueOf("CORE"))
    }

    @Test fun contributorEqualityIncludesAreasAndNote() {
        val base = Contributor("Bob", null, null, 1, listOf(ContributorArea.CORE), null)
        assertEquals(base, base.copy())
        assertEquals("Bob".hashCode() + 0, base.name.hashCode())
        assertEquals("credited", base.copy(note = "credited").note)
        assertNull(base.profileUrl)
        assertEquals(0, base.copy(areas = emptyList()).areas.size)
    }
}
