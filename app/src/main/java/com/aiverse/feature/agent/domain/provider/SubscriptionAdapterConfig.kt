package com.aiverse.feature.agent.domain.provider

import com.aiverse.feature.settings.data.auth.SubscriptionAuthManager
import com.aiverse.feature.settings.domain.model.AIProviderConfig
import com.aiverse.feature.settings.domain.model.ProviderType
import com.aiverse.feature.settings.domain.model.defaultSubscriptionBaseUrl

/**
 * 把账号订阅型（ChatGPT 订阅 / Grok 订阅）的端点与协议差异应用到 [OpenAIAdapter]。
 * - ChatGPT: Codex responses 端点，必须流式、developer system role、始终 encrypted reasoning，不发 prompt_cache_key。
 * - Grok: xAI responses 端点，不发 reasoning.summary，关闭 prompt_cache_key，索取 encrypted reasoning。
 */
internal fun OpenAIAdapter.applySubscriptionConfig(
    config: AIProviderConfig,
    authManager: SubscriptionAuthManager
) {
    apiKey = config.subscriptionAccessToken
    baseUrl = config.baseUrl.ifBlank { defaultSubscriptionBaseUrl(config.type) }
    useFullUrl = true
    useResponseApi = true
    useResponseWebSocket = false
    customHeaders = authManager.subscriptionHeaders(config)
    chatCacheKeyEnabled = false
    promptCacheKeyEnabled = false
    reasoningSummaryEnabled = config.type != ProviderType.GROK_SUBSCRIPTION
    forceEncryptedReasoningContent = true
    forceDeveloperRole = config.type == ProviderType.CHATGPT_SUBSCRIPTION
    forceStreamComplete = config.type == ProviderType.CHATGPT_SUBSCRIPTION
    prepareRequest = {
        val fresh = authManager.ensureFresh(config)
        apiKey = fresh.subscriptionAccessToken
        customHeaders = authManager.subscriptionHeaders(fresh)
    }
}
