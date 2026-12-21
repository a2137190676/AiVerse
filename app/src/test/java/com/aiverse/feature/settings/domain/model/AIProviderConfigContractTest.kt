package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AIProviderConfigContractTest {
    private fun provider(name: String = "Custom", baseUrl: String = "https://api.example.com/v1") =
        AIProviderConfig(id = "id", name = name, type = ProviderType.OPENAI, apiKey = "k", baseUrl = baseUrl, defaultModel = "m")

    @Test fun defaultsAreConfiguredSensibly() {
        val p = provider()
        assertFalse(p.multiKeyEnabled)
        assertTrue(p.apiKeys.isEmpty())
        assertEquals(KeyRotationStrategy.SEQUENTIAL, p.keyRotationStrategy)
        assertTrue(p.keySwitchStatusCodes.isEmpty())
        assertEquals(p.defaultModel, p.selectedModel)
        assertTrue(p.models.isEmpty())
        assertTrue(p.isEnabled)
        assertTrue(p.anthropicCacheBreakpoints)
        assertFalse(p.openaiChatCacheKey)
        assertEquals(-1, p.sortOrder)
        assertFalse(p.pinned)
        assertEquals(ProxyType.HTTP, p.proxyType)
        assertTrue(p.customHeaders.isEmpty())
    }

    @Test fun balanceKindDetectsDeepSeekByProviderName() {
        assertEquals(BalanceProviderKind.DEEPSEEK, balanceKindOf(provider(name = "DeepSeek")))
        assertEquals(BalanceProviderKind.DEEPSEEK, balanceKindOf(provider(name = "My Proxy", baseUrl = "https://api.deepseek.com")))
    }

    @Test fun balanceKindDetectsSiliconFlowByNameOrUrl() {
        val a = AIProviderConfig("id", "硅基流动", ProviderType.OPENAI, "k", baseUrl = "https://api.example.com", defaultModel = "m")
        val b = provider(name = "SiliconFlow")
        assertEquals(BalanceProviderKind.SILICONFLOW, balanceKindOf(a))
        assertEquals(BalanceProviderKind.SILICONFLOW, balanceKindOf(b))
    }

    @Test fun defaultBalanceConfigForDeepSeekAndOtherProviders() {
        val deepseek = defaultBalanceConfig(provider(name = "DeepSeek"))
        assertTrue(deepseek.enabled)
        assertEquals("{{baseUrl}}/user/balance", deepseek.urlTemplate)
        val other = defaultBalanceConfig(provider(name = "Custom"))
        assertFalse(other.enabled)
        assertTrue(other.headers.isNotEmpty())
        val silicon = defaultBalanceConfig(AIProviderConfig("id", "硅基流动", ProviderType.OPENAI, "k", baseUrl = "u", defaultModel = "m"))
        assertEquals(BalanceProviderKind.SILICONFLOW, balanceKindOf(AIProviderConfig("id", "硅基流动", ProviderType.OPENAI, "k", baseUrl = "u", defaultModel = "m")))
        assertTrue(silicon.urlTemplate.contains("/user/info"))
    }

    @Test fun providerTypesAndRotationStrategiesMatchPersistenceContract() {
        assertTrue(ProviderType.entries.size >= 3)
        assertEquals(listOf("SEQUENTIAL", "ROUND_ROBIN"), KeyRotationStrategy.entries.map { it.name })
        assertEquals(KeyRotationStrategy.ROUND_ROBIN, provider().copy(keyRotationStrategy = KeyRotationStrategy.ROUND_ROBIN).keyRotationStrategy)
    }
}
