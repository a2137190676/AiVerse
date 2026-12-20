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

// 从 StatefulAgentWorkflow 拆出的扩展函数：模式切换与提醒

    internal fun StatefulAgentWorkflow.checkAndUpdateMode(toolCall: ToolCall, isError: Boolean, currentContext: AgentContext): Pair<AgentContext, Boolean> {
        if (toolCall.name == "planMode" && !isError) {
            val action = (toolCall.arguments["action"] as? JsonPrimitive)?.content?.trim()?.lowercase()
                ?: toolCall.arguments["action"]?.toString()?.replace("\"", "")?.trim()?.lowercase()
            when (action) {
                // 进入 PLAN 时记住当前模式；退出时恢复到它（AUTO→PLAN 的规划往返结束后回到 AUTO 而非 BUILD）。
                "enter" -> if (currentContext.mode != AgentMode.PLAN) {
                    return currentContext.copy(mode = AgentMode.PLAN, modeBeforePlan = currentContext.mode) to true
                }
                "exit" -> if (currentContext.mode == AgentMode.PLAN) {
                    return currentContext.copy(mode = currentContext.modeBeforePlan ?: AgentMode.BUILD) to true
                }
            }
        }
        return currentContext to false
    }

    /**
     * 当前模式提醒：随最新用户消息注入（借鉴 opencode SessionReminders 的思路）。
     * 模式提示词不进 system——一旦切换就要重建 system、打断前缀缓存；
     * 改为消息级提醒：每次用户请求拼在最新用户消息末尾，位置在消息流尾部，前缀保持稳定。
     */
    internal fun StatefulAgentWorkflow.buildModeReminder(mode: AgentMode): String? = when (mode) {
        AgentMode.PLAN -> promptProvider.resolvePrompt(StatefulAgentWorkflow.MODE_REMINDER_PLAN_FILE)
            .replace(StatefulAgentWorkflow.LEADING_COMMENT, "")
            .trim()
            .let { "【模式提醒】$it" }
        AgentMode.AUTO -> promptProvider.resolvePrompt(StatefulAgentWorkflow.MODE_REMINDER_AUTO_FILE)
            .replace(StatefulAgentWorkflow.LEADING_COMMENT, "")
            .trim()
            .let { "【模式提醒】$it" }
        AgentMode.EXPERT -> promptProvider.resolvePrompt(StatefulAgentWorkflow.MODE_REMINDER_EXPERT_FILE)
            .replace(StatefulAgentWorkflow.LEADING_COMMENT, "")
            .trim()
            .let { "【模式提醒】$it" }
        AgentMode.BUILD -> null
    }

    /**
     * 取本次应注入的模式提醒：仅当模式与上次注入时不同（含首次）才返回文本并记录，否则为 null。
     */
    internal fun StatefulAgentWorkflow.takeModeReminderIfChanged(sessionId: String?, mode: AgentMode): String? {
        if (sessionId == null) return buildModeReminder(mode)
        if (lastInjectedMode[sessionId] == mode) return null
        lastInjectedMode[sessionId] = mode
        return buildModeReminder(mode)
    }

    /** 工具调用成功后写入 planMode 结果 data 的模式状态通知（当轮即可见）。 */
    internal fun StatefulAgentWorkflow.buildModeSwitchNotice(mode: AgentMode): String = when (mode) {
        AgentMode.PLAN -> promptProvider.resolvePrompt(StatefulAgentWorkflow.MODE_REMINDER_PLAN_FILE)
            .replace(StatefulAgentWorkflow.LEADING_COMMENT, "")
            .trim()
        AgentMode.BUILD -> "【模式切换】" + appContext.getString(R.string.plan_mode_approved_build)
        AgentMode.AUTO -> "【模式切换】" + appContext.getString(R.string.plan_mode_approved_auto)
        AgentMode.EXPERT -> "【模式切换】" + appContext.getString(R.string.plan_mode_approved_expert)
    }

    /** 界面手动切换时写入模式通知 detail 的提示，区分计划审批与用户直接切换。 */
    internal fun StatefulAgentWorkflow.buildExternalModeSwitchNotice(mode: AgentMode): String = when (mode) {
        AgentMode.PLAN -> promptProvider.resolvePrompt(StatefulAgentWorkflow.MODE_REMINDER_PLAN_FILE)
            .replace(StatefulAgentWorkflow.LEADING_COMMENT, "")
            .trim()
        AgentMode.BUILD -> "【模式切换】" + appContext.getString(R.string.plan_mode_external_build)
        AgentMode.AUTO -> "【模式切换】" + appContext.getString(R.string.plan_mode_external_auto)
        AgentMode.EXPERT -> "【模式切换】" + appContext.getString(R.string.plan_mode_external_expert)
    }
