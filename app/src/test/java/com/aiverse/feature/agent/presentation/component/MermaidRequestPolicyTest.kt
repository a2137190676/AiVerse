package com.aiverse.feature.agent.presentation.component

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MermaidRequestPolicyTest {

    @Test
    fun dataMainDocumentIsNotBlocked() {
        assertFalse(isMermaidRequestBlocked("data", null))
        assertFalse(isMermaidRequestBlocked("data", ""))
    }

    @Test
    fun pageLocalSchemesAreNotBlocked() {
        assertFalse(isMermaidRequestBlocked("blob", null))
        assertFalse(isMermaidRequestBlocked("about", null))
    }

    @Test
    fun virtualAssetOriginIsNotBlocked() {
        assertFalse(isMermaidRequestBlocked("https", MERMAID_ASSET_HOST))
    }

    @Test
    fun externalNetworkAndLocalFileSchemesAreBlocked() {
        assertTrue(isMermaidRequestBlocked("https", "example.com"))
        assertTrue(isMermaidRequestBlocked("http", MERMAID_ASSET_HOST))
        assertTrue(isMermaidRequestBlocked("file", null))
        assertTrue(isMermaidRequestBlocked(null, null))
    }
}
