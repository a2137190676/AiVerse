package com.aiverse.feature.agent.presentation

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.OpenableColumns
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiverse.MainActivity
import com.aiverse.R
import com.aiverse.feature.agent.domain.session.ExternalSessionObservation
import com.aiverse.core.util.FileLogger
import com.aiverse.core.util.GitIgnoreMatcher
import com.aiverse.core.util.toUserMessage
import com.aiverse.core.util.formatCostUsd
import com.aiverse.feature.agent.data.local.dao.AgentMessageDao
import com.aiverse.feature.agent.domain.checkpoint.CheckpointManager
import com.aiverse.feature.agent.data.local.dao.CheckpointDao
import com.aiverse.feature.agent.data.local.dao.ChatSessionDao
import com.aiverse.feature.agent.data.local.dao.LlmCallRecordDao
import com.aiverse.feature.agent.data.local.dao.TodoItemDao
import com.aiverse.feature.scheduler.data.local.dao.ScheduledTaskDao
import com.aiverse.feature.scheduler.data.local.entity.ScheduledTaskEntity
import com.aiverse.feature.scheduler.domain.model.LogStatus
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.parser.ScheduleParser
import com.aiverse.feature.scheduler.data.repository.ScheduledTaskRepository
import com.aiverse.feature.agent.domain.model.TodoItem
import com.aiverse.feature.agent.data.local.entity.AgentMessageEntity
import com.aiverse.feature.agent.data.local.entity.ChatSessionEntity
import com.aiverse.feature.agent.domain.container.ContainerInitState
import com.aiverse.feature.agent.domain.container.ContainerOsDetector
import com.aiverse.feature.agent.domain.container.LinuxContainerEngine
import com.aiverse.feature.settings.domain.service.ModelCostCalculator
import com.aiverse.feature.settings.domain.repository.AIProviderRepository
import com.aiverse.feature.settings.data.repository.AgentSoundSettingsRepository
import com.aiverse.feature.settings.data.repository.ContainerSettingsRepository
import com.aiverse.feature.settings.data.repository.DefaultModelSettingsRepository
import com.aiverse.feature.settings.data.repository.ExecutionModeHolder
import com.aiverse.feature.settings.data.repository.GeneralSettingsRepository
import com.aiverse.feature.settings.data.repository.KeepaliveSettingsRepository
import com.aiverse.feature.settings.data.repository.LiveNotificationSettingsRepository
import com.aiverse.feature.settings.data.repository.ApprovalNotificationSettingsRepository
import com.aiverse.feature.settings.data.repository.ModelReasoningEffortRepository
import com.aiverse.feature.settings.data.repository.SchedulerToggleRepository
import com.aiverse.feature.settings.data.repository.TtsToggleRepository
import com.aiverse.feature.settings.data.remote.ModelMetadataService
import com.aiverse.feature.agent.domain.model.AgentMessage
import com.aiverse.feature.agent.domain.model.ChatSession
import com.aiverse.feature.agent.domain.model.CONTEXT_COMPACTION_MARKER
import com.aiverse.feature.agent.domain.model.ReasoningEffort
import com.aiverse.feature.agent.domain.model.ServiceTier
import com.aiverse.feature.agent.domain.provider.preferredOnLevel
import com.aiverse.feature.agent.domain.provider.reasoningCapabilityOf
import com.aiverse.feature.agent.domain.provider.reasoningLevelsForUi
import com.aiverse.feature.agent.domain.notification.AgentNotificationCenter
import com.aiverse.feature.agent.domain.notification.AgentNotificationFormatter
import com.aiverse.feature.agent.domain.mcp.McpManager
import com.aiverse.feature.agent.domain.subagent.AgentDefinition
import com.aiverse.feature.agent.domain.subagent.AgentDefinitionRepository
import com.aiverse.feature.agent.domain.subagent.SubAgentEventBus
import com.aiverse.core.watch.FileChangeHub
import com.aiverse.core.watch.asDirtySignal
import com.aiverse.feature.agent.domain.subagent.SubAgentDigester
import com.aiverse.feature.agent.domain.workflow.AgentWorkflow
import com.aiverse.feature.plugins.runtime.PluginChatDisplayService
import com.aiverse.feature.plugins.runtime.PluginObservationEvents
import com.aiverse.feature.terminal.domain.TabFinishedEvent
import com.aiverse.feature.terminal.domain.TerminalKeepaliveService
import com.aiverse.feature.terminal.domain.TerminalSessionManager
import com.aiverse.feature.terminal.domain.TerminalSessionProvider
import com.aiverse.feature.terminal.domain.takeTailLines
import com.aiverse.feature.workspace.data.repository.WorkspaceRepository
import com.aiverse.feature.workspace.domain.FileAccessProvider
import com.aiverse.feature.workspace.domain.RemoteServerPaths
import com.aiverse.feature.workspace.domain.UriPathResolver
import com.aiverse.feature.workspace.domain.WorkspacePathMapper
import com.aiverse.feature.workspace.domain.model.RemoteConnection
import com.aiverse.feature.workspace.domain.model.RemoteProtocol
import com.aiverse.feature.workspace.domain.repository.RemoteRepository
import com.aiverse.feature.agent.domain.tool.PendingToolPermission
import com.aiverse.feature.agent.domain.tool.ToolPermissionManager
import com.aiverse.feature.agent.domain.tool.ToolRegistry
import com.aiverse.feature.agent.domain.tool.mode.PlanApprovalManager
import com.aiverse.feature.agent.domain.tool.question.AskUserQuestionManager
import com.aiverse.feature.agent.domain.tool.picker.AskPickerManager
import com.aiverse.feature.agent.domain.tool.picker.PendingPicker
import com.aiverse.feature.agent.domain.tool.picker.PickerAnswer
import com.aiverse.feature.agent.domain.session.AgentChatRequestBus
import com.aiverse.feature.agent.domain.session.AgentRunStateStore
import com.aiverse.feature.agent.domain.session.SessionUseCase
import com.aiverse.feature.agent.domain.session.SessionSelectionStore
import com.aiverse.feature.agent.domain.session.MessagePersistenceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import com.aiverse.feature.backup.domain.BackupManager
import com.aiverse.feature.agent.domain.command.SlashCommand
import com.aiverse.feature.agent.domain.command.ResultRecord
import com.aiverse.feature.agent.domain.command.TaskResultScope
import com.aiverse.feature.agent.domain.command.collectTaskResults
import com.aiverse.feature.agent.domain.command.encodeTaskResultCard
import com.aiverse.feature.agent.domain.command.SlashCommandRegistry
import com.aiverse.feature.agent.domain.command.SlashCommandRegistry.ResolvedCommand
import com.aiverse.feature.agent.domain.command.SlashNavTarget
import com.aiverse.feature.agent.domain.mention.FileMentionRepository
import com.aiverse.feature.agent.domain.mention.FileMentionState
import com.aiverse.feature.agent.domain.skill.Skill
import com.aiverse.feature.agent.presentation.notification.AgentLiveNotificationManager
import com.aiverse.feature.agent.presentation.notification.AgentApprovalNotificationManager
import com.aiverse.feature.agent.presentation.run.AgentRunManager
import com.aiverse.feature.agent.presentation.run.ReasoningDurationEvent
import com.aiverse.feature.agent.presentation.notification.AgentApprovalNotificationManager.ApprovalKind
import com.aiverse.feature.agent.presentation.component.toolRunningLabelRes
import com.aiverse.feature.agent.presentation.component.formatTokenCount
import com.aiverse.feature.plugins.domain.session.PluginMessageBlock
import com.aiverse.feature.plugins.domain.session.PluginSessionAttachment
import com.aiverse.feature.plugins.domain.session.PluginSessionMessage
import com.aiverse.feature.plugins.domain.session.PluginSessionGroup
import com.aiverse.feature.plugins.domain.session.PluginSessionSummary
import com.aiverse.feature.plugins.presentation.PluginSessionUiMapper
import com.aiverse.feature.plugins.runtime.PluginEventBus
import com.aiverse.feature.plugins.runtime.PluginProviderIds
import com.aiverse.feature.plugins.runtime.PluginRemoteRunManager
import com.aiverse.feature.plugins.runtime.PluginSessionEventBus
import com.aiverse.feature.plugins.runtime.PluginSessionRegistry
import com.aiverse.feature.plugins.runtime.PluginSessionSourceService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream
import java.nio.file.FileAlreadyExistsException
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject
import android.widget.Toast
import android.os.SystemClock
import androidx.core.content.FileProvider
import com.aiverse.core.tts.TtsController
import com.aiverse.feature.agent.data.local.dao.RoleDao
import com.aiverse.feature.settings.domain.model.AIProviderConfig
import com.aiverse.feature.settings.domain.model.BalanceConfig
import com.aiverse.feature.settings.domain.model.ModelMetadata
import com.aiverse.feature.settings.domain.model.ProviderType
import com.aiverse.feature.settings.domain.model.modelMetadataKey
import com.aiverse.feature.settings.data.repository.AppearanceSettingsRepository
import com.aiverse.feature.settings.data.repository.BalanceSettingsRepository
import com.aiverse.feature.settings.data.remote.BalanceFetcher
import com.aiverse.feature.settings.data.repository.DefaultRoleSettingsRepository
import com.aiverse.feature.settings.data.repository.ExecutionMode
import com.aiverse.feature.settings.data.repository.InputBarPrefs
import com.aiverse.feature.settings.data.repository.InputBarSettingsRepository
import com.aiverse.feature.settings.data.repository.StartupSessionMode
import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.model.AgentFileAttachment
import com.aiverse.feature.agent.domain.model.AgentImage
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.domain.model.GoalStatus
import com.aiverse.feature.agent.domain.model.Role
import com.aiverse.feature.agent.domain.notification.AgentNotificationKind
import com.aiverse.feature.agent.domain.notification.NotificationOutcome
import com.aiverse.feature.agent.domain.notification.PendingNotification
import com.aiverse.feature.agent.domain.permission.PermissionChoice
import com.aiverse.feature.agent.domain.permission.ToolPermissionPolicyEngine
import com.aiverse.feature.agent.domain.subagent.SubAgentEvent
import com.aiverse.feature.agent.domain.subagent.SubAgentDigest
import com.aiverse.feature.agent.domain.subagent.SubAgentEventType
import com.aiverse.feature.workspace.domain.FileEntry
import com.aiverse.feature.workspace.domain.isValidFileEntryName
import com.aiverse.feature.agent.domain.workflow.AgentEvent
import com.aiverse.feature.agent.domain.workflow.OptimizeResult
import com.aiverse.feature.agent.domain.repository.InstalledAppRepository
import java.io.BufferedOutputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import com.aiverse.feature.agent.domain.tool.mode.PlanApprovalChoice
import com.aiverse.feature.agent.domain.tool.mode.PlanApprovalRequest
import com.aiverse.feature.agent.domain.tool.question.PendingUserQuestion
import com.aiverse.feature.agent.domain.tool.question.UserQuestionAnswer
import com.aiverse.feature.agent.domain.session.AgentChatRequest
import com.aiverse.feature.agent.domain.command.SlashCommandContext
import com.aiverse.feature.agent.presentation.AgentAttachment
import com.aiverse.feature.agent.presentation.component.BalanceCapsuleState
import com.aiverse.feature.agent.presentation.component.PendingUploadAttachment
import com.aiverse.feature.agent.presentation.component.dedupKey
import com.aiverse.feature.agent.presentation.component.RewindOption
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.merge
import com.aiverse.feature.agent.presentation.run.acknowledgeRenderedAssistant
import com.aiverse.feature.agent.presentation.run.clearContextUsage
import com.aiverse.feature.agent.presentation.run.clearSessionRuntimeState
import com.aiverse.feature.agent.presentation.run.compactSession
import com.aiverse.feature.agent.presentation.run.enqueueAgentRequest
import com.aiverse.feature.agent.presentation.run.hasActiveSessions
import com.aiverse.feature.agent.presentation.run.interjectQueuedRequest
import com.aiverse.feature.agent.presentation.run.isSessionRunning
import com.aiverse.feature.agent.presentation.run.markCommandStarted
import com.aiverse.feature.agent.presentation.run.moveQueuedRequest
import com.aiverse.feature.agent.presentation.run.notifyParentSubAgentStopped
import com.aiverse.feature.agent.presentation.run.onCommandFinished
import com.aiverse.feature.agent.presentation.run.removeQueuedRequest
import com.aiverse.feature.agent.presentation.run.resetGoalEmptyTurns
import com.aiverse.feature.agent.presentation.run.setSelectedLocalSession
import com.aiverse.feature.agent.presentation.run.start
import com.aiverse.feature.agent.presentation.run.stopAgentSession
import com.aiverse.feature.agent.presentation.run.stopAllAgents
import com.aiverse.feature.agent.presentation.run.suspendSessionForRewind
import com.aiverse.feature.agent.presentation.run.updateQueuedRequest

