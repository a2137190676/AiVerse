package com.aiverse.feature.plugins.domain.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PluginSessionAttachmentContractTest {
    @Test fun storesAttachmentIdentityAndSize() {
        val a = PluginSessionAttachment("a.png", "image/png", 123L, "/w/a.png")
        assertEquals("a.png", a.name)
        assertEquals("image/png", a.mimeType)
        assertEquals(123L, a.sizeBytes)
        assertEquals("/w/a.png", a.path)
    }

    @Test fun copyAndEqualityFollowDataClassContract() {
        val a = PluginSessionAttachment("a", "text/plain", 1, "/a")
        assertEquals(a, a.copy())
        assertEquals(a.hashCode(), a.copy().hashCode())
        assertNotEquals(a, a.copy(sizeBytes = 2))
        assertNotEquals(a, a.copy(path = "/b"))
    }
}
