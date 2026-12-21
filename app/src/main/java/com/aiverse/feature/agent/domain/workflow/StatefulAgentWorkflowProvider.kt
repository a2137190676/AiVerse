package com.aiverse.feature.agent.domain.workflow

import android.content.Context
import android.os.SystemClock
import android.util.Base64
import com.aiverse.R
import com.aiverse.core.util.FileLogger
import dagger.hilt.android.qualifiers.ApplicationContext
import com.aiverse.feature.agent.data.local.dao.LlmCallRecordDao
import com.aiverse.feature.agent.data.local.entity.LlmCallRecordEntity
import com.aiverse.feature.agent.data.remote.anthropic.AnthropicApi
import com.aiverse.feature.agent.data.remote.gemini.GeminiApi
import com.aiverse.feature.agent.data.remote.openai.OpenAIApi
import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.model.AgentImage
import com.aiverse.feature.agent.domain.model.AgentMessage
import com.aiverse.feature.agent.domain.model.ReasoningEffort
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.domain.model.id
import com.aiverse.feature.agent.domain.notification.AgentEventInjector
import com.aiverse.feature.agent.domain.notification.AgentNotificationCenter
import com.aiverse.feature.agent.domain.notification.AgentNotificationKind
import com.aiverse.feature.agent.domain.notification.PendingNotification
import com.aiverse.feature.agent.domain.session.SessionUseCase
import com.aiverse.feature.agent.domain.session.MessagePersistenceUseCase
import com.aiverse.feature.agent.domain.checkpoint.CheckpointManager
import com.aiverse.feature.agent.domain.permission.PermissionChoice
import com.aiverse.feature.agent.domain.permission.PermissionScope
import com.aiverse.feature.agent.domain.permission.ToolPermissionPolicyEngine
import com.aiverse.feature.agent.domain.prompt.SystemPromptProvider
import com.aiverse.feature.agent.domain.provider.AgentHttpRequestContext
import com.aiverse.feature.agent.domain.provider.AIProvider
import com.aiverse.feature.agent.domain.provider.AIResponse
import com.aiverse.feature.agent.domain.provider.AIStreamChunk
import com.aiverse.feature.agent.domain.provider.ProviderRequestConcurrencyLimiter
import com.aiverse.feature.agent.domain.provider.ThinkingSignatureInvalidException
import com.aiverse.feature.agent.domain.tool.AgentTool
import com.aiverse.feature.agent.domain.tool.StreamingAgentTool
import com.aiverse.feature.agent.domain.tool.ToolCall
import com.aiverse.feature.agent.domain.tool.mode.PlanApprovalChoice
import com.aiverse.feature.agent.domain.tool.mode.PlanApprovalManager
import com.aiverse.feature.agent.domain.tool.ToolPermissionManager
import com.aiverse.feature.agent.domain.tool.ToolPermissionPolicy
import com.aiverse.feature.agent.domain.tool.ToolRegistry
import com.aiverse.feature.agent.domain.tool.ToolResult
import com.aiverse.feature.agent.domain.tool.ToolOutputStore
import com.aiverse.feature.agent.domain.tool.ToolStreamEvent
import com.aiverse.feature.agent.domain.tool.modelToolResultText
import com.aiverse.feature.agent.domain.tool.toTransportString
import com.aiverse.feature.plugins.runtime.PermissionReviewDecision
import com.aiverse.feature.plugins.runtime.PluginHookDispatcher
import com.aiverse.feature.plugins.runtime.PluginProviderIds
import com.aiverse.feature.plugins.runtime.ToolDelegation
import com.aiverse.feature.agent.presentation.AgentAttachment
import com.aiverse.feature.settings.data.remote.ModelMetadataService
import com.aiverse.feature.settings.data.repository.CompactionModelSettingsRepository
import com.aiverse.feature.settings.data.repository.DefaultModelSettingsRepository
import com.aiverse.feature.settings.data.repository.GeneralSettingsRepository
import com.aiverse.feature.settings.data.repository.OptimizeInputModelSettingsRepository
import com.aiverse.feature.settings.data.repository.ProviderKeyRotator
import com.aiverse.feature.settings.data.repository.TitleModelSettingsRepository
import com.aiverse.feature.settings.domain.model.AIProviderConfig
import com.aiverse.feature.agent.domain.provider.AnthropicAdapter
import com.aiverse.feature.agent.domain.provider.fixedTemperature
import com.aiverse.feature.agent.domain.provider.GeminiAdapter
import com.aiverse.feature.agent.domain.provider.AllKeysFailedException
import com.aiverse.feature.agent.domain.provider.KeySwitchOutcome
import com.aiverse.feature.agent.domain.provider.isKeySwitchFailure
import com.aiverse.feature.agent.domain.provider.OpenAIAdapter
import com.aiverse.feature.settings.domain.model.ProviderType
import com.aiverse.feature.settings.domain.model.ModelContextPolicy
import com.aiverse.feature.settings.domain.model.ModelMetadata
import com.aiverse.feature.agent.domain.provider.StreamApiException
import com.aiverse.feature.agent.domain.provider.clampedFrom
import com.aiverse.feature.agent.domain.provider.reasoningPlanFor
import com.aiverse.feature.agent.domain.provider.toReasoningCapability
import com.aiverse.feature.agent.domain.provider.wireSummary
import com.aiverse.feature.settings.domain.repository.AIProviderRepository
import com.aiverse.feature.workspace.domain.FileAccessProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import com.aiverse.feature.settings.data.auth.SubscriptionAuthManager
import com.aiverse.feature.agent.domain.provider.applySubscriptionConfig

