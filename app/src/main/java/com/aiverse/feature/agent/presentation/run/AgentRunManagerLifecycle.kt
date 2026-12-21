package com.aiverse.feature.agent.presentation.run

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.aiverse.MainActivity
import com.aiverse.R
import com.aiverse.core.util.FileLogger
import com.aiverse.core.util.toUserMessage
import com.aiverse.feature.agent.data.local.dao.AgentMessageDao
import com.aiverse.feature.agent.data.local.dao.ChatSessionDao
import com.aiverse.feature.agent.domain.checkpoint.CheckpointManager
import com.aiverse.feature.agent.domain.container.LinuxContainerEngine
import com.aiverse.feature.agent.data.local.dao.RoleDao
import com.aiverse.feature.agent.domain.model.Role
import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.model.AgentFileAttachment
import com.aiverse.feature.agent.domain.model.AgentImage
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.domain.model.GoalStatus
import com.aiverse.feature.agent.domain.notification.AgentNotificationCenter
import com.aiverse.feature.agent.domain.notification.AgentNotificationFormatter
import com.aiverse.feature.agent.domain.notification.AgentNotificationKind
import com.aiverse.feature.agent.domain.notification.NotificationOutcome
import com.aiverse.feature.agent.domain.notification.PendingNotification
import com.aiverse.feature.agent.domain.subagent.AgentDefinition
import com.aiverse.feature.agent.domain.subagent.AgentDefinitionRepository
import com.aiverse.feature.agent.domain.subagent.SubAgentDigest
import com.aiverse.feature.agent.domain.subagent.SubAgentDigester
import com.aiverse.feature.agent.domain.subagent.SubAgentEvent
import com.aiverse.feature.agent.domain.subagent.SubAgentEventBus
import com.aiverse.feature.agent.domain.subagent.SubAgentEventType
import com.aiverse.feature.agent.domain.session.AgentChatRequest
import com.aiverse.feature.agent.domain.session.AgentChatRequestBus
import com.aiverse.feature.agent.domain.session.AgentRunStateStore
import com.aiverse.feature.agent.domain.session.MessagePersistenceUseCase
import com.aiverse.feature.agent.domain.session.SessionUseCase
import com.aiverse.feature.agent.domain.tool.ToolPermissionManager
import com.aiverse.feature.agent.domain.tool.ToolRegistry
import com.aiverse.feature.agent.domain.tool.mode.PlanApprovalManager
import com.aiverse.feature.agent.domain.tool.question.AskUserQuestionManager
import com.aiverse.feature.agent.domain.workflow.AgentEvent
import com.aiverse.feature.agent.domain.workflow.AgentWorkflow
import com.aiverse.feature.agent.domain.workflow.AgentWorkflowRegistry
import com.aiverse.feature.agent.presentation.AgentAttachment
import com.aiverse.feature.agent.presentation.AgentUIState
import com.aiverse.feature.agent.presentation.BACKGROUND_NOTIFICATION_PREFIX
import com.aiverse.feature.agent.presentation.COMPACTION_FAILURE_TOOL_NAME
import com.aiverse.feature.agent.presentation.KeySwitchState
import com.aiverse.feature.agent.presentation.LlmCallEvent
import com.aiverse.feature.agent.presentation.MessageRole
import com.aiverse.feature.agent.presentation.WorkflowStatus
import com.aiverse.feature.agent.presentation.hasVisibleContent
import com.aiverse.feature.agent.presentation.QueuedRequest
import com.aiverse.feature.agent.presentation.RequestQueueState
import com.aiverse.feature.agent.presentation.RetryState
import com.aiverse.feature.agent.presentation.RunningToolOutput
import com.aiverse.feature.agent.presentation.StreamingAssistantMessage
import com.aiverse.feature.agent.presentation.SubAgentCardState
import com.aiverse.feature.agent.presentation.SubAgentCardStatus
import com.aiverse.feature.agent.presentation.notification.AgentApprovalNotificationManager
import com.aiverse.feature.agent.presentation.notification.AgentApprovalNotificationManager.ApprovalKind
import com.aiverse.feature.agent.presentation.notification.AgentLiveNotificationManager
import com.aiverse.feature.agent.presentation.component.toolRunningLabelRes
import com.aiverse.feature.settings.data.repository.AgentSoundSettingsRepository
import com.aiverse.feature.settings.data.repository.ApprovalNotificationSettingsRepository
import com.aiverse.feature.settings.data.repository.DefaultModelSettingsRepository
import com.aiverse.feature.settings.data.repository.GeneralSettingsRepository
import com.aiverse.feature.settings.data.repository.LiveNotificationSettingsRepository
import com.aiverse.feature.terminal.domain.TabFinishedEvent
import com.aiverse.feature.terminal.domain.TerminalKeepaliveService
import com.aiverse.feature.terminal.domain.TerminalSessionProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// 从 AgentRunManager 拆出的扩展函数：运行状态、启动与保活通知

    /** 按会话当前绑定的 workflowId 解析工作流；插件停用或找不到时回退内置工作流。 */
    internal suspend fun AgentRunManager.workflowForSession(sessionId: String): AgentWorkflow {
        val workflowId = runCatching { sessionUseCase.getSessionById(sessionId)?.workflowId }.getOrNull()
        return runCatching { workflowRegistry.resolve(workflowId) }.getOrDefault(workflowRegistry.resolve(null))
    }

    internal fun AgentRunManager.acknowledgeRenderedAssistant(sessionId: String, messageId: String) {
        streamingAssistantStore.acknowledgeRenderedAssistant(sessionId, messageId)
    }

    internal fun AgentRunManager.setSelectedLocalSession(ownerToken: Any, sessionId: String?) {
        streamingAssistantStore.setSelectedSession(ownerToken, sessionId)
    }

    internal fun AgentRunManager.started(sessionId: String) = agentRunStateStore.started(sessionId)

    internal fun AgentRunManager.isSessionRunning(sessionId: String): Boolean = sessionJobs[sessionId]?.isActive == true

    /**
     * 会话是否被占用：job 尚未结束（含已取消但仍在收尾的真空期），或正在执行命令（压缩、斜杠命令）。
     * 用 isCompleted 而不是 isActive：cancel() 后 isActive 立即变 false，但 finally 尚未跑完。
     */
    internal fun AgentRunManager.isSessionBusy(sessionId: String): Boolean =
        sessionJobs[sessionId]?.isCompleted == false || sessionId in _runningCommandSessions.value

    internal fun AgentRunManager.hasActiveSessions(sessionIds: Collection<String>): Boolean =
        sessionIds.any { sessionJobs[it]?.isActive == true }

    internal fun AgentRunManager.activeSessionIds(): Set<String> = sessionJobs.filterValues { it.isActive }.keys

    /** 进程启动时拉起订阅；重复调用幂等。 */
    internal fun AgentRunManager.start() {
        if (started) return
        started = true
        agentChatRequestBus.attach(chatRequestConsumerId)
        scope.launch {
            try {
                while (true) {
                    val request = agentChatRequestBus.receive()
                    try {
                        handleAgentChatRequest(request)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        FileLogger.w(AgentRunManager.TAG, "处理插件会话请求失败: $request", e)
                    }
                }
            } finally {
                agentChatRequestBus.detach(chatRequestConsumerId)
            }
        }

        scope.launch {
            terminalSessionProvider.tabFinishedEvents.collect { event ->
                handleBackgroundCommandFinished(event)
            }
        }

        scope.launch {
            liveNotificationSettings.enabledFlow.collectLatest { enabled ->
                if (!enabled) agentLiveNotificationManager.dismiss()
            }
        }

        scope.launch {
            approvalNotificationSettings.enabledFlow.collectLatest { enabled ->
                if (!enabled) agentApprovalNotificationManager.dismiss()
            }
        }

        scope.launch {
            combine(
                toolPermissionManager.awaitingSessionIds,
                askUserQuestionManager.pendingQuestion,
                planApprovalManager.pendingApproval,
                toolPermissionManager.pendingRequest
            ) { awaiting, question, plan, permission ->
                val labels = LinkedHashMap<String, Triple<Int, ApprovalKind, String?>>()
                awaiting.forEach {
                    labels[it] = Triple(
                        R.string.notification_approval_label_permission,
                        ApprovalKind.PERMISSION,
                        permission?.takeIf { request -> request.sessionId == it }?.id
                    )
                }
                question?.sessionId?.takeIf { it.isNotBlank() }?.let {
                    labels.putIfAbsent(
                        it,
                        Triple(R.string.notification_approval_label_question, ApprovalKind.QUESTION, null)
                    )
                }
                plan?.sessionId?.takeIf { it.isNotBlank() }?.let {
                    labels.putIfAbsent(it, Triple(R.string.notification_approval_label_plan, ApprovalKind.PLAN, plan.id))
                }
                labels
            }.collect { labels ->
                val pending = labels.mapNotNull { (sid, info) ->
                    val session = sessionUseCase.getSessionById(sid) ?: return@mapNotNull null
                    AgentApprovalNotificationManager.PendingApproval(
                        sessionId = sid,
                        sessionTitle = session.title.ifBlank { context.getString(R.string.chat_default_session_title) },
                        label = context.getString(info.first),
                        kind = info.second,
                        requestId = info.third
                    )
                }
                agentApprovalNotificationManager.update(pending)
            }
        }

        scope.launch {
            combine(
                _agentStates,
                _runningTools,
                _preparingTools,
                _compactingSessions,
                approvalSessionIds()
            ) { states, tools, preparing, compacting, approvals ->
                states.filterValues { it is AgentUIState.Loading || it is AgentUIState.Streaming }
                    .keys
                    .associateWith { sid ->
                        val runningTool = tools[sid]?.values?.lastOrNull()?.takeIf { it.toolName.isNotBlank() }
                        val toolName = runningTool?.toolName ?: preparing[sid]
                        when {
                            sid in approvals -> context.getString(R.string.notification_approval_needed)
                            toolName != null -> context.getString(
                                toolRunningLabelRes(toolName, runningTool?.toolArgs)
                            )
                            compacting[sid] == true -> context.getString(R.string.chat_compressing_context)
                            else -> context.getString(R.string.chat_status_thinking)
                        }
                    }
            }.debounce(500)
                .collect { statusMap ->
                    val running = statusMap.mapNotNull { (sid, label) ->
                        val session = sessionUseCase.getSessionById(sid) ?: return@mapNotNull null
                        if (session.parentId != null) return@mapNotNull null
                        AgentLiveNotificationManager.RunningSession(
                            sessionId = sid,
                            title = session.title.ifBlank { context.getString(R.string.chat_default_session_title) },
                            statusLabel = label
                        )
                    }
                    agentLiveNotificationManager.update(running)
                }
        }

        scope.launch {
            subAgentEventBus.events.collect { event ->
                when (event.type) {
                    SubAgentEventType.SPAWNED -> {
                        markSubAgentRunning(event.subSessionId, event.parentSessionId)
                        spawnSubAgentWorkflow(event)
                    }
                    SubAgentEventType.STOPPED -> {
                        markSubAgentFinished(event.subSessionId, SubAgentCardStatus.STOPPED)
                        stopAgentSession(event.subSessionId)
                    }
                    SubAgentEventType.DELETED -> {
                        markSubAgentFinished(event.subSessionId, SubAgentCardStatus.STOPPED)
                        clearSessionRuntimeState(event.subSessionId)
                    }
                    SubAgentEventType.COMPLETED, SubAgentEventType.FAILED -> {
                        enqueueSubAgentNotification(event)
                    }
                    SubAgentEventType.MESSAGE_FROM_PARENT -> deliverMessageToSubAgent(event)
                    SubAgentEventType.MESSAGE_FROM_SUB -> deliverMessageToParent(event)
                    SubAgentEventType.MESSAGE_FROM_PEER -> deliverMessageToPeer(event)
                }
            }
        }
    }

    internal fun AgentRunManager.approvalSessionIds(): Flow<Set<String>> = combine(
        toolPermissionManager.awaitingSessionIds,
        askUserQuestionManager.pendingQuestion,
        planApprovalManager.pendingApproval
    ) { awaiting, question, plan ->
        buildSet {
            addAll(awaiting)
            question?.sessionId?.takeIf { it.isNotBlank() }?.let { add(it) }
            plan?.sessionId?.takeIf { it.isNotBlank() }?.let { add(it) }
        }
    }

    internal fun AgentRunManager.setAgentState(sessionId: String, state: AgentUIState) {
        _agentStates.update { it + (sessionId to state) }
    }

    internal fun AgentRunManager.describeFailure(event: AgentEvent.Failed): String {
        val localized = when (event.reasonCode) {
            "refusal", "SAFETY", "PROHIBITED_CONTENT", "BLOCKLIST", "SPII" ->
                context.getString(R.string.agent_stop_refusal)
            "model_context_window_exceeded" -> context.getString(R.string.agent_stop_context_exceeded)
            "input_budget_exceeded" -> context.getString(R.string.agent_input_budget_exceeded)
            else -> null
        }
        // 400 且报错指向思考档位（如 `reasoning_effort` / `thinking` 值不被支持）时给出可操作的指引，
        // 而不是把裸 invalid request 抛给用户。窄匹配：必须同时命中「思考参数关键词」+「不被接受」语义，
        // 普通 invalid request（字段名不带思考关键词）不会误标。
            ?: event.error.takeIf { isReasoningLevelRejection(it) }?.let {
                context.getString(R.string.chat_reasoning_invalid_request_hint)
            }
        return localized ?: event.error
    }

    /**
     * 错误文案是否在说「思考档位不被该模型支持」：思考参数关键词 + 不被接受语义同时命中才算。
     * 只匹配英文原文关键词（服务端 400 文案），不做模糊推断，避免把无关 400 标成档位问题。
     */
    internal fun AgentRunManager.isReasoningLevelRejection(message: String): Boolean {
        val m = message.lowercase()
        val mentionsReasoningParam = AgentRunManager.REASONING_PARAM_KEYWORDS.any { it in m }
        val saysUnsupported = AgentRunManager.REJECTION_KEYWORDS.any { it in m }
        return mentionsReasoningParam && saysUnsupported
    }

    internal fun AgentRunManager.setRunningTool(sessionId: String, msgId: String, tool: RunningToolOutput) {
        _runningTools.update { all ->
            all + (sessionId to ((all[sessionId] ?: emptyMap()) + (msgId to tool)))
        }
    }

    internal fun AgentRunManager.removeRunningTool(sessionId: String, msgId: String) {
        _runningTools.update { all ->
            val sessionTools = all[sessionId] ?: return@update all
            val updated = sessionTools - msgId
            if (updated.isEmpty()) all - sessionId else all + (sessionId to updated)
        }
    }

    internal fun AgentRunManager.setPreparingTool(sessionId: String, toolName: String?) {
        _preparingTools.update { current ->
            when {
                toolName == null -> if (current.containsKey(sessionId)) current - sessionId else current
                current[sessionId] != toolName -> current + (sessionId to toolName)
                else -> current
            }
        }
    }

    internal fun AgentRunManager.setCompacting(sessionId: String, compacting: Boolean) {
        _compactingSessions.update { if (compacting) it + (sessionId to true) else it - sessionId }
    }

    internal fun AgentRunManager.updateStreamingAssistant(
        sessionId: String,
        messageId: String,
        transform: (StreamingAssistantMessage) -> StreamingAssistantMessage
    ) {
        streamingAssistantStore.update(sessionId, messageId, transform)
    }

    internal fun AgentRunManager.clearStreamingAssistant(sessionId: String, keepSettled: Boolean = false) {
        streamingAssistantStore.clear(sessionId, keepSettled)
    }

    internal fun AgentRunManager.setRetryState(sessionId: String, state: RetryState?) {
        _retryStates.update { if (state == null) it - sessionId else it + (sessionId to state) }
    }

    internal fun AgentRunManager.setRequestQueueState(sessionId: String, state: RequestQueueState?) {
        _requestQueueStates.update { if (state == null) it - sessionId else it + (sessionId to state) }
    }

    internal fun AgentRunManager.setKeySwitchState(sessionId: String, state: KeySwitchState?) {
        _keySwitchStates.update { if (state == null) it - sessionId else it + (sessionId to state) }
    }

    internal fun AgentRunManager.acquireKeepalive() {
        synchronized(keepaliveHoldLock) {
            // 服务未运行说明上次登记被后台启动限制拒绝或在进程重启后丢失，重发即可补上。
            if (!keepaliveSessionHeld || !TerminalKeepaliveService.isRunning(context)) {
                keepaliveSessionHeld = true
                TerminalKeepaliveService.startSession(context, AgentRunManager.KEEPALIVE_SESSION_KEY)
            }
        }
        if (!wakeLock.isHeld) {
            runCatching { wakeLock.acquire(AgentRunManager.KEEPALIVE_TIMEOUT_MS) }
                .onFailure { FileLogger.e(AgentRunManager.TAG, "acquire wakeLock failed", it) }
        }
        startWakeLockRenewal()
    }

    internal fun AgentRunManager.releaseKeepalive() {
        wakeLockRenewJob?.cancel()
        wakeLockRenewJob = null
        if (wakeLock.isHeld) {
            runCatching { wakeLock.release() }
                .onFailure { FileLogger.e(AgentRunManager.TAG, "release wakeLock failed", it) }
        }
        synchronized(keepaliveHoldLock) {
            if (keepaliveSessionHeld) {
                keepaliveSessionHeld = false
                TerminalKeepaliveService.stopSession(context, AgentRunManager.KEEPALIVE_SESSION_KEY)
            }
        }
    }

    internal fun AgentRunManager.startWakeLockRenewal() {
        if (wakeLockRenewJob?.isActive == true) return
        wakeLockRenewJob = scope.launch {
            while (isActive) {
                delay(AgentRunManager.KEEPALIVE_TIMEOUT_MS - AgentRunManager.WAKE_LOCK_RENEW_MARGIN_MS)
                if (activeSessionIds().isEmpty()) break
                runCatching { wakeLock.acquire(AgentRunManager.KEEPALIVE_TIMEOUT_MS) }
                    .onFailure { FileLogger.e(AgentRunManager.TAG, "renew wakeLock failed", it) }
            }
        }
    }

    internal fun AgentRunManager.showAgentCompletedNotification(userRequest: String) {
        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, AgentRunManager.AGENT_COMPLETE_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(context.getString(R.string.agent_complete_notification_title))
            .setContentText(agentCompleteNotificationBody(userRequest))
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(AgentRunManager.AGENT_COMPLETE_NOTIFICATION_ID, notification)
        }.onFailure { FileLogger.e(AgentRunManager.TAG, "发送 agent 完成通知失败", it) }
    }

    internal fun AgentRunManager.agentCompleteNotificationBody(userRequest: String): String {
        if (userRequest.startsWith(BACKGROUND_NOTIFICATION_PREFIX)) {
            val titles = AgentRunManager.TASK_NOTIFICATION_TITLE_REGEX.findAll(userRequest)
                .map { it.groupValues[1] }
                .filter { it.isNotBlank() }
                .toList()
            return when {
                titles.isEmpty() -> context.getString(R.string.agent_complete_notification_body)
                titles.size == 1 -> context.getString(
                    R.string.agent_complete_notification_background_body, titles.first()
                )
                else -> context.getString(
                    R.string.agent_complete_notification_background_multi_body, titles.size
                )
            }
        }
        return userRequest.ifBlank { context.getString(R.string.agent_complete_notification_body) }
    }
