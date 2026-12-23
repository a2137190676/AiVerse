package com.aiverse.feature.agent.presentation.component

import org.junit.Assert.assertEquals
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

    @Test
    fun cssPixelHeightIsUsedAsDpWithoutDensityDivision() {
        assertEquals(400f, mermaidDiagramHeightDp(400), 0f)
    }

    @Test
    fun diagramHeightIsClampedAndFallsBack() {
        assertEquals(MERMAID_MIN_HEIGHT_DP, mermaidDiagramHeightDp(1), 0f)
        assertEquals(MERMAID_MAX_HEIGHT_DP, mermaidDiagramHeightDp(2000), 0f)
        assertEquals(MERMAID_FALLBACK_HEIGHT_DP, mermaidDiagramHeightDp(0), 0f)
    }
}
