package com.aiverse.feature.agent.domain.provider

import com.aiverse.feature.settings.data.auth.SubscriptionAuthManager
import com.aiverse.feature.settings.domain.model.AIProviderConfig
import com.aiverse.feature.settings.domain.model.ProviderType
import com.aiverse.feature.settings.domain.model.defaultSubscriptionBaseUrl
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 * 把账号订阅型（ChatGPT 订阅 / Grok 订阅）的端点与协议差异应用到 [OpenAIAdapter]。
 * 与 RikkaHub 的 ChatGPTProvider / GrokProvider / ResponseAPI 对齐：
 * - ChatGPT: Codex responses 端点，必须流式、developer system role、始终 encrypted reasoning，
 *   同会话发 `prompt_cache_key` 与 `session-id` 头。
 * - Grok: xAI responses 端点，system role、不发 reasoning.summary、始终 encrypted reasoning，
 *   同会话发 `prompt_cache_key` 与 `x-grok-conv-id` 头，effort 走 grokEffort 映射。
 * - 两者都在 401 时强制刷新一次 access token 并重试一次（对应 RikkaHub AccountTokenAuthenticator）。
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
    promptCacheKeyEnabled = true
    reasoningSummaryEnabled = config.type != ProviderType.GROK_SUBSCRIPTION
    forceReasoningSummaryOnOmit = config.type == ProviderType.CHATGPT_SUBSCRIPTION
    forceEncryptedReasoningContent = true
    forceDeveloperRole = config.type == ProviderType.CHATGPT_SUBSCRIPTION
    forceStreamComplete = config.type == ProviderType.CHATGPT_SUBSCRIPTION
    chatgptSessionHeaderEnabled = config.type == ProviderType.CHATGPT_SUBSCRIPTION
    grokConvIdHeaderEnabled = config.type == ProviderType.GROK_SUBSCRIPTION
    grokReasoningMappingEnabled = config.type == ProviderType.GROK_SUBSCRIPTION
    prepareRequest = {
        val fresh = authManager.ensureFresh(config)
        apiKey = fresh.subscriptionAccessToken
        customHeaders = authManager.subscriptionHeaders(fresh)
    }
    keySwitcher = { error, failedKey, triedKeys ->
        // 与 RikkaHub 一致：只在 401 时刷新并重试一次；已尝试过第二个 token 仍 401 则直接返回失败。
        if (!error.isUnauthorized() || triedKeys.size > 1) {
            null
        } else {
            val refreshed = try {
                authManager.refreshAfterUnauthorized(config, failedKey)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            val newToken = refreshed?.subscriptionAccessToken
            if (refreshed == null || newToken.isNullOrBlank() || newToken == failedKey) {
                null
            } else {
                customHeaders = authManager.subscriptionHeaders(refreshed)
                KeySwitchOutcome(newKey = newToken, newIndex = 1, total = 2)
            }
        }
    }
}

private fun Throwable.isUnauthorized(): Boolean {
    var current: Throwable? = this
    var depth = 0
    while (current != null && depth < 5) {
        when (current) {
            is HttpException -> if (current.code() == 401) return true
        }
        val text = current.message?.lowercase()
        if (text != null && (text.contains("http 401") || text.contains("unauthorized"))) return true
        current = current.cause
        depth++
    }
    return false
}