// 从 StatefulAgentWorkflow 拆出的扩展函数：Provider 解析、上下文压缩与图片落盘

    internal suspend fun StatefulAgentWorkflow.getEffectiveProvider(sessionId: String?): AIProvider {
        val config = resolveProviderConfig(sessionId)
            ?: throw IllegalStateException("当前会话未配置模型，请先选择一个模型")
        if (!config.hasUsableApiKey) throw IllegalStateException(
            if (config.type.isSubscription) "请先登录「${config.name}」订阅账号" else "「${config.name}」未填写 API Key"
        )
        if (config.effectiveModel.isBlank()) throw IllegalStateException("「${config.name}」未选择模型")
        return createStandaloneProvider(config, sessionId)
    }

    /**
     * 解析当前生效的 provider 配置：优先用 session 绑定的 providerId/model，回退全局 active provider。
     * session 绑定的 provider 不存在或已禁用时回退全局，保证老会话与异常数据不中断。
     */
    internal suspend fun StatefulAgentWorkflow.resolveProviderConfig(sessionId: String?): AIProviderConfig? {
        if (sessionId != null) {
            val session = sessionUseCase.getSessionById(sessionId)
            val boundProviderId = session?.providerId
            val boundModel = session?.model
            if (!boundProviderId.isNullOrBlank()) {
                val config = findProviderConfig(boundProviderId)
                if (config == null && PluginProviderIds.isPluginId(boundProviderId)) {
                    throw IllegalStateException(appContext.getString(R.string.plugin_provider_missing))
                }
                if (config != null && config.isEnabled && config.hasUsableApiKey) {
                    // 绑定的模型可能已被移出该 provider 的模型列表，此时绑定失效、继续往下回退默认模型
                    if (boundModel.isNullOrBlank()) return config
                    if (boundModel in config.models) return config.copy(selectedModel = boundModel)
                }
            }
        }
        // 其次回退：插件为当前工作区声明的默认模型。
        val sessionWorkspace = sessionId?.let { sessionUseCase.getSessionById(it)?.workspacePath }
            ?.takeIf { it.isNotBlank() }
            ?.let { workspaceRepository.workspaceForPath(it) }
        val workspaceDefault = sessionWorkspace?.let {
            pluginWorkspaceModelRegistry.defaultModelFor(it.instanceId.ifBlank { it.backendId }, it.id)
        }
        if (workspaceDefault != null) {
            val config = findProviderConfig(workspaceDefault.providerId)
            if (config == null && PluginProviderIds.isPluginId(workspaceDefault.providerId)) {
                throw IllegalStateException(appContext.getString(R.string.plugin_default_provider_missing))
            }
            if (config != null && config.isEnabled && config.hasUsableApiKey &&
                workspaceDefault.model in config.models
            ) {
                return config.copy(selectedModel = workspaceDefault.model)
            }
        }
        // 回退：新会话默认模型（主页空会话中选择后记忆）；未设置则返回 null，由调用方报错引导。
        val defaultProviderId = defaultModelSettingsRepository.getDefaultProviderId()
        val defaultModel = defaultModelSettingsRepository.getDefaultModel()
        if (defaultProviderId.isNotBlank() && defaultModel.isNotBlank()) {
            val config = findProviderConfig(defaultProviderId)
            if (config == null && PluginProviderIds.isPluginId(defaultProviderId)) {
                throw IllegalStateException(appContext.getString(R.string.plugin_default_provider_missing))
            }
            if (config != null && config.isEnabled && config.hasUsableApiKey && defaultModel in config.models) {
                return config.copy(selectedModel = defaultModel)
            }
        }
        return null
    }

    /** 插件提供商注册后就是普通提供商记录，直接查仓库即可。 */
    internal suspend fun StatefulAgentWorkflow.findProviderConfig(id: String): AIProviderConfig? =
        aiProviderRepository.getProviderById(id)

    /**
     * 根据 [config] 创建一个全新的、独立的 [AIProvider] 实例。
     * 用于上下文压缩等独立请求场景，完全不占用或修改主对话所用的 Provider 单例。
     * 同时把提供商级 LLM 缓存开关（Anthropic 断点 / OpenAI cache key）应用到实例。
     */
    internal suspend fun StatefulAgentWorkflow.createStandaloneProvider(config: AIProviderConfig, sessionId: String?): AIProvider {
        val config = if (config.type.isSubscription) subscriptionAuthManager.ensureFresh(config) else config
        val provider: AIProvider = when (config.type) {
            ProviderType.ANTHROPIC -> AnthropicAdapter(anthropicApi).also {
                it.cacheBreakpointsEnabled = config.anthropicCacheBreakpoints
            }
            ProviderType.GEMINI -> GeminiAdapter(geminiApi)
            else -> OpenAIAdapter(openAIApi).also {
                it.chatCacheKeyEnabled = config.openaiChatCacheKey
            }
        }
        // 多 Key 模式下由轮换器决定本次用哪个 Key（会话内粘住，Key 不可用时切下一个并重发）。
        val activeKeys = config.effectiveApiKeys
        provider.apiKey = if (config.type.isSubscription) {
            config.subscriptionAccessToken
        } else {
            keyRotator.activeKey(config, sessionId)
                ?: throw IllegalStateException("「${config.name}」的 Key 均在冷却中，请稍后重试")
        }
        // 只有真正的多 Key 才需要自动切换：单 Key 冷却后没有可切换目标，只会把用户锁死一段时间。
        val keySwitcher: (suspend (Throwable, String, Set<String>) -> KeySwitchOutcome?)? =
            if (activeKeys.size > 1) {
                { error, failedKey, triedKeys ->
                    if (!error.isKeySwitchFailure(config.effectiveKeySwitchStatusCodes)) {
                        null
                    } else {
                        val switched = keyRotator.reportFailure(config.id, sessionId, failedKey, triedKeys)
                        if (switched == null) {
                            throw AllKeysFailedException(
                                "「${config.name}」的 ${activeKeys.size} 个 Key 均失败：${error.message ?: error.javaClass.simpleName}",
                                error
                            )
                        }
                        KeySwitchOutcome(switched.newKey, switched.newIndex, switched.total)
                    }
                }
            } else {
                null
            }
        provider.keySwitcher = keySwitcher
        provider.baseUrl = config.baseUrl
        provider.model = config.effectiveModel
        provider.useFullUrl = config.useFullUrl
        provider.useResponseApi = config.useResponseApi
        provider.useResponseWebSocket = config.useResponseWebSocket
        provider.providerId = config.id
        provider.requestConcurrencyLimiter = requestConcurrencyLimiter
        provider.maxConcurrentRequests = config.maxConcurrentRequests
        provider.logSessionId = sessionId
        provider.customHeaders = config.customHeaders
        val metadata = modelMetadataService.resolve(config.id, config.type, config.effectiveModel)
        // 模型元数据的输出上限（models.dev limit.output）：不传时 Anthropic 会把输出卡在 adapter 兜底值上。
        provider.maxOutputTokens = metadata.outputTokens
        provider.reasoningCapability = metadata.toReasoningCapability()
        // 元数据说不接受自定义温度就不发该字段（kimi-k3、gpt-5 系带了直接 400）；允许的只发官方固定值。
        provider.temperature = if (metadata.supportsCustomTemperature) fixedTemperature(config.effectiveModel) else null
        provider.firstByteTimeoutMs = generalSettingsRepository.firstByteTimeoutMs()
        provider.streamIdleTimeoutMs = generalSettingsRepository.streamIdleTimeoutMs()
        provider.maxNetworkRetries = generalSettingsRepository.maxNetworkRetries()
        provider.retryBaseDelayMs = generalSettingsRepository.retryBaseDelayMs().toLong()
        provider.retryMaxDelayMs = generalSettingsRepository.retryMaxDelayMs().toLong()
        if (config.type.isSubscription) {
            (provider as OpenAIAdapter).applySubscriptionConfig(config, subscriptionAuthManager)
        }
        return provider
    }

    /**
     * 清掉 [fromMessageId] 及其后所有 assistant 消息的 thinking 快照。
     * 定位失败时清理全部（官方允许的变体）；thinking 文本本身保留，只去掉回传用的签名与快照。
     */
    internal fun StatefulAgentWorkflow.stripThinkingSnapshots(
        messages: List<AgentMessage>,
        fromMessageId: String?
    ): Pair<List<AgentMessage>, List<String>> {
        val start = fromMessageId
            ?.let { id -> messages.indexOfFirst { it.id == id } }
            ?.takeIf { it >= 0 }
            ?: 0
        val changedIds = mutableListOf<String>()
        val stripped = messages.mapIndexed { index, message ->
            if (
                index >= start &&
                message is AgentMessage.AssistantMessage &&
                (message.signature.isNotEmpty() || message.thinkingBlocksJson.isNotEmpty())
            ) {
                changedIds.add(message.id)
                message.copy(signature = "", thinkingBlocksJson = "")
            } else {
                message
            }
        }
        return stripped to changedIds
    }

    internal fun StatefulAgentWorkflow.isContextOverflow(error: Throwable): Boolean {
        if (error is StreamApiException && error.code == "context_window_exceeded") return true
        val text = error.message.orEmpty().lowercase()
        return listOf("context_length_exceeded", "context_window_exceeded", "maximum context length",
            "prompt is too long", "input token limit").any { it in text }
    }

    internal suspend fun StatefulAgentWorkflow.activeModelSupportsVision(sessionId: String?): Boolean {
        val config = resolveProviderConfig(sessionId) ?: return false
        val metadata = modelMetadataService.resolve(config.id, config.type, config.effectiveModel)
        return metadata.supportsVision
    }

    /**
     * 发送前按模型视觉能力处理消息中的图片：
     * - 支持 vision：原样返回。
     * - 不支持：剥离所有图片（仅影响本次发送，不动持久化数据），历史/输入中的图片不会原样发给
     *   非多模态模型导致请求失败；切回多模态模型后图片上下文仍可正常使用。
     */
    internal fun StatefulAgentWorkflow.sanitizeImagesForModel(
        messages: List<AgentMessage>,
        supportsVision: Boolean
    ): List<AgentMessage> {
        if (supportsVision) return messages
        return messages.map { msg ->
            when (msg) {
                is AgentMessage.UserMessage ->
                    if (msg.images.isEmpty()) msg
                    else msg.copy(images = emptyList(), content = msg.content.ifBlank { appContext.getString(R.string.agent_image_omitted_unsupported) })
                is AgentMessage.ToolResultMessage ->
                    if (msg.images.isEmpty()) msg else msg.copy(images = emptyList())
                is AgentMessage.AssistantMessage -> msg
            }
        }
    }

    /**
     * 压缩轮专用 provider 解析。若用户配置了压缩专用模型且 provider 存在、已启用、有 apiKey，
     * 则返回全新的独立 AIProvider 实例；否则返回 null（沿用当前聊天模型）。
     */
    internal suspend fun StatefulAgentWorkflow.resolveCompactionFallbackProvider(sessionId: String? = null): AIProvider? {
        val providerId = compactionModelSettingsRepository.getCompactionProviderId().trim()
        if (providerId.isEmpty()) return null
        val model = compactionModelSettingsRepository.getCompactionModel().trim()
        if (model.isEmpty()) return null
        val config = aiProviderRepository.getProviderById(providerId) ?: return null
        if (!config.isEnabled || !config.hasUsableApiKey) return null
        return createStandaloneProvider(config.copy(selectedModel = model), sessionId)
    }

    /**
     * 标题生成专用 provider 解析。若用户配置了标题总结专用模型且 provider 存在、已启用、有 apiKey，
     * 则返回全新的独立 AIProvider 实例；否则返回 null（沿用当前聊天模型）。
     */
    internal suspend fun StatefulAgentWorkflow.resolveTitleFallbackProvider(sessionId: String?): AIProvider? {
        val providerId = titleModelSettingsRepository.getTitleProviderId().trim()
        if (providerId.isEmpty()) return null
        val model = titleModelSettingsRepository.getTitleModel().trim()
        if (model.isEmpty()) return null
        val config = aiProviderRepository.getProviderById(providerId) ?: return null
        if (!config.isEnabled || !config.hasUsableApiKey) return null
        return createStandaloneProvider(config.copy(selectedModel = model), sessionId)
    }

    /**
     * 优化输入专用模型存在且可用时返回独立的 [AIProvider] 实例（仅当配置了 providerId+model 且可用）；
     * 否则返回 null（沿用当前聊天模型）。
     */
    internal suspend fun StatefulAgentWorkflow.resolveOptimizeFallbackProvider(sessionId: String?): AIProvider? {
        val providerId = optimizeInputModelSettingsRepository.getOptimizeInputProviderId().trim()
        if (providerId.isEmpty()) return null
        val model = optimizeInputModelSettingsRepository.getOptimizeInputModel().trim()
        if (model.isEmpty()) return null
        val config = aiProviderRepository.getProviderById(providerId) ?: return null
        if (!config.isEnabled || !config.hasUsableApiKey) return null
        return createStandaloneProvider(config.copy(selectedModel = model), sessionId)
    }

    /**
     * 把模型直出的图片（base64）落盘到 `~/.aiverse/generated-images/`，返回带容器路径的 images
     * 与一一对应的 UI 附件（附件只带路径不含 base64，落库不撑爆数据库行）。
     */
    internal suspend fun StatefulAgentWorkflow.persistModelImages(images: List<AgentImage>): Pair<List<AgentImage>, List<AgentAttachment>> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val persisted = mutableListOf<AgentImage>()
            val attachments = mutableListOf<AgentAttachment>()
            images.forEach { image ->
                runCatching {
                    val estimatedBytes = image.base64Data.length.toLong() * 3 / 4
                    if (estimatedBytes > StatefulAgentWorkflow.MAX_GENERATED_IMAGE_BYTES) return@runCatching
                    val bytes = Base64.decode(image.base64Data, Base64.DEFAULT)
                    if (bytes.isEmpty() || bytes.size > StatefulAgentWorkflow.MAX_GENERATED_IMAGE_BYTES) return@runCatching
                    val unique = "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
                    val targetPath = "${StatefulAgentWorkflow.GENERATED_IMAGE_DIR}/gen_$unique.${extForMime(image.mimeType)}"
                    fileAccess.writeBytes(targetPath, bytes, overwrite = false)
                    val displayPath = fileAccess.toDisplayPath(targetPath)
                    val localFile = fileAccess.copyToLocal(targetPath)
                    persisted.add(image.copy(path = displayPath))
                    attachments.add(
                        AgentAttachment(
                            fileName = targetPath.substringAfterLast('/'),
                            containerPath = displayPath,
                            localPath = localFile.absolutePath,
                            mimeType = image.mimeType,
                            sizeBytes = bytes.size.toLong(),
                            isImage = true
                        )
                    )
                }
            }
            persisted to attachments
        }

    internal fun StatefulAgentWorkflow.extForMime(mime: String): String = when (mime.lowercase()) {
        "image/jpeg" -> "jpg"
        "image/webp" -> "webp"
        else -> "png"
    }