data class ExternalRewindResult(val content: String, val attachments: List<AgentAttachment>)

// 从 AIAgentViewModel 拆出的扩展函数：插件会话生命周期与事件流

    /** 通知所有插件刷新会话列表；失败静默（registry 已写入可展示的错误稳定码）。 */
    internal fun AIAgentViewModel.refreshPluginSessions() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                pluginSessionSourceService.syncDeclaredSources()
                pluginSessionSourceService.requestRefresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FileLogger.w(AIAgentViewModel.TAG, "刷新插件会话失败", e)
            }
        }
    }

    /** 重命名插件会话；插件返回新标题后同步侧栏。 */
    fun AIAgentViewModel.renamePluginSession(session: PluginSessionSummary, title: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                pluginSessionSourceService.renameSession(session.sourceKey, session.sessionId, title.trim())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FileLogger.w(AIAgentViewModel.TAG, "重命名插件会话失败: ${session.id}", e)
            }
        }
    }

    /** 置顶/取消置顶插件会话。 */
    fun AIAgentViewModel.togglePinPluginSession(session: PluginSessionSummary) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                pluginSessionSourceService.pinSession(session.sourceKey, session.sessionId, !session.isPinned)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FileLogger.w(AIAgentViewModel.TAG, "置顶插件会话失败: ${session.id}", e)
            }
        }
    }

    /** 删除插件会话；若正在查看它，先退出到进入前的本地会话。 */
    fun AIAgentViewModel.deletePluginSession(session: PluginSessionSummary) {
        val wasActive = _activePluginSession.value?.id == session.id
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ok = pluginSessionSourceService.deleteSession(session.sourceKey, session.sessionId)
                if (ok) {
                    chatObservationEvents.sessionDeleted(
                        sessionId = session.id,
                        workspacePath = _currentWorkspace.value,
                        external = ExternalSessionObservation(session.pluginId, session.sourceKey)
                    )
                    if (wasActive) {
                        withContext(Dispatchers.Main) { closePluginSession() }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FileLogger.w(AIAgentViewModel.TAG, "删除插件会话失败: ${session.id}", e)
            }
        }
    }

    /** 打开一个插件会话：切到外部 id、拉首页快照；remote+running 时启动远端「仅订阅」跟随。 */
    internal fun AIAgentViewModel.openPluginSession(session: PluginSessionSummary) {
        // 插件之间互切时保留最初进入插件前的本地会话，close 后仍能回到原处。
        val previousSession = _activePluginSession.value
        if (previousSession == null) {
            localSessionIdBeforePlugin = _currentSessionId.value
        } else if (previousSession.id != session.id) {
            val oldDir = pluginAttachmentCacheDir(previousSession, pluginSelectionGeneration)
            viewModelScope.launch(Dispatchers.IO) { oldDir.deleteRecursively() }
        }
        pluginSelectionGeneration += 1
        pluginRawMessages = emptyList()
        pluginLoadJob?.cancel()
        pluginNextCursor = null
        pluginSnapshotRevision = null
        _pluginSessionProviderModel.value = session.providerId?.let {
            PluginProviderIds.idOf(session.pluginId, it)
        } to session.model
        _pluginSessionError.value = null
        _activePluginSession.value = session
        // UI 的 messagesReady 依赖 sessionId == currentSessionId；这里同步指向外部 id。
        // 不走 updateSelectedSessionId：插件会话没有本地 run，不能让 AgentRunManager 把
        // 外部 id 当「选中的本地会话」跟踪（否则本地流式归属会指向一个不存在的会话）。
        _currentSessionId.value = session.id
        viewModelScope.launch {
            chatObservationEvents.sessionSelected(
                previousSession?.id ?: localSessionIdBeforePlugin,
                session.id,
                workspacePath = _currentWorkspace.value,
                external = ExternalSessionObservation(session.pluginId, session.sourceKey)
            )
        }
        _pluginStreaming.value = null
        _pluginMessagesState.value = ChatMessagesState(
            sessionId = session.id,
            messages = emptyList(),
            loaded = false,
            hasMore = false,
            isLoadingMore = true,
            limit = 0
        )
        startPluginStream(session)
        pluginLoadJob = viewModelScope.launch(Dispatchers.IO) {
            pluginRemoteRunManager.reloadPersistedMessages(session)
            loadPluginPage(session, cursor = null, append = false)
            if (_activePluginSession.value?.id == session.id && session.executionMode == "remote" && session.running) {
                pluginRemoteRunManager.start(session, null) {
                    if (_activePluginSession.value?.id == session.id) loadPluginPage(session, null, false)
                }
            }
        }
    }

    /** 关闭插件会话：清空插件消息并恢复进入前的本地会话；之前为空则恢复为 null。 */
    internal fun AIAgentViewModel.closePluginSession() {
        if (_activePluginSession.value == null) return
        clearPluginSessionState(restoreLocalSessionId = true)
    }

    /**
     * 拉取一页插件消息。[append] 为真时把更早的消息 prepend 到现有列表前
     * （顶部上拉懒加载）；为假时整体替换（首次打开 / 发送后刷新）。
     */
    internal suspend fun AIAgentViewModel.loadPluginPage(
        session: PluginSessionSummary,
        cursor: JsonElement?,
        append: Boolean
    ) {
        try {
            val page = withContext(Dispatchers.IO) {
                pluginSessionSourceService.readSession(
                    sourceKey = session.sourceKey,
                    sessionId = session.sessionId,
                    cursor = cursor,
                    maxMessages = AIAgentViewModel.PLUGIN_SESSION_PAGE_SIZE
                )
            }
            if (_activePluginSession.value?.id != session.id) return
            val converted = PluginSessionUiMapper.toUiMessages(page.messages, pluginAttachmentContext(session))
            pluginRawMessages = if (append) page.messages + pluginRawMessages else page.messages
            pluginNextCursor = page.nextCursor
            _pluginMessagesState.update { current ->
                current.copy(
                    sessionId = session.id,
                    messages = if (append) converted + current.messages else converted,
                    loaded = true,
                    hasMore = page.hasMore,
                    isLoadingMore = false,
                    // 作为顶部补载触发信号：即使一页全是不可见项，也要让 limit 变化。
                    limit = current.limit + 1
                )
            }
            pluginRemoteRunManager.retainMessages(session.id, converted.mapTo(HashSet()) { it.id })
            _pluginSessionError.value = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FileLogger.w(AIAgentViewModel.TAG, "读取插件会话失败: ${session.id}", e)
            if (_activePluginSession.value?.id != session.id) return
            _pluginSessionError.value = context.getString(
                R.string.plugin_session_load_failed,
                e.message ?: e.javaClass.simpleName
            )
            // 必须落成 loaded=true，否则 UI 永远停在「加载中」；空列表 + 错误横幅可重试。
            _pluginMessagesState.update { current ->
                if (current.sessionId == session.id) {
                    current.copy(loaded = true, isLoadingMore = false)
                } else {
                    current
                }
            }
        }
    }

    /**
     * 向当前插件会话发送文本：发送串行化，成功后延迟轮询 readSession 刷新消息。
     * 只更新内存快照，不写 Room，也不启动本地 AgentRunManager/workflow。
     */
    internal fun AIAgentViewModel.sendPluginMessage(
        session: PluginSessionSummary,
        rawMessage: String,
        attachments: List<AgentAttachment> = emptyList()
    ) {
        val message = rawMessage.trim()
        // 只带文本时保持原行为；带附件时允许空文本（纯附件消息）。
        if (message.isEmpty() && attachments.isEmpty()) return
        if (attachments.isNotEmpty() && currentSessionRejectsAttachments()) return
        val pluginAttachments = attachments.toPluginSessionAttachments()
        // 纯附件消息没有文本：气泡与远端 prompt 用文件名兜底，避免出现空气泡。
        val displayText = message.ifBlank { pluginAttachments.joinToString(" ") { it.name } }
        val pluginWorkflowId = validPluginWorkflowId(session)
        if (pluginWorkflowId != null) {
            if (pluginRemoteRunManager.states.value[session.id]?.running == true) return
            val workflow = runCatching { workflowRegistry.resolve(pluginWorkflowId) }.getOrNull()
            if (workflow != null) {
                appendOptimisticUserMessage(session, displayText)
                runPluginWorkflowTurn(session, pluginWorkflowId, workflow, message.ifBlank { displayText }, attachments)
                return
            }
        }
        if (session.executionMode == "remote") {
            if (pluginRemoteRunManager.states.value[session.id]?.running == true) return
            appendOptimisticUserMessage(session, displayText)
            pluginRemoteRunManager.start(session, displayText) {
                if (_activePluginSession.value?.id == session.id) loadPluginPage(session, null, false)
            }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _pluginStreaming.value = null
            appendOptimisticUserMessage(session, displayText)
            runCatching { pluginSessionSourceService.followSession(session.sourceKey, session.sessionId) }
            val baseline = _pluginMessagesState.value.messages.size
            val accepted = try {
                pluginSendMutex.withLock {
                    if (_activePluginSession.value?.id != session.id) return@withLock false
                    pluginSessionSourceService.sendMessage(
                        sourceKey = session.sourceKey,
                        sessionId = session.sessionId,
                        message = message,
                        attachments = pluginAttachments
                    )
                    true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FileLogger.w(AIAgentViewModel.TAG, "发送插件会话消息失败: ${session.id}", e)
                if (_activePluginSession.value?.id == session.id) {
                    _pluginSessionError.value = context.getString(
                        R.string.plugin_session_send_failed,
                        e.message ?: e.javaClass.simpleName
                    )
                }
                return@launch
            }
            if (!accepted) return@launch
            _pluginSessionError.value = null
            refreshPluginSessionAfterSend(session, baseline)
        }
    }

    private fun AIAgentViewModel.runPluginWorkflowTurn(
        session: PluginSessionSummary,
        workflowId: String,
        workflow: AgentWorkflow,
        message: String,
        attachments: List<AgentAttachment>
    ) {
        val workspacePath = _currentWorkspace.value
        val history = pluginRawMessages.mapNotNull { raw ->
            val text = raw.blocks.filterIsInstance<PluginMessageBlock.Text>().joinToString("\n") { it.text }
            val reasoning = raw.blocks.filterIsInstance<PluginMessageBlock.Reasoning>().joinToString("\n") { it.text }
            when (raw.role.lowercase()) {
                "user" -> text.takeIf { it.isNotBlank() }?.let { AgentMessage.UserMessage(id = raw.id, content = it) }
                "assistant" -> (text.takeIf { it.isNotBlank() } != null).let {
                    if (it) AgentMessage.AssistantMessage(
                        id = raw.id,
                        content = text,
                        reasoning = reasoning
                    ) else null
                }
                else -> null
            }
        }
        val workflowSupportsAttachments = currentSessionUsesPluginAttachmentWorkflow()
        val effectiveAttachments = if (workflowSupportsAttachments) attachments else emptyList()
        val fileAttachments = effectiveAttachments.map { att ->
            AgentFileAttachment(
                fileName = att.fileName,
                containerPath = att.containerPath,
                localPath = att.localPath,
                mimeType = att.mimeType,
                sizeBytes = att.sizeBytes,
                isImage = att.isImage
            )
        }
        val images = effectiveAttachments.filter { it.isImage }.mapNotNull { att ->
            val localPath = att.localPath.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val bytes = runCatching { java.io.File(localPath).readBytes() }.getOrNull() ?: return@mapNotNull null
            AgentImage(mimeType = att.mimeType, base64Data = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP), path = localPath)
        }
        val providerModel = _pluginSessionProviderModel.value
        val context = AgentContext(
            currentFile = null,
            selectedCode = null,
            projectRoot = workspacePath,
            language = null,
            history = history,
            inputImages = images,
            inputAttachments = fileAttachments,
            providerId = providerModel.first ?: session.providerId?.let { PluginProviderIds.idOf(session.pluginId, it) },
            model = providerModel.second ?: session.model,
            sessionId = session.id,
            mode = session.mode?.let { runCatching { AgentMode.valueOf(it) }.getOrNull() } ?: AgentMode.BUILD,
            reasoningEffort = session.reasoningEffort
        )
        pluginRemoteRunManager.startWorkflow(
            session = session,
            workflow = workflow,
            prompt = message,
            context = context,
            tools = agentRunManager.toolRegistry.getAvailableTools(),
            workflowState = pluginRemoteRunManager.states.value[session.id]?.workflowState,
            onFinished = {}
        )
    }

    private fun AIAgentViewModel.pluginAttachmentContext(session: PluginSessionSummary): PluginSessionUiMapper.AttachmentContext =
        PluginSessionUiMapper.AttachmentContext(
            sourceKey = session.sourceKey,
            pluginId = session.pluginId,
            sessionId = session.id,
            selectionToken = pluginSelectionToken(session),
            readSupported = pluginSessionSourceService.supportsAttachmentRead(session.sourceKey)
        )

    private fun AIAgentViewModel.pluginSelectionToken(session: PluginSessionSummary): String =
        "${session.sourceKey}#${session.pluginId}@${session.pluginVersion}#${session.id}#$pluginSelectionGeneration"

    private fun AIAgentViewModel.pluginAttachmentCacheDir(
        session: PluginSessionSummary,
        generation: Long
    ): File = pluginAttachmentCacheDir(session.sourceKey, session.id, generation.toString())

    private fun AIAgentViewModel.pluginAttachmentCacheDir(
        sourceKey: String,
        sessionId: String,
        selectionToken: String
    ): File {
        val key = UUID.nameUUIDFromBytes("$sourceKey\u0000$sessionId\u0000$selectionToken".toByteArray())
        return File(context.cacheDir, "plugin-session-attachments/$key")
    }

    private fun AIAgentViewModel.loadedPluginAttachmentBlock(attachment: AgentAttachment): PluginMessageBlock.Attachment? {
        val message = pluginRawMessages.firstOrNull { it.id == attachment.externalMessageId } ?: return null
        return message.blocks.filterIsInstance<PluginMessageBlock.Attachment>()
            .firstOrNull { it.id == attachment.externalAttachmentId }
    }

    /** 外部历史附件是否仍属于当前打开的会话与已加载消息；供点击时二次确认。 */
    fun AIAgentViewModel.isExternalAttachmentCurrent(attachment: AgentAttachment): Boolean {
        if (!attachment.hasExternalSource) return false
        val active = _activePluginSession.value ?: return false
        if (active.id != attachment.externalSessionId || active.sourceKey != attachment.externalSourceKey) {
            return false
        }
        if (attachment.externalPluginId != active.pluginId) return false
        if (attachment.externalSelectionToken != pluginSelectionToken(active)) return false
        val registered = pluginSessionRegistry.findSession(active.id) ?: return false
        if (registered.pluginId != attachment.externalPluginId) return false
        val source = pluginSessionSourceService.findSource(active.sourceKey) ?: return false
        if (source.pluginId != attachment.externalPluginId ||
            source.externalHandlers?.readAttachment.isNullOrBlank()
        ) return false
        return loadedPluginAttachmentBlock(attachment) != null
    }

    /**
     * 用户点击外部历史附件后按块回读并落到私有缓存；失败返回 null，由 UI 提示，不写入聊天历史。
     * 每次读取前后都校验会话身份与当前已加载消息块，避免会话 A/B 切换或来源移除后复用旧缓存。
     */
    suspend fun AIAgentViewModel.loadExternalAttachment(attachment: AgentAttachment): File? = withContext(Dispatchers.IO) {
        if (!attachment.hasExternalSource || !isExternalAttachmentCurrent(attachment)) return@withContext null
        val sourceKey = attachment.externalSourceKey ?: return@withContext null
        val pluginId = attachment.externalPluginId ?: return@withContext null
        val sessionId = attachment.externalSessionId ?: return@withContext null
        val messageId = attachment.externalMessageId ?: return@withContext null
        val attachmentId = attachment.externalAttachmentId ?: return@withContext null
        val source = pluginSessionSourceService.findSource(sourceKey) ?: return@withContext null
        if (source.pluginId != pluginId || source.externalHandlers?.readAttachment.isNullOrBlank()) {
            return@withContext null
        }
        val block = loadedPluginAttachmentBlock(attachment) ?: return@withContext null
        val declaredSize = (block.size ?: 0L).takeIf { it > 0L }
            ?: attachment.sizeBytes.takeIf { it > 0L }
        if ((declaredSize ?: 0L) > AIAgentViewModel.MAX_PLUGIN_ATTACHMENT_BYTES) return@withContext null
        val selectionToken = pluginSelectionToken(_activePluginSession.value ?: return@withContext null)
        if (attachment.externalSelectionToken != selectionToken) return@withContext null
        val dir = pluginAttachmentCacheDir(sourceKey, sessionId, selectionToken)
        if (!dir.isDirectory && !dir.mkdirs()) return@withContext null
        val file = File(dir, "attachment-${UUID.randomUUID()}")
        try {
            file.outputStream().use { output ->
                var offset = 0L
                var totalSize = declaredSize ?: 0L
                while (true) {
                    val chunk = pluginSessionSourceService.readAttachment(
                        sourceKey = sourceKey,
                        sessionId = sessionId,
                        messageId = messageId,
                        attachmentId = attachmentId,
                        offset = offset,
                        maxBytes = AIAgentViewModel.PLUGIN_ATTACHMENT_CHUNK_BYTES
                    )
                    if (!isExternalAttachmentCurrent(attachment)) {
                        throw IllegalStateException("plugin session changed")
                    }
                    if (chunk.offset != offset) throw IllegalStateException("attachment offset mismatch")
                    if (chunk.size > AIAgentViewModel.MAX_PLUGIN_ATTACHMENT_BYTES) {
                        throw IllegalStateException("attachment too large")
                    }
                    if (totalSize == 0L) totalSize = chunk.size
                    if (chunk.size > 0L && totalSize != chunk.size) {
                        throw IllegalStateException("attachment size changed")
                    }
                    if (chunk.data.isEmpty() && !chunk.eof) throw IllegalStateException("empty attachment chunk")
                    output.write(chunk.data)
                    offset += chunk.data.size
                    if (offset > AIAgentViewModel.MAX_PLUGIN_ATTACHMENT_BYTES) throw IllegalStateException("attachment too large")
                    if (chunk.eof) {
                        if (offset == 0L) throw IllegalStateException("empty attachment")
                        if (totalSize > 0L && offset != totalSize) {
                            throw IllegalStateException("attachment ended early")
                        }
                        break
                    }
                }
            }
            if (!isExternalAttachmentCurrent(attachment)) {
                file.delete()
                return@withContext null
            }
            val latestSource = pluginSessionSourceService.findSource(sourceKey)
            if (latestSource?.pluginId != pluginId || latestSource.externalHandlers?.readAttachment.isNullOrBlank()) {
                file.delete()
                return@withContext null
            }
            file
        } catch (e: CancellationException) {
            file.delete()
            throw e
        } catch (e: Exception) {
            file.delete()
            FileLogger.w(AIAgentViewModel.TAG, "读取插件会话附件失败: ${attachment.fileName}", e)
            null
        }
    }

    /** 发送时本地乐观插入用户气泡，避免「消息消失」；快照刷新后会被真实消息覆盖。 */
    internal fun AIAgentViewModel.appendOptimisticUserMessage(session: PluginSessionSummary, message: String) {
        if (_activePluginSession.value?.id != session.id) return
        _pluginMessagesState.update { current ->
            current.copy(
                sessionId = session.id,
                loaded = true,
                messages = current.messages + AgentUIMessage(
                    id = "plugin-optimistic-${System.currentTimeMillis()}",
                    role = MessageRole.USER,
                    content = message,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    /** 编辑当前外部插件会话消息的文本块；命中消息时同步更新宿主视图，返回是否命中。 */
    internal fun AIAgentViewModel.editPluginMessage(messageId: String, newContent: String): Boolean {
        val session = _activePluginSession.value ?: return false
        val index = pluginRawMessages.indexOfFirst { it.id == messageId }
        if (index < 0) return false
        val target = pluginRawMessages[index]
        val nextBlocks = ArrayList<PluginMessageBlock>(target.blocks.size + 1)
        var textPlaced = false
        for (block in target.blocks) {
            if (block is PluginMessageBlock.Text) {
                if (!textPlaced) {
                    if (newContent.isNotEmpty()) nextBlocks.add(PluginMessageBlock.Text(newContent))
                    textPlaced = true
                }
            } else {
                nextBlocks.add(block)
            }
        }
        if (!textPlaced && newContent.isNotEmpty()) nextBlocks.add(PluginMessageBlock.Text(newContent))
        val next = pluginRawMessages.toMutableList()
        next[index] = target.copy(blocks = nextBlocks)
        applyLocalPluginMessages(session, next)
        return true
    }

    /** 删除当前外部插件会话的一条消息；删除用户消息时连同后续消息一起移除，返回被移除的消息 id。 */
    internal fun AIAgentViewModel.deletePluginMessage(messageId: String): List<String>? {
        val session = _activePluginSession.value ?: return null
        val index = pluginRawMessages.indexOfFirst { it.id == messageId }
        if (index < 0) return null
        val target = pluginRawMessages[index]
        val isUser = target.role.equals("user", ignoreCase = true)
        val deletedIds = if (isUser) {
            pluginRawMessages.subList(index, pluginRawMessages.size).map { it.id }
        } else {
            listOf(target.id)
        }
        val next = if (isUser) pluginRawMessages.take(index) else pluginRawMessages.filterIndexed { i, _ -> i != index }
        applyLocalPluginMessages(session, next)
        return deletedIds
    }

    /**
     * 回滚当前外部插件会话到指定消息之前：移除目标消息及其后的消息，返回目标消息的文本与附件供输入框回填。
     */
    internal fun AIAgentViewModel.rewindPluginMessage(
        session: PluginSessionSummary,
        messageId: String
    ): ExternalRewindResult? {
        val index = pluginRawMessages.indexOfFirst { it.id == messageId }
        if (index < 0) return null
        val target = pluginRawMessages[index]
        val uiMessage = PluginSessionUiMapper.toUiMessages(
            target,
            pluginAttachmentContext(session)
        ).firstOrNull { it.id == target.id } ?: return null
        applyLocalPluginMessages(session, pluginRawMessages.take(index))
        return ExternalRewindResult(uiMessage.content, uiMessage.attachments)
    }

    private fun AIAgentViewModel.applyLocalPluginMessages(
        session: PluginSessionSummary,
        messages: List<PluginSessionMessage>
    ) {
        pluginRawMessages = messages
        val converted = PluginSessionUiMapper.toUiMessages(messages, pluginAttachmentContext(session))
        _pluginMessagesState.value = _pluginMessagesState.value.copy(
            sessionId = session.id,
            messages = converted,
            loaded = true
        )
        pluginRemoteRunManager.retainMessages(session.id, converted.mapTo(HashSet()) { it.id })
    }

    /** 订阅当前插件会话的实时事件（插件 session/follow 推送）。 */
    internal fun AIAgentViewModel.startPluginStream(session: PluginSessionSummary) {
        stopPluginStream()
        pluginSessionRegistry.clearThinking(session.id)
        pluginStreamSessionId = session.sessionId
        pluginStreamSourceKey = session.sourceKey
        pluginGenericEventJob = viewModelScope.launch {
            pluginSessionEventBus.events.collect { event ->
                if (event.sessionId == session.id && _activePluginSession.value?.id == session.id) {
                    handleGenericPluginEvent(session, event.payload)
                }
            }
        }
        pluginEventUnsubscribe = pluginEventBus.subscribe(session.pluginId) { event ->
            handlePluginStreamEvent(session, event)
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { pluginSessionSourceService.followSession(session.sourceKey, session.sessionId) }
        }
    }

    internal fun AIAgentViewModel.stopPluginStream() {
        pluginGenericEventJob?.cancel()
        pluginGenericEventJob = null
        pluginEventUnsubscribe?.invoke()
        pluginEventUnsubscribe = null
        _activePluginSession.value?.let { pluginSessionRegistry.clearThinking(it.id) }
        val sourceKey = pluginStreamSourceKey
        val sessionId = pluginStreamSessionId
        pluginStreamSessionId = null
        pluginStreamSourceKey = null
        _pluginStreaming.value = null
        if (sourceKey != null && sessionId != null) {
            viewModelScope.launch(Dispatchers.IO) {
                runCatching { pluginSessionSourceService.unfollowSession(sourceKey, sessionId) }
            }
        }
    }

    /** sessionSource.setThinking / snapshot / message / tool-* / turn-end 等宿主主动推送。 */
    internal fun AIAgentViewModel.handleGenericPluginEvent(session: PluginSessionSummary, event: JsonObject) {
        val revision = event["revision"]?.jsonPrimitive?.longOrNull
        if (revision != null && pluginSnapshotRevision?.let { revision < it } == true) return
        when (event["type"]?.jsonPrimitive?.contentOrNull) {
            "snapshot" -> {
                val page = event["page"] as? JsonObject ?: return
                val parsed = pluginSessionSourceService.parsePage(page, session.sessionId)
                pluginSessionSourceService.registerWatchAttachments(
                    session.sourceKey,
                    session.sessionId,
                    parsed.messages
                )
                pluginRawMessages = parsed.messages
                val messages = PluginSessionUiMapper.toUiMessages(parsed.messages, pluginAttachmentContext(session))
                pluginNextCursor = parsed.nextCursor
                pluginSnapshotRevision = revision ?: pluginSnapshotRevision
                _pluginMessagesState.update {
                    it.copy(messages = messages, loaded = true, hasMore = parsed.hasMore, isLoadingMore = false)
                }
                pluginRemoteRunManager.retainMessages(session.id, messages.mapTo(HashSet()) { it.id })
            }
            "message" -> {
                val parsed = pluginSessionSourceService.parseMessage(event["message"] as? JsonObject) ?: return
                pluginSessionSourceService.registerWatchAttachments(
                    session.sourceKey,
                    session.sessionId,
                    listOf(parsed)
                )
                val existingRawIndex = pluginRawMessages.indexOfFirst { it.id == parsed.id }
                pluginRawMessages = if (existingRawIndex >= 0) {
                    pluginRawMessages.toMutableList().also { it[existingRawIndex] = parsed }
                } else {
                    pluginRawMessages + parsed
                }
                val messages = PluginSessionUiMapper.toUiMessages(parsed, pluginAttachmentContext(session))
                val ids = messages.mapTo(HashSet()) { it.id }
                _pluginMessagesState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot {
                            it.id in ids ||
                                (it.id.startsWith("plugin-optimistic-") && parsed.role == "user")
                        } + messages
                    )
                }
                pluginRemoteRunManager.retainMessages(
                    session.id,
                    _pluginMessagesState.value.messages.mapTo(HashSet()) { it.id }
                )
            }
            "tool-start", "tool-output", "tool-end" -> {
                val callId = event["callId"]?.jsonPrimitive?.contentOrNull ?: return
                val type = event["type"]?.jsonPrimitive?.contentOrNull
                val previous = pluginRemoteRunManager.states.value[session.id]?.tools?.get(callId)
                val name = event["name"]?.jsonPrimitive?.contentOrNull ?: previous?.toolName.orEmpty()
                val input = event["input"]?.let {
                    if (it is kotlinx.serialization.json.JsonPrimitive) it.contentOrNull else it.toString()
                } ?: previous?.toolArgs.orEmpty()
                val output = event["output"]?.let {
                    if (it is kotlinx.serialization.json.JsonPrimitive) it.contentOrNull else it.toString()
                }.orEmpty()
                val messageId = "remote-tool-$callId"
                val message = AgentUIMessage(
                    id = messageId, role = MessageRole.TOOL, content = output,
                    toolName = name, toolArgs = input,
                    isError = event["isError"]?.jsonPrimitive?.booleanOrNull == true
                )
                _pluginMessagesState.update { state ->
                    val index = state.messages.indexOfFirst { it.id == messageId }
                    state.copy(
                        messages = if (index < 0) state.messages + message
                        else state.messages.toMutableList().also { it[index] = message }
                    )
                }
                pluginRemoteRunManager.updateTool(
                    session.id, callId,
                    if (type == "tool-end") null else RunningToolOutput(messageId, output, name, input)
                )
            }
            "turn-end" -> {
                if (session.executionMode != "remote") reloadPluginSnapshot(session, true)
            }
        }
    }

    /** 插件进程透传的 `ds-harness.session` 实时流事件（仅「插件会话」面板消费）。 */
    internal fun AIAgentViewModel.handlePluginStreamEvent(session: PluginSessionSummary, event: JsonObject) {
        if (_activePluginSession.value?.id != session.id) return
        if (event["name"]?.jsonPrimitive?.contentOrNull != "ds-harness.session") return
        val payload = event["payload"] as? JsonObject ?: return
        val sid = payload["sessionId"]?.jsonPrimitive?.contentOrNull ?: return
        if (sid != session.sessionId) return
        when (payload["type"]?.jsonPrimitive?.contentOrNull) {
            "start" -> {
                pluginSessionRegistry.clearThinking(session.id)
                _pluginStreaming.value = PluginStreaming(sessionId = sid, active = true)
            }
            "chunk" -> {
                pluginSessionRegistry.clearThinking(session.id)
                val part = payload["part"]?.jsonPrimitive?.contentOrNull ?: "text"
                val text = payload["text"]?.jsonPrimitive?.contentOrNull ?: return
                _pluginStreaming.update { prev ->
                    val cur = prev?.takeIf { it.sessionId == sid && it.active }
                        ?: PluginStreaming(sessionId = sid, active = true)
                    if (part == "reasoning") cur.copy(reasoning = cur.reasoning + text)
                    else cur.copy(text = cur.text + text)
                }
            }
            "message" -> reloadPluginSnapshot(session, clearStreaming = false)
            "done" -> {
                pluginSessionRegistry.clearThinking(session.id)
                reloadPluginSnapshot(session, clearStreaming = true)
            }
        }
    }

    /** 事件驱动刷新快照（最终消息落库后以快照为准）。 */
    internal fun AIAgentViewModel.reloadPluginSnapshot(session: PluginSessionSummary, clearStreaming: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            loadPluginPage(session, cursor = null, append = false)
            if (_activePluginSession.value?.id == session.id && clearStreaming) {
                _pluginStreaming.value = null
            }
        }
    }

    /**
     * 发送后的刷新：插件 sendMessage 只代表入队，先等一拍再 readSession 取用户消息/回答。
     * 若远端仍在 running 则短轮询几次；会话已关闭或切走立即停止，不回写任何本地表。
     */
    internal suspend fun AIAgentViewModel.refreshPluginSessionAfterSend(
        session: PluginSessionSummary,
        baselineMessageCount: Int
    ) {
        delay(AIAgentViewModel.PLUGIN_SEND_REFRESH_DELAY_MS)
        for (attempt in 0 until AIAgentViewModel.PLUGIN_SEND_REFRESH_ATTEMPTS) {
            if (_activePluginSession.value?.id != session.id) return
            try {
                val page = withContext(Dispatchers.IO) {
                    pluginSessionSourceService.readSession(
                        sourceKey = session.sourceKey,
                        sessionId = session.sessionId,
                        cursor = null,
                        maxMessages = AIAgentViewModel.PLUGIN_SESSION_PAGE_SIZE
                    )
                }
                if (_activePluginSession.value?.id != session.id) return
                val converted = PluginSessionUiMapper.toUiMessages(page.messages, pluginAttachmentContext(session))
                pluginRawMessages = page.messages
                pluginNextCursor = page.nextCursor
                _pluginMessagesState.update { current ->
                    current.copy(
                        sessionId = session.id,
                        messages = converted,
                        loaded = true,
                        hasMore = page.hasMore,
                        isLoadingMore = false,
                        limit = current.limit + 1
                    )
                }
                _pluginSessionError.value = null
                // 远端已不在运行且消息有增长，说明本轮回答已落到快照，停止轮询。
                if (page.status != AIAgentViewModel.PLUGIN_STATUS_RUNNING && converted.size > baselineMessageCount) return
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FileLogger.w(AIAgentViewModel.TAG, "刷新插件会话消息失败: ${session.id}", e)
                if (_activePluginSession.value?.id != session.id) return
                _pluginSessionError.value = context.getString(
                    R.string.plugin_session_refresh_failed,
                    e.message ?: e.javaClass.simpleName
                )
            }
            if (attempt < AIAgentViewModel.PLUGIN_SEND_REFRESH_ATTEMPTS - 1) delay(AIAgentViewModel.PLUGIN_SEND_POLL_INTERVAL_MS)
        }
    }

    /**
     * 清空插件会话状态。[restoreLocalSessionId] 为真时把 currentSessionId 回退到
     * 进入插件前的本地会话（null 就恢复 null）；本地切换场景由调用方随后写入目标 id。
     */
    internal fun AIAgentViewModel.clearPluginSessionState(restoreLocalSessionId: Boolean) {
        val previousLocalSessionId = localSessionIdBeforePlugin
        _activePluginSession.value?.let { session ->
            val dir = pluginAttachmentCacheDir(session, pluginSelectionGeneration)
            viewModelScope.launch(Dispatchers.IO) { dir.deleteRecursively() }
        }
        pluginLoadJob?.cancel()
        pluginLoadJob = null
        stopPluginStream()
        _activePluginSession.value = null
        _pluginMessagesState.value = ChatMessagesState(null, emptyList(), loaded = false)
        _pluginSessionError.value = null
        _pluginSessionProviderModel.value = null to null
        pluginNextCursor = null
        pluginRawMessages = emptyList()
        localSessionIdBeforePlugin = null
        if (restoreLocalSessionId) {
            updateSelectedSessionId(previousLocalSessionId)
        }
    }

    /** 本地会话切换前调用：有插件会话先退出，避免残留的插件状态遮住本地消息。 */
    internal fun AIAgentViewModel.leavePluginSessionForLocalSwitch() {
        if (_activePluginSession.value != null) {
            clearPluginSessionState(restoreLocalSessionId = true)
        }
    }
