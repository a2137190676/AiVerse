package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginInstallOriginContractTest {
    @Test fun defaultsToLocalKind() {
        val o = PluginInstallOrigin()
        assertEquals("local", o.kind)
        assertEquals(PluginInstallOrigin.KIND_LOCAL, o.kind)
        assertNull(o.sourceId)
        assertNull(o.repository)
        assertFalse(o.official)
    }

    @Test fun constantsAreDistinct() {
        assertEquals("index", PluginInstallOrigin.KIND_INDEX)
        assertEquals("memory-toggle", PluginInstallOrigin.KIND_MEMORY)
        assertEquals(3, setOf(PluginInstallOrigin.KIND_LOCAL, PluginInstallOrigin.KIND_INDEX, PluginInstallOrigin.KIND_MEMORY).size)
    }

    @Test fun indexOriginKeepsSourceAndRepository() {
        val o = PluginInstallOrigin(
            kind = PluginInstallOrigin.KIND_INDEX, sourceId = "main", sourceName = "Official",
            indexUrl = "https://example/index.json", repository = "https://github.com/a/b", official = true
        )
        assertEquals("main", o.sourceId)
        assertEquals("Official", o.sourceName)
        assertEquals("https://example/index.json", o.indexUrl)
        assertEquals("https://github.com/a/b", o.repository)
        assertTrue(o.official)
        assertEquals(o, o.copy())
        assertEquals(o.hashCode(), o.copy().hashCode())
        assertFalse(o == o.copy(official = false))
    }
}
