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
import com.aiverse.feature.plugins.domain.session.PluginSessionAttachment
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

// 从 AIAgentViewModel 拆出的扩展函数：Markdown 导出、定时任务与 Goal

    /**
     * 导出当前会话为 Markdown 文本（用户/助手/工具分行、含时间戳与附件名）。
     * 供「导出对话」按钮使用：从数据库读取全量消息，不走内存态（避免分页截断）。
     */
    internal fun AIAgentViewModel.buildSessionMarkdown(sessionId: String, onResult: (String) -> Unit) = viewModelScope.launch {
        val md = withContext(Dispatchers.IO) {
            val session = chatSessionDao.getById(sessionId)
            val title = session?.title?.takeIf { it.isNotBlank() } ?: "AiVerse 会话"
            val messages = agentMessageDao.getMessagesBySessionOnce(sessionId)
            val fmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            buildString {
                append("# ").append(title).append("\n\n")
                append("> 由 AiVerse 导出 · 共 ").append(messages.size).append(" 条消息\n\n")
                append("---\n\n")
                for (m in messages) {
                    if (m.isCompactionMarker) {
                        append("> *上下文已压缩*\n\n")
                        continue
                    }
                    if (m.isContextSummary) {
                        append("> *上下文摘要*\n\n")
                        continue
                    }
                    val role = when (m.role) {
                        "USER" -> "🧑 用户"
                        "ASSISTANT" -> "🤖 AI"
                        "TOOL" -> "🔧 工具"
                        else -> m.role
                    }
                    val time = fmt.format(java.util.Date(m.timestamp))
                    append("## ").append(role).append(" · ").append(time).append("\n\n")
                    if (m.toolName != null) {
                        append("**工具调用：** `").append(m.toolName).append("`\n\n")
                    }
                    if (m.reasoning?.isNotBlank() == true) {
                        append("<details><summary>思考过程</summary>\n\n")
                        append(m.reasoning).append("\n\n</details>\n\n")
                    }
                    if (m.content.isNotBlank()) {
                        append(m.content).append("\n\n")
                    }
                    if (!m.attachmentsJson.isNullOrBlank()) {
                        runCatching {
                            val atts = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
                                .decodeFromString<List<AgentAttachment>>(m.attachmentsJson)
                            if (atts.isNotEmpty()) {
                                append("📎 附件：").append(atts.joinToString("、") { it.fileName }).append("\n\n")
                            }
                        }
                    }
                    if (m.isError) {
                        append("> ⚠️ 该条消息执行出错\n\n")
                    }
                    append("---\n\n")
                }
            }
        }
        onResult(md)
    }

    internal fun AIAgentViewModel.detectLanguage(filePath: String): String {
        return when (filePath.substringAfterLast(".").lowercase()) {
            "kt", "kotlin" -> "kotlin"
            "java" -> "java"
            "dart" -> "dart"
            "py" -> "python"
            "js" -> "javascript"
            "ts" -> "typescript"
            "tsx" -> "typescript"
            "jsx" -> "javascript"
            "go" -> "go"
            "rs" -> "rust"
            else -> "text"
        }
    }

    /** 用量表行：行名按当前语言取资源，列顺序固定为「项目 / 今日 / 累计」。 */
    internal fun AIAgentViewModel.usageTableRow(labelRes: Int, today: String, allTime: String): String =
        context.getString(R.string.usage_table_row, context.getString(labelRes), today, allTime)

    /** 把会话消息组装为 Markdown 文本。 */
    internal fun AIAgentViewModel.buildSessionMarkdown(title: String, history: List<AgentMessage>): String = buildString {
        appendLine("# 会话导出：$title")
        appendLine()
        appendLine("导出时间：${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}")
        appendLine()
        history.forEach { msg ->
            when (msg) {
                is AgentMessage.UserMessage -> {
                    appendLine("## 用户")
                    appendLine(msg.content)
                    appendLine()
                }
                is AgentMessage.AssistantMessage -> {
                    appendLine("## 助手")
                    if (msg.reasoning.isNotBlank()) {
                        appendLine("> 思考过程：")
                        appendLine("> ${msg.reasoning.replace("\n", "\n> ")}")
                        appendLine()
                    }
                    appendLine(msg.content)
                    appendLine()
                }
                is AgentMessage.ToolResultMessage -> {
                    appendLine("## 工具：${msg.toolName}")
                    appendLine(msg.result)
                    appendLine()
                }
            }
        }
    }

    internal suspend fun AIAgentViewModel.createScheduledTask(sid: String, body: String) {
        val segments = body.split("|").map { it.trim() }
        if (segments.size < 3) {
            persistScheduleNotice(sid, "用法：/schedule create <名称> | <触发表达式> | <执行指令>")
            return
        }
        val name = segments[0]
        val trigger = segments[1]
        val instruction = segments.drop(2).joinToString("|").trim()
        if (name.isBlank() || instruction.isBlank()) {
            persistScheduleNotice(sid, "名称与执行指令不能为空。")
            return
        }
        val oneTime = ScheduleParser.parseOneTime(trigger, System.currentTimeMillis())
        val cron = if (ScheduleParser.isValidCron(trigger)) trigger else null
        if (oneTime == null && cron == null) {
            persistScheduleNotice(sid, "无法解析触发表达式：$trigger")
            return
        }
        val now = System.currentTimeMillis()
        val task = ScheduledTask(
            name = name,
            cronExpression = cron,
            oneTimeTrigger = oneTime,
            instruction = instruction,
            sessionId = sid,
            createdAt = now,
            updatedAt = now,
            nextRunAt = cron?.let { ScheduleParser.nextCronRun(it, now) } ?: oneTime?.atMillis
        )
        scheduledTaskDao.upsert(ScheduledTaskEntity.fromDomain(task))
        persistScheduleNotice(sid, "已创建定时任务：${task.name}（下次执行 ${formatNextRun(task.nextRunAt)}）")
    }

    internal suspend fun AIAgentViewModel.toggleScheduledTask(sid: String, id: String?, enabled: Boolean) {
        if (id.isNullOrBlank()) {
            persistScheduleNotice(sid, "用法：/schedule ${if (enabled) "enable" else "disable"} <id>")
            return
        }
        scheduledTaskDao.setEnabled(id, enabled, System.currentTimeMillis())
        persistScheduleNotice(
            sid,
            if (enabled) "已启用定时任务 $id" else "已暂停定时任务 $id"
        )
    }

    internal suspend fun AIAgentViewModel.formatScheduledTasks(): String {
        val tasks = scheduledTaskDao.getAllOnce().map { it.toDomain() }
        if (tasks.isEmpty()) {
            return "当前没有定时任务。用 /schedule create <名称> | <触发表达式> | <执行指令> 新建。"
        }
        return buildString {
            appendLine("定时任务（${tasks.size}）：")
            tasks.forEach { task ->
                val trigger = task.cronExpression ?: task.oneTimeTrigger?.naturalLanguage ?: "一次性"
                appendLine(
                    "- ${task.name}（${task.id.take(8)}）：$trigger，" +
                        "${if (task.enabled) "启用" else "暂停"}，下次 ${formatNextRun(task.nextRunAt)}"
                )
            }
        }.trimEnd()
    }

    internal fun AIAgentViewModel.formatNextRun(millis: Long?): String {
        if (millis == null) return "—"
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
        return fmt.format(millis)
    }

    internal suspend fun AIAgentViewModel.formatTaskLogs(taskId: String): String {
        val logs = scheduledTaskRepository.recentLogs(taskId)
        if (logs.isEmpty()) return "该任务暂无执行记录。"
        return buildString {
            appendLine("执行记录（最近 ${logs.size} 条）：")
            logs.forEach { log ->
                val status = when (log.status) {
                    LogStatus.SUCCESS -> "✅"
                    LogStatus.FAILED -> "❌"
                    LogStatus.RUNNING -> "▶️"
                    LogStatus.MISSED -> "⏭"
                }
                val summary = if (log.summary.isBlank()) "" else "：${log.summary}"
                appendLine("$status ${formatNextRun(log.startedAt)}$summary")
                log.error?.let { appendLine("  错误：$it") }
            }
        }.trimEnd()
    }

    internal suspend fun AIAgentViewModel.persistScheduleNotice(sid: String, text: String) {
        sessionUseCase.touch(sid, messagePersistenceUseCase.nextTimestamp())
        messagePersistenceUseCase.persist(sid, MessageRole.ASSISTANT, text, isContextExcluded = true)
    }

    /** UI：暂停/恢复当前会话的 goal 自主循环。 */
    internal fun AIAgentViewModel.setGoalPaused(paused: Boolean) {
        val sid = _currentSessionId.value ?: return
        viewModelScope.launch { if (paused) pauseGoal(sid) else resumeGoal(sid) }
    }

    /** UI：清除当前会话的 goal。 */
    internal fun AIAgentViewModel.clearGoal() {
        val sid = _currentSessionId.value ?: return
        viewModelScope.launch { clearGoal(sid) }
    }

    internal fun AIAgentViewModel.goalSummary(session: ChatSessionEntity): String {
        val goal = session.goal?.takeIf { it.isNotBlank() }
            ?: return context.getString(R.string.goal_not_set_hint)
        val status = session.goalStatus
            ?.let { runCatching { GoalStatus.valueOf(it) }.getOrNull() }
            ?: GoalStatus.ACTIVE
        val statusLabel = when (status) {
            GoalStatus.ACTIVE -> context.getString(R.string.goal_status_active)
            GoalStatus.PAUSED -> context.getString(R.string.goal_status_paused)
            GoalStatus.COMPLETED -> context.getString(R.string.goal_status_completed)
            GoalStatus.BLOCKED -> context.getString(R.string.goal_status_blocked)
            GoalStatus.EXHAUSTED -> context.getString(R.string.goal_status_exhausted)
        }
        return context.getString(R.string.goal_summary_current, statusLabel, session.goalTurnCount, goal)
    }

    internal suspend fun AIAgentViewModel.setGoalText(sid: String, session: ChatSessionEntity, text: String) {
        val goalText = text.trim().take(AIAgentViewModel.MAX_GOAL_CHARS)
        if (goalText.isEmpty()) return
        agentRunManager.resetGoalEmptyTurns(sid)
        sessionUseCase.setGoal(sid, goalText, session.totalInputTokens, session.totalOutputTokens)
        // goal 与 PLAN 互斥：自主循环期间 PLAN 退出门禁需人工审查，故设定 goal 时若处于 PLAN 则强制退出。
        if (runCatching { AgentMode.valueOf(session.mode) }.getOrNull() == AgentMode.PLAN) {
            sessionUseCase.updateMode(sid, AgentMode.BUILD.name)
            chatObservationEvents.modeChanged(sid, AgentMode.PLAN.name, AgentMode.BUILD.name, source = "goal")
        }
        persistGoalNotice(
            sid,
            context.getString(R.string.goal_set_notice, goalText) + context.getString(R.string.goal_commands_hint)
        )
        enqueueGoalTurn(sid, session.workspacePath, buildGoalPrompt(goalText, 1))
    }

    internal suspend fun AIAgentViewModel.clearGoal(sid: String) {
        agentRunManager.resetGoalEmptyTurns(sid)
        sessionUseCase.setGoal(sid, null, 0, 0)
        persistGoalNotice(sid, context.getString(R.string.goal_cleared_notice))
    }

    internal suspend fun AIAgentViewModel.pauseGoal(sid: String) {
        val session = sessionUseCase.getSessionById(sid) ?: return
        if (session.goal.isNullOrBlank()) {
            persistGoalNotice(sid, context.getString(R.string.goal_not_set_notice))
            return
        }
        sessionUseCase.updateGoalStatus(sid, GoalStatus.PAUSED)
        persistGoalNotice(sid, context.getString(R.string.goal_paused_notice))
    }

    internal suspend fun AIAgentViewModel.resumeGoal(sid: String) {
        val session = sessionUseCase.getSessionById(sid) ?: return
        val goal = session.goal?.takeIf { it.isNotBlank() }
        if (goal == null) {
            persistGoalNotice(sid, context.getString(R.string.goal_not_set_notice))
            return
        }
        sessionUseCase.updateGoalStatus(sid, GoalStatus.ACTIVE)
        persistGoalNotice(sid, context.getString(R.string.goal_resumed_notice))
        enqueueGoalTurn(sid, session.workspacePath, buildGoalPrompt(goal, session.goalTurnCount + 1))
    }

    /** 把一轮 goal 续跑/启动请求交给会话：空闲则立即执行，忙则入队（用户消息优先）。不落库。 */
    internal fun AIAgentViewModel.enqueueGoalTurn(sessionId: String, workspacePath: String, prompt: String) {
        enqueueAgentRequest(
            request = prompt,
            modelRequest = prompt,
            projectRoot = workspacePath,
            isAutoTrigger = true,
            persistUserMessage = false,
            targetSessionId = sessionId
        )
    }

    internal fun AIAgentViewModel.buildGoalPrompt(goal: String, turn: Int): String =
        "【目标自主循环 · 第 $turn 轮】继续推进目标：$goal\n" +
            "按系统提示中的完成审计与受阻审计规则决定是否调用 goalStatus；未达成则直接继续下一步。"

    internal suspend fun AIAgentViewModel.persistGoalNotice(sid: String, text: String) {
        sessionUseCase.touch(sid, messagePersistenceUseCase.nextTimestamp())
        messagePersistenceUseCase.persist(sid, MessageRole.ASSISTANT, text, isContextExcluded = true)
    }

    /** 汇总自 [start] 起的调用次数、token 与预估费用；费用按「渠道 + 模型」分组逐组估算，才取得到自定义单价。 */
    internal suspend fun AIAgentViewModel.loadUsageSummary(start: Long): AIAgentViewModel.UsageSummary = withContext(Dispatchers.IO) {
        val summary = llmCallRecordDao.getSummary(start).first()
        val providerTypes = aiProviderRepository.getAllProviders().first().associate { it.id to it.type }
        val cost = llmCallRecordDao.getModelProviderCostStats(start).first().sumOf { stat ->
            val model = stat.model ?: return@sumOf 0.0
            modelCostCalculator.costUsd(
                providerId = stat.providerId.orEmpty(),
                providerType = stat.providerId?.let { providerTypes[it] } ?: ProviderType.OPENAI,
                model = model,
                inputTokens = stat.inputTokens,
                cachedInputTokens = stat.cachedInputTokens,
                outputTokens = stat.outputTokens,
                cacheCreationTokens = stat.cacheCreationTokens
            ) ?: 0.0
        }
        AIAgentViewModel.UsageSummary(summary.calls, summary.inputTokens, summary.outputTokens, summary.cachedInputTokens, cost)
    }
