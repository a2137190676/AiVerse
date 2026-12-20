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

// 从 StatefulAgentWorkflow 拆出的扩展函数：工具执行、权限与附件处理

    internal suspend fun StatefulAgentWorkflow.runToolSync(tool: AgentTool?, toolCall: ToolCall, context: AgentContext): StatefulAgentWorkflow.ToolRunResult {
        val name = toolCall.name
        if (tool == null) {
            return StatefulAgentWorkflow.ToolRunResult(ToolResult.Error("工具 $name 不存在", "TOOL_NOT_FOUND").toTransportString(), true)
        }
        return try {
            // 工具实现在此被调用；工作流本身在主线程收集，故统一切到 IO——避免远程模式下工具里的
            // 同步文件/网络 IO 阻塞主线程。依赖主线程的工具（浏览器）在自身实现内已切回 Main。
            withContext(Dispatchers.IO) {
                val result = tool.executeWithContext(toolCall.arguments, context)
                val attachments = if (name in StatefulAgentWorkflow.ATTACHMENT_TOOL_NAMES) extractAttachments(result) else emptyList()
                val images = if (result is ToolResult.Success) result.images else emptyList()
                val transportResult = if (attachments.isNotEmpty()) stripAttachments(result) else result
                val processed = toolOutputStore.process(name, toolCall.id, transportResult)
                StatefulAgentWorkflow.ToolRunResult(processed.toTransportString(), processed is ToolResult.Error, attachments, images)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StatefulAgentWorkflow.ToolRunResult(ToolResult.Error("工具执行失败: ${e.message}", "TOOL_EXECUTION_FAILED").toTransportString(), true)
        }
    }

    internal suspend fun StatefulAgentWorkflow.runToolStream(
        tool: StreamingAgentTool, 
        toolCall: ToolCall,
        context: AgentContext,
        onEvent: suspend (AgentEvent) -> Unit
    ): StatefulAgentWorkflow.ToolRunResult {
        return try {
            // 同 runToolSync：流式工具也可能在主线程收集上下文里被驱动，统一切 IO。
            withContext(Dispatchers.IO) {
                val live = StringBuilder()
                var lastEmitMs = 0L
                var finalResult: ToolResult? = null
                tool.executeStream(toolCall.arguments, context).collect { ev ->
                    when (ev) {
                        is ToolStreamEvent.Progress -> {
                            live.append(ev.chunk).append('\n')
                            if (live.length > StatefulAgentWorkflow.LIVE_TAIL_CHARS) {
                                live.delete(0, live.length - StatefulAgentWorkflow.LIVE_TAIL_CHARS)
                            }
                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs >= StatefulAgentWorkflow.PROGRESS_INTERVAL_MS) {
                                lastEmitMs = now
                                onEvent(AgentEvent.ToolCallProgress(toolCall.id, toolCall.name, live.toString()))
                            }
                        }
                        is ToolStreamEvent.Completed -> finalResult = ev.result
                    }
                }
                val result = finalResult ?: ToolResult.Error("流式工具未返回结果", "MISSING_STREAM_RESULT")
                val processed = toolOutputStore.process(toolCall.name, toolCall.id, result)
                val images = if (result is ToolResult.Success) result.images else emptyList()
                StatefulAgentWorkflow.ToolRunResult(processed.toTransportString(), processed is ToolResult.Error, images = images)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StatefulAgentWorkflow.ToolRunResult(ToolResult.Error("工具执行失败: ${e.message}", "TOOL_EXECUTION_FAILED").toTransportString(), true)
        }
    }

    /** 从回传给模型的展示型工具结果（sendFile / generateImage / editImage）里剥离宿主本地路径（模型只应看到容器路径）。 */
    internal fun StatefulAgentWorkflow.toolResultSuccessData(raw: String): JsonElement? {
        val obj = runCatching { Json.parseToJsonElement(raw) as? JsonObject }.getOrNull() ?: return null
        if ((obj["status"] as? JsonPrimitive)?.contentOrNull != "success") return null
        return obj["data"]
    }

    internal fun StatefulAgentWorkflow.replaceToolResultData(raw: String, data: JsonElement): String {
        val obj = runCatching { Json.parseToJsonElement(raw) as? JsonObject }.getOrNull() ?: return raw
        return JsonObject(obj.toMutableMap().apply { this["data"] = data }).toString()
    }

    internal fun StatefulAgentWorkflow.stripAttachments(result: ToolResult): ToolResult {
        val success = result as? ToolResult.Success ?: return result
        val data = success.data as? JsonObject ?: return result
        val strippedFiles = (data["files"] as? JsonArray)?.map { elem ->
            val obj = elem as? JsonObject ?: return@map elem
            JsonObject(obj.toMutableMap().apply { remove("local_path") })
        } ?: return result
        val strippedData = data.toMutableMap().apply {
            this["files"] = JsonArray(strippedFiles)
            this["files_attached"] = JsonPrimitive(true)
        }
        return ToolResult.Success(JsonObject(strippedData))
    }

    /** 执行插件委托的工具调用（无本地回退），透传 live 输出与进度。 */
    internal suspend fun StatefulAgentWorkflow.runToolDelegate(
        delegation: ToolDelegation,
        runId: String,
        toolCall: ToolCall,
        onEvent: suspend (AgentEvent) -> Unit
    ): StatefulAgentWorkflow.ToolRunResult {
        var lastProgressAt = 0L
        val liveBuffer = StringBuilder()
        return try {
            val result = pluginHookDispatcher.executeDelegatedTool(
                delegation = delegation,
                runId = runId,
                callId = toolCall.id,
                toolName = toolCall.name,
                arguments = JsonObject(toolCall.arguments),
                onProgress = { live ->
                    liveBuffer.append(live).append('\n')
                    if (liveBuffer.length > StatefulAgentWorkflow.LIVE_TAIL_CHARS) {
                        liveBuffer.delete(0, liveBuffer.length - StatefulAgentWorkflow.LIVE_TAIL_CHARS)
                    }
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastProgressAt >= StatefulAgentWorkflow.PROGRESS_INTERVAL_MS) {
                        lastProgressAt = now
                        onEvent(
                            AgentEvent.ToolCallProgress(
                                id = toolCall.id,
                                toolName = toolCall.name,
                                accumulated = liveBuffer.toString()
                            )
                        )
                    }
                }
            )
            val processed = toolOutputStore.process(toolCall.name, toolCall.id, result)
            StatefulAgentWorkflow.ToolRunResult(processed.toTransportString(), processed is ToolResult.Error)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StatefulAgentWorkflow.ToolRunResult(
                ToolResult.Error(
                    appContext.getString(
                        R.string.plugin_delegation_failed,
                        delegation.hook.pluginId,
                        e.message ?: "unknown"
                    ),
                    StatefulAgentWorkflow.PLUGIN_DELEGATION_FAILED
                ).toTransportString(),
                isError = true
            )
        }
    }

    internal suspend fun StatefulAgentWorkflow.requestPermissionIfNeeded(
        tool: AgentTool?,
        callId: String,
        arguments: Map<String, JsonElement>,
        argsPreview: String,
        mode: AgentMode,
        sessionId: String?,
        runId: String,
        scope: String,
        agentName: String?,
        excludedPluginId: String? = null,
        isSub: Boolean = false
    ): StatefulAgentWorkflow.PermissionCheckResult {
        if (tool == null) {
            return StatefulAgentWorkflow.PermissionCheckResult(true)
        }

        // planMode 退出 PLAN 时，后续会有计划审查面板兜底用户决策，
        // 此处权限弹窗冗余，直接放行；进入 PLAN 的方向无后续审查面板，仍走权限弹窗。
        if (tool.name == "planMode" && mode == AgentMode.PLAN) {
            val action = (arguments["action"] as? JsonPrimitive)?.contentOrNull?.trim()?.lowercase()
            if (action == "exit") {
                return StatefulAgentWorkflow.PermissionCheckResult(true)
            }
        }

        val eval = policyEngine.evaluate(tool, tool.name, arguments, mode, taskKey = runId)
        if (eval.verdict == ToolPermissionPolicyEngine.Verdict.DENY) {
            val reason = eval.denyReason ?: "该工具被项目安全规则策略禁止执行"
            val code = if (mode == AgentMode.PLAN) "PLAN_MODE_REJECTED" else "SYSTEM_DENIED"
            return StatefulAgentWorkflow.PermissionCheckResult(false, reason, code)
        }

        if (tool.permissionPolicy == ToolPermissionPolicy.AUTO_APPROVE) {
            return StatefulAgentWorkflow.PermissionCheckResult(true)
        }

        // 子代理（专家模式子弹）无用户交互确认弹窗：白名单内写操作 ASK 自动放行；
        // 高危宿主系统操作（Shizuku）与不可逆删除仍拦截，避免无人确认的越权执行。
        // 手机控制拦截独立于 verdict：即使「始终免确认」把裁决变为 ALLOW，子代理仍不得操作宿主手机。
        if (isSub) {
            if (tool.name == ToolPermissionPolicyEngine.SHIZUKU_TOOL) {
                return StatefulAgentWorkflow.PermissionCheckResult(false, "子代理不允许执行宿主系统操作（Shizuku）", "SYSTEM_DENIED")
            }
            if (tool.name == ToolPermissionPolicyEngine.PHONE_CONTROL_TOOL) {
                return StatefulAgentWorkflow.PermissionCheckResult(false, "子代理不允许操作宿主手机（手机控制）", "SYSTEM_DENIED")
            }
            if (eval.verdict == ToolPermissionPolicyEngine.Verdict.ASK) {
                return StatefulAgentWorkflow.PermissionCheckResult(true)
            }
        }

        return when (eval.verdict) {
            ToolPermissionPolicyEngine.Verdict.ALLOW -> StatefulAgentWorkflow.PermissionCheckResult(true)
            ToolPermissionPolicyEngine.Verdict.DENY -> StatefulAgentWorkflow.PermissionCheckResult(false)
            ToolPermissionPolicyEngine.Verdict.ASK -> {
                // 模式切换仍由本人确认；高危 ASK（Shizuku、elevate、配置修改、
                // 删除子代理、危险 rm）同样进入代审核链。
                if (tool.name != "planMode") {
                    val review = pluginHookDispatcher.reviewPermission(
                        runId = runId,
                        sessionId = sessionId,
                        mode = mode.name,
                        scope = scope,
                        agentName = agentName,
                        callId = callId,
                        toolName = tool.name,
                        arguments = JsonObject(arguments),
                        excludedPluginId = excludedPluginId
                    )
                    when (review.decision) {
                        PermissionReviewDecision.ALLOW -> return StatefulAgentWorkflow.PermissionCheckResult(true)
                        PermissionReviewDecision.DENY -> return StatefulAgentWorkflow.PermissionCheckResult(
                            approved = false,
                            denyReason = review.reason ?: appContext.getString(R.string.plugin_review_denied),
                            errorCode = StatefulAgentWorkflow.PLUGIN_REVIEW_DENIED
                        )
                        PermissionReviewDecision.PASS -> Unit
                    }
                }
                val base = tool.buildPermissionRequest(callId, arguments, argsPreview)
                val request = base.copy(
                    title = eval.askTitle ?: base.title,
                    rememberablePatterns = eval.rememberablePatterns,
                    rememberDisabledReason = eval.rememberDisabledReason,
                    sessionId = sessionId.orEmpty()
                )
                when (permissionManager.awaitApproval(request)) {
                    PermissionChoice.REJECT -> StatefulAgentWorkflow.PermissionCheckResult(false, "用户拒绝执行该工具", "USER_REJECTED")
                    PermissionChoice.ONCE -> {
                        if (tool.name == ToolPermissionPolicyEngine.PHONE_CONTROL_TOOL) {
                            // 手机控制「本任务免确认」：本次确认后，同任务内后续调用不再重复弹窗。
                            policyEngine.markPhoneControlTaskConfirmed(runId)
                        }
                        StatefulAgentWorkflow.PermissionCheckResult(true)
                    }
                    PermissionChoice.ALWAYS -> {
                        if (eval.rememberablePatterns.isNotEmpty()) {
                            policyEngine.remember(tool.name, eval.rememberablePatterns, PermissionScope.PROJECT)
                        }
                        if (tool.name == ToolPermissionPolicyEngine.PHONE_CONTROL_TOOL) {
                            // 手机控制不可记忆为「始终允许」，只记录本次任务已确认（TASK 免确认语义）。
                            policyEngine.markPhoneControlTaskConfirmed(runId)
                        }
                        StatefulAgentWorkflow.PermissionCheckResult(true)
                    }
                }
            }
        }
    }
