package com.aiverse.feature.agent.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class InstalledAppContractTest {
    private fun app() = InstalledApp("com.example", "Example", 1024L, false, "/data/app", emptyList())

    @Test fun storesPackageMetadata() {
        val a = app()
        assertEquals("com.example", a.packageName)
        assertEquals("Example", a.label)
        assertEquals(1024L, a.sizeBytes)
        assertFalse(a.hasSplits)
        assertEquals("/data/app", a.sourceDir)
        assertEquals(app(), a.copy())
        assertEquals(a.hashCode(), a.copy().hashCode())
    }

    @Test fun splitFieldsAreIndependent() {
        val a = app().copy(hasSplits = true, splitSourceDirs = listOf("/a", "/b"))
        assertEquals(true, a.hasSplits)
        assertEquals(listOf("/a", "/b"), a.splitSourceDirs)
        val noSource = app().copy(sourceDir = null)
        assertNull(noSource.sourceDir)
        assertEquals(a, a.copy())
    }
}
