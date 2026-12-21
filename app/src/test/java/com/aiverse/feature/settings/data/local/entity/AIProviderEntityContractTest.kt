package com.aiverse.feature.settings.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AIProviderEntityContractTest {
    private fun provider() = AIProviderEntity(id = "id", name = "n", type = "OPENAI", apiKey = "k", baseUrl = "u", defaultModel = "m")

    @Test fun defaultsAreBackwardCompatible() {
        val p = provider()
        assertFalse(p.multiKeyEnabled)
        assertEquals("", p.apiKeys)
        assertEquals("SEQUENTIAL", p.keyRotationStrategy)
        assertEquals(2, p.keyFailoverThreshold)
        assertEquals(5, p.keyCooldownMinutes)
        assertEquals(0, p.maxConcurrentRequests)
        assertEquals("", p.models)
        assertEquals("", p.selectedModel)
        assertTrue(p.isEnabled)
        assertFalse(p.useFullUrl)
        assertFalse(p.useResponseApi)
        assertFalse(p.useResponseWebSocket)
        assertTrue(p.anthropicCacheBreakpoints)
        assertFalse(p.openaiChatCacheKey)
    }

    @Test fun dashboardAndProxyDefaults() {
        val p = provider()
        assertEquals("", p.dashboardScriptPath)
        assertEquals(5, p.dashboardRefreshInterval)
        assertEquals("", p.userAgent)
        assertEquals("", p.customHeaders)
        assertEquals(0, p.sortOrder)
        assertFalse(p.pinned)
        assertFalse(p.proxyEnabled)
        assertEquals("HTTP", p.proxyType)
        assertEquals(0, p.proxyPort)
        assertEquals("", p.proxyUsername)
        assertEquals("", p.proxyPassword)
    }

    @Test fun subscriptionDefaultsAreEmptyAndZero() {
        val p = provider()
        assertEquals("", p.subscriptionAccessToken)
        assertEquals("", p.subscriptionRefreshToken)
        assertEquals(0L, p.subscriptionExpiresAt)
        assertEquals("", p.subscriptionAccountId)
        assertEquals("", p.subscriptionEmail)
        assertEquals("", p.subscriptionPlan)
    }

    @Test fun copyChangesIndependentFields() {
        val p = provider().copy(
            multiKeyEnabled = true, apiKeys = "a\nb", keyRotationStrategy = "ROUND_ROBIN",
            model = "x", selectedModel = "x", pinned = true, proxyEnabled = true, proxyType = "SOCKS"
        )
        assertTrue(p.multiKeyEnabled)
        assertEquals("a\nb", p.apiKeys)
        assertEquals("ROUND_ROBIN", p.keyRotationStrategy)
        assertEquals("x", p.selectedModel)
        assertTrue(p.pinned)
        assertTrue(p.proxyEnabled)
        assertEquals("SOCKS", p.proxyType)
        assertEquals(p, p.copy())
    }
}
