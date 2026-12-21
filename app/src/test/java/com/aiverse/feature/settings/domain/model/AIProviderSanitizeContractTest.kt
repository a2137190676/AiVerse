package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AIProviderSanitizeContractTest {
    private fun raw() = AIProviderConfig(
        id = "id", name = "  My\nProvider\t ", type = ProviderType.OPENAI, apiKey = " sk-1 \n 2 ",
        apiKeys = listOf(ProviderKey(" k1 \n", 2_000_000, " name|\n "), ProviderKey("  ", 1), ProviderKey("k1", 3, "dup")),
        keySwitchStatusCodes = listOf(429, 200, 99, 600, 401, 429),
        maxConcurrentRequests = -3,
        baseUrl = " https://api.example.com /v1 ", defaultModel = " gpt\n-4 ",
        models = listOf(" m1 ", "", "m2\t", "m1"), selectedModel = " m2\r ",
        dashboardScriptPath = " /scripts\n/a ", customHeaders = mapOf(" X-A " to " v\n1 ", "   " to "drop"),
        proxyHost = " 127.0.0.1 \n", proxyUsername = " user name\t", proxyPassword = " pass\nword ",
        scriptParams = mapOf(" key " to " value\t1 ", "" to "x"),
        subscriptionAccessToken = " tok\nen ", subscriptionRefreshToken = " ref\nresh ",
        subscriptionAccountId = " acct\n1 ", subscriptionEmail = " a@b.c\n ", subscriptionPlan = " plus "
    )

    @Test fun apiKeysStripWhitespaceClampFilterDeduplicate() {
        val s = raw().sanitized()
        assertEquals("sk-12", s.apiKey)
        assertEquals(2, s.apiKeys.size)
        assertEquals("k1", s.apiKeys[0].value)
        assertEquals(1_000_000, s.apiKeys[0].weight)
        assertEquals("name", s.apiKeys[0].name)
        assertEquals("k1", s.apiKeys[1].value)
        assertEquals(3, s.apiKeys[1].weight)
    }

    @Test fun statusCodesAndConcurrencyAreRangeChecked() {
        val s = raw().sanitized()
        assertEquals(listOf(429, 200, 401), s.keySwitchStatusCodes)
        assertTrue(s.keySwitchStatusCodes.all { it in 100..599 })
        assertEquals(0, s.maxConcurrentRequests)
    }

    @Test fun urlsKeysAndModelsAreNormalized() {
        val s = raw().sanitized()
        assertEquals("MyProvider", s.name)
        assertEquals("https://api.example.com/v1", s.baseUrl)
        assertEquals("gpt-4", s.defaultModel)
        assertEquals(listOf("m1", "m2"), s.models)
        assertEquals("m2", s.selectedModel)
        assertEquals("/scripts/a", s.dashboardScriptPath)
    }

    @Test fun headersProxyAndScriptParamsNormalized() {
        val s = raw().sanitized()
        assertEquals(mapOf("X-A" to "v1"), s.customHeaders)
        assertEquals("127.0.0.1", s.proxyHost)
        assertEquals("user name", s.proxyUsername)
        assertEquals("passwor d", s.proxyPassword)
        assertEquals(mapOf("key" to "value1"), s.scriptParams)
    }

    @Test fun subscriptionStringsAreStripped() {
        val s = raw().sanitized()
        assertEquals("token", s.subscriptionAccessToken)
        assertEquals("refresh", s.subscriptionRefreshToken)
        assertEquals("acct1", s.subscriptionAccountId)
        assertEquals("a@b.c", s.subscriptionEmail)
        assertEquals("plus", s.subscriptionPlan)
    }

    @Test fun sanitizeIsIdempotent() {
        val once = raw().sanitized()
        assertEquals(once, once.sanitized())
        val minimal = AIProviderConfig("id", "n", ProviderType.OPENAI, "", baseUrl = "", defaultModel = "").sanitized()
        assertEquals("", minimal.apiKey)
        assertTrue(minimal.apiKeys.isEmpty())
        assertTrue(minimal.models.isEmpty())
        assertTrue(minimal.customHeaders.isEmpty())
        assertTrue(minimal.scriptParams.isEmpty())
    }

    @Test fun providerTypeMetadataAndApiPaths() {
        assertEquals(5, ProviderType.entries.size)
        assertTrue(ProviderType.CHATGPT_SUBSCRIPTION.isSubscription)
        assertTrue(ProviderType.GROK_SUBSCRIPTION.isSubscription)
        assertEquals(false, ProviderType.OPENAI.isSubscription)
        assertEquals("ChatGPT 订阅", ProviderType.CHATGPT_SUBSCRIPTION.subscriptionDefaultName)
        assertEquals("Grok 订阅", ProviderType.GROK_SUBSCRIPTION.subscriptionDefaultName)
        assertEquals("", ProviderType.ANTHROPIC.subscriptionDefaultName)
        assertEquals("v1/messages", defaultProviderApiPath(ProviderType.ANTHROPIC))
        assertEquals("v1beta", defaultProviderApiPath(ProviderType.GEMINI))
        assertEquals("backend-api/codex/responses", defaultProviderApiPath(ProviderType.CHATGPT_SUBSCRIPTION))
        assertEquals(setOf(401, 402, 403, 429), DEFAULT_KEY_SWITCH_STATUS_CODES)
        assertEquals(1, DEFAULT_KEY_WEIGHT)
        assertEquals(1_000_000, MAX_KEY_WEIGHT)
    }
}
