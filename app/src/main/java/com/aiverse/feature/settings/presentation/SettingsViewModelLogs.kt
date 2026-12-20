package com.aiverse.feature.settings.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiverse.core.net.AppProxy
import com.aiverse.core.theme.ChatBubbleStyle
import com.aiverse.core.theme.FileNameDisplay
import com.aiverse.core.theme.FileTreeDisplayPrefs
import com.aiverse.core.theme.FileTreeIndentDensity
import com.aiverse.core.theme.ThemePackage
import com.aiverse.core.theme.UIDensity
import com.aiverse.core.util.ApkInstaller
import com.aiverse.core.util.AILogger
import com.aiverse.core.util.FileLogger
import com.aiverse.core.util.LogLevel
import com.aiverse.core.util.buildZip
import com.aiverse.feature.agent.data.local.dao.ChatSessionDao
import com.aiverse.feature.agent.data.local.dao.LlmCallRecordDao
import com.aiverse.feature.agent.data.local.dao.RecentCallRecord
import com.aiverse.feature.agent.data.local.entity.LlmCallRecordEntity
import com.aiverse.feature.agent.domain.container.ConnectionState
import com.aiverse.feature.agent.domain.container.ContainerImageCatalog
import com.aiverse.feature.agent.domain.container.ContainerImageEntry
import com.aiverse.feature.agent.domain.container.ContainerInstaller
import com.aiverse.feature.agent.domain.container.ContainerOsDetector
import com.aiverse.feature.agent.domain.container.ContainerProfile
import com.aiverse.feature.agent.domain.container.RemoteSshConnection
import com.aiverse.feature.agent.domain.container.RootfsSource
import com.aiverse.feature.agent.domain.container.displayLabel
import com.aiverse.feature.agent.domain.provider.ProviderRequestConcurrencyLimiter
import com.aiverse.feature.agent.domain.mcp.McpConfigRepository
import com.aiverse.feature.agent.domain.mcp.McpManager
import com.aiverse.feature.agent.domain.mcp.McpScope
import com.aiverse.feature.agent.domain.mcp.McpServerConfig
import com.aiverse.feature.agent.domain.mcp.McpServerEntry
import com.aiverse.feature.agent.domain.mcp.McpServerStatus
import com.aiverse.feature.agent.domain.mcp.McpToolDescriptor
import com.aiverse.feature.agent.domain.mcp.auth.McpOAuthCancelledException
import com.aiverse.feature.agent.domain.model.AgentMode
import com.aiverse.feature.agent.domain.permission.PermissionRule
import com.aiverse.feature.agent.domain.permission.PermissionRulesRepository
import com.aiverse.feature.agent.domain.skill.GithubRepoRef
import com.aiverse.feature.agent.domain.skill.SkillConfigRepository
import com.aiverse.feature.agent.domain.skill.SkillForm
import com.aiverse.feature.agent.domain.skill.SkillImportError
import com.aiverse.feature.agent.domain.skill.SkillImportReport
import com.aiverse.feature.agent.domain.skill.SkillRepository
import com.aiverse.feature.agent.domain.skill.SkillSaveError
import com.aiverse.feature.agent.domain.skill.SkillScope
import com.aiverse.feature.agent.domain.subagent.AgentDefinitionConfigRepository
import com.aiverse.feature.agent.domain.subagent.AgentDefinitionForm
import com.aiverse.feature.agent.domain.subagent.AgentDefinitionRepository
import com.aiverse.feature.agent.domain.subagent.AgentDefinitionScope
import com.aiverse.feature.agent.domain.subagent.AgentSaveError
import com.aiverse.feature.agent.domain.subagent.InjectPart
import com.aiverse.feature.agent.domain.subagent.SubagentModelTier
import com.aiverse.feature.agent.domain.subagent.SubagentTierSelection
import com.aiverse.feature.agent.domain.tool.ToolRegistry
import com.aiverse.feature.settings.data.remote.ModelApiService
import com.aiverse.feature.settings.data.remote.ContainerImageDownloader
import com.aiverse.feature.settings.data.remote.ContainerImageVersionProbe
import com.aiverse.feature.settings.data.remote.ModelMetadataService
import com.aiverse.feature.settings.data.remote.ModelTestResult
import com.aiverse.feature.settings.data.remote.ApkDownloadResult
import com.aiverse.feature.settings.data.remote.ApkDownloader
import com.aiverse.feature.settings.data.remote.ApkVerifier
import com.aiverse.feature.settings.data.remote.ApkVerifyResult
import com.aiverse.feature.settings.data.remote.BalanceFetcher
import com.aiverse.feature.settings.data.remote.UpdateAsset
import com.aiverse.feature.settings.data.remote.UpdateCheckResult
import com.aiverse.feature.settings.data.remote.UpdateCheckService
import com.aiverse.feature.settings.data.repository.UpdateCheckSettingsRepository
import com.aiverse.feature.settings.data.repository.InputBarPrefs
import com.aiverse.feature.settings.data.repository.InputBarSettingsRepository
import com.aiverse.feature.settings.data.repository.WelcomeEntriesRepository
import com.aiverse.feature.settings.data.repository.BalanceSettingsRepository
import com.aiverse.feature.settings.data.repository.UpdateChannel
import dagger.hilt.android.qualifiers.ApplicationContext
import com.aiverse.feature.settings.data.repository.AppThemeMode
import com.aiverse.feature.settings.data.repository.AppearanceConfiguration
import com.aiverse.feature.settings.data.repository.ThemePackRepository
import com.aiverse.feature.settings.data.repository.ThemePackSelection
import com.aiverse.core.theme.ThemePackSlot
import com.aiverse.core.theme.PreparedThemePack
import com.aiverse.feature.plugins.domain.PluginManager
import com.aiverse.feature.plugins.domain.newmodel.PluginTheme
import com.aiverse.feature.settings.data.repository.ContainerSettingsRepository
import com.aiverse.feature.settings.data.repository.DownloadedImageRecord
import com.aiverse.feature.settings.data.repository.effectiveVersion
import com.aiverse.feature.settings.data.repository.ExecutionMode
import com.aiverse.feature.settings.data.repository.CompactionModelSettingsRepository
import com.aiverse.feature.settings.data.repository.OptimizeInputModelSettingsRepository
import com.aiverse.feature.settings.data.repository.DefaultModelSettingsRepository
import com.aiverse.feature.settings.data.repository.TitleModelSettingsRepository
import com.aiverse.feature.settings.data.repository.SubagentTierSettingsRepository
import com.aiverse.feature.settings.data.repository.ExecutionModeHolder
import com.aiverse.feature.settings.data.repository.ExecutionModeRepository
import com.aiverse.feature.settings.data.repository.GeneralSettingsRepository
import com.aiverse.feature.settings.data.repository.AgentSoundSettingsRepository
import com.aiverse.feature.settings.data.repository.AppearanceSettingsRepository
import com.aiverse.feature.settings.data.repository.SkillInstallSettingsRepository
import com.aiverse.feature.settings.data.repository.KeepaliveSettingsRepository
import com.aiverse.feature.settings.data.repository.LiveNotificationSettingsRepository
import com.aiverse.feature.settings.data.repository.ApprovalNotificationSettingsRepository
import com.aiverse.feature.settings.data.repository.LanguageSettingsRepository
import com.aiverse.feature.settings.data.repository.LogSettingsRepository
import com.aiverse.feature.settings.data.repository.ProxyConfig
import com.aiverse.feature.settings.data.repository.ProxySettingsRepository
import com.aiverse.feature.settings.data.repository.ScreenOnSettingsRepository
import com.aiverse.feature.settings.data.repository.StartupSessionMode
import com.aiverse.feature.settings.domain.model.DefaultSessionMode
import com.aiverse.feature.settings.data.repository.ThemePackageManager
import com.aiverse.feature.settings.data.repository.ThemeSettingsRepository
import com.aiverse.feature.settings.data.repository.ToolSafetySettingsRepository
import com.aiverse.feature.settings.data.repository.BackgroundMode
import com.aiverse.feature.settings.data.repository.BackgroundSettingsRepository
import com.aiverse.feature.settings.data.repository.ImageGenModelSettingsRepository
import com.aiverse.feature.settings.data.repository.VisionModelSettingsRepository
import com.aiverse.feature.workspace.domain.RemoteAgentConfigIdentityChangedException
import com.aiverse.feature.workspace.domain.model.RemoteConnection
import com.aiverse.feature.workspace.domain.repository.RemoteRepository
import com.aiverse.feature.settings.domain.model.AIProviderConfig
import com.aiverse.feature.settings.domain.model.BalanceConfig
import com.aiverse.feature.settings.domain.model.DashboardContext
import com.aiverse.feature.settings.domain.model.ModelMetadata
import com.aiverse.feature.settings.domain.model.modelMetadataKey
import com.aiverse.feature.settings.domain.model.ProviderDashboardResult
import com.aiverse.feature.settings.domain.model.ProviderDashboardState
import com.aiverse.feature.settings.domain.service.ModelCostCalculator
import com.aiverse.feature.settings.domain.service.ProviderDashboardRunner
import com.aiverse.feature.settings.domain.model.ProviderType
import com.aiverse.feature.settings.domain.model.ProxyType
import com.aiverse.feature.settings.domain.model.WelcomeEntry
import com.aiverse.R
import com.aiverse.feature.settings.domain.repository.AIProviderRepository
import com.aiverse.feature.terminal.data.repository.TerminalSettings
import com.aiverse.feature.terminal.data.repository.TerminalSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.File
import javax.inject.Inject
import com.aiverse.feature.settings.data.auth.SubscriptionAuthManager
import com.aiverse.feature.settings.data.auth.SubscriptionLoginState
import com.aiverse.feature.settings.data.auth.SubscriptionLoginStatus
import com.aiverse.feature.settings.domain.model.defaultSubscriptionBaseUrl
import kotlinx.coroutines.CancellationException

// 从 SettingsViewModel 拆出的扩展函数：日志查看与导出

    /**
     * 判断日志行是否属于某个 MCP server：只认 MCP 组件写下的日志（tag 以 `Mcp` 开头，
     * 如 McpManager/McpClient/McpStdioTransport/McpTool），且消息里引用了该 server——
     * 要么是消息前缀 `[名字]`，要么是命名空间工具名 `mcp__名字__`。
     * 不能只按 server 名做子串匹配：那会把任何恰好提到该名字的无关日志一并捞进来。
     */
    internal fun SettingsViewModel.refreshLogs(filterServerName: String? = _logViewerState.value.filterServerName, silent: Boolean = false) {
        val normalizedServer = filterServerName?.takeIf { it.isNotBlank() }
        val current = _logViewerState.value
        val forceAppSource = normalizedServer != null && current.source != LogSourceTab.APP
        loadLogs(
            source = if (forceAppSource) LogSourceTab.APP else current.source,
            filterServerName = normalizedServer,
            filterTag = if (normalizedServer != null && normalizedServer != current.filterServerName) null else current.filterTag,
            levelFilter = if (normalizedServer != null && normalizedServer != current.filterServerName) LogLevelFilter.ALL else current.levelFilter,
            preferredFileName = if (forceAppSource) null else current.selectedFileName,
            maxVisibleLines = current.maxVisibleLines,
            maxVisibleAiBlocks = current.maxVisibleAiBlocks,
            silent = silent
        )
    }

    internal fun SettingsViewModel.selectLogSource(source: LogSourceTab) {
        val current = _logViewerState.value
        if (current.source == source) return
        lastLoadedLogSignature = null
        loadLogs(
            source = source,
            filterServerName = if (source == LogSourceTab.APP) current.filterServerName else null,
            filterTag = if (source == LogSourceTab.APP) current.filterTag else null,
            levelFilter = if (source == LogSourceTab.APP) current.levelFilter else LogLevelFilter.ALL,
            preferredFileName = null,
            maxVisibleLines = LogViewerUiState.INITIAL_LOG_LINES,
            maxVisibleAiBlocks = LogViewerUiState.INITIAL_AI_BLOCKS,
            silent = false
        )
    }

    internal fun SettingsViewModel.selectLogFile(fileName: String) {
        val current = _logViewerState.value
        lastLoadedLogSignature = null
        loadLogs(
            source = current.source,
            filterServerName = current.filterServerName,
            filterTag = current.filterTag,
            levelFilter = current.levelFilter,
            preferredFileName = fileName,
            maxVisibleLines = LogViewerUiState.INITIAL_LOG_LINES,
            maxVisibleAiBlocks = LogViewerUiState.INITIAL_AI_BLOCKS,
            silent = false
        )
    }

    internal fun SettingsViewModel.setLogLevelFilter(levelFilter: LogLevelFilter) {
        val current = _logViewerState.value
        if (current.levelFilter == levelFilter) return
        lastLoadedLogSignature = null
        loadLogs(
            source = current.source,
            filterServerName = current.filterServerName,
            filterTag = current.filterTag,
            levelFilter = levelFilter,
            preferredFileName = current.selectedFileName,
            maxVisibleLines = LogViewerUiState.INITIAL_LOG_LINES,
            maxVisibleAiBlocks = current.maxVisibleAiBlocks,
            silent = false
        )
    }

    internal fun SettingsViewModel.setLogTagFilter(tag: String?) {
        val normalized = tag?.takeIf { it.isNotBlank() }
        val current = _logViewerState.value
        if (current.filterTag == normalized) return
        lastLoadedLogSignature = null
        loadLogs(
            source = current.source,
            filterServerName = current.filterServerName,
            filterTag = normalized,
            levelFilter = current.levelFilter,
            preferredFileName = current.selectedFileName,
            maxVisibleLines = LogViewerUiState.INITIAL_LOG_LINES,
            maxVisibleAiBlocks = current.maxVisibleAiBlocks,
            silent = false
        )
    }

    internal fun SettingsViewModel.loadEarlierLogs() {
        val current = _logViewerState.value
        if (!current.hasMoreEarlier || current.loading) return
        lastLoadedLogSignature = null
        loadLogs(
            source = current.source,
            filterServerName = current.filterServerName,
            filterTag = current.filterTag,
            levelFilter = current.levelFilter,
            preferredFileName = current.selectedFileName,
            maxVisibleLines = if (current.source == LogSourceTab.APP) {
                current.maxVisibleLines + LogViewerUiState.LOG_LINES_PAGE_STEP
            } else {
                current.maxVisibleLines
            },
            maxVisibleAiBlocks = if (current.source == LogSourceTab.AI) {
                current.maxVisibleAiBlocks + LogViewerUiState.AI_BLOCKS_PAGE_STEP
            } else {
                current.maxVisibleAiBlocks
            },
            silent = false
        )
    }

    /** 展开 AI 调用卡片时按需读取该条目的完整请求/响应正文。 */
    internal fun SettingsViewModel.loadAiBlockDetail(seq: Int) {
        val current = _logViewerState.value
        if (current.source != LogSourceTab.AI || seq in current.aiBlockDetails) return
        val fileName = current.selectedFileName ?: return
        val block = current.aiBlocks.firstOrNull { it.seq == seq } ?: return

        viewModelScope.launch {
            val detail = withContext(Dispatchers.IO) {
                val file = AILogger.listLogFiles().firstOrNull { it.name == fileName }
                    ?: return@withContext null
                runCatching {
                    LogViewerHelper.readAiBlockDetail(file, block, context.getString(R.string.log_ai_block_truncated_notice))
                }.getOrNull()
            } ?: return@launch
            _logViewerState.update { state ->
                if (state.selectedFileName == fileName && state.source == LogSourceTab.AI) {
                    state.copy(aiBlockDetails = state.aiBlockDetails + (seq to detail))
                } else {
                    state
                }
            }
        }
    }

    internal fun SettingsViewModel.deleteLogFile(fileName: String) {
        val current = _logViewerState.value
        lastLoadedLogSignature = null
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                when (current.source) {
                    LogSourceTab.APP -> FileLogger.deleteLogFile(fileName)
                    LogSourceTab.AI -> AILogger.deleteLogFile(fileName)
                    LogSourceTab.CRASH -> FileLogger.deleteCrashTraceFile(fileName)
                }
            }
            val nextPreferred = if (current.selectedFileName == fileName) null else current.selectedFileName
            loadLogs(
                source = current.source,
                filterServerName = current.filterServerName,
                filterTag = current.filterTag,
                levelFilter = current.levelFilter,
                preferredFileName = nextPreferred,
                maxVisibleLines = LogViewerUiState.INITIAL_LOG_LINES,
                maxVisibleAiBlocks = LogViewerUiState.INITIAL_AI_BLOCKS,
                silent = false
            )
        }
    }

    internal fun SettingsViewModel.clearLogs(currentSourceOnly: Boolean) {
        val current = _logViewerState.value
        lastLoadedLogSignature = null
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                if (currentSourceOnly) {
                    when (current.source) {
                        LogSourceTab.APP -> FileLogger.clearLogs()
                        LogSourceTab.AI -> AILogger.clearLogs()
                        LogSourceTab.CRASH -> FileLogger.clearCrashTraces()
                    }
                } else {
                    FileLogger.clearLogs()
                    AILogger.clearLogs()
                    FileLogger.clearCrashTraces()
                }
            }
            loadLogs(
                source = current.source,
                filterServerName = current.filterServerName,
                filterTag = current.filterTag,
                levelFilter = current.levelFilter,
                preferredFileName = null,
                maxVisibleLines = LogViewerUiState.INITIAL_LOG_LINES,
                maxVisibleAiBlocks = LogViewerUiState.INITIAL_AI_BLOCKS,
                silent = false
            )
        }
    }

    internal fun SettingsViewModel.prepareShareCurrentLog(
        onReady: (Intent) -> Unit,
        onError: (String) -> Unit
    ) {
        val current = _logViewerState.value
        val fileName = current.selectedFileName
        if (fileName == null) {
            onError(context.getString(R.string.settings_log_no_files))
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val file = when (current.source) {
                        LogSourceTab.APP -> FileLogger.listLogFiles().firstOrNull { it.name == fileName }
                        LogSourceTab.AI -> AILogger.listLogFiles().firstOrNull { it.name == fileName }
                        LogSourceTab.CRASH -> FileLogger.listCrashTraceFiles().firstOrNull { it.name == fileName }
                    } ?: error(context.getString(R.string.settings_log_no_files))
                    LogViewerHelper.buildShareSingleFileIntent(
                        context = context,
                        file = file,
                        isCrashPb = current.source == LogSourceTab.CRASH && file.name.endsWith(".pb", ignoreCase = true)
                    )
                }
            }
            result.onSuccess(onReady)
                .onFailure { onError(context.getString(R.string.log_share_failed, it.message ?: "")) }
        }
    }

    internal fun SettingsViewModel.prepareShareAllLogs(
        onReady: (Intent) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    LogViewerHelper.buildShareAllZipIntent(context)
                        ?: error(context.getString(R.string.settings_log_no_files))
                }
            }
            result.onSuccess(onReady)
                .onFailure { onError(context.getString(R.string.log_share_failed, it.message ?: "")) }
        }
    }

    internal fun SettingsViewModel.loadLogs(
        source: LogSourceTab,
        filterServerName: String?,
        filterTag: String?,
        levelFilter: LogLevelFilter,
        preferredFileName: String?,
        maxVisibleLines: Int,
        maxVisibleAiBlocks: Int,
        silent: Boolean
    ) {
        logLoadJob?.cancel()
        logLoadJob = viewModelScope.launch {
            if (!silent) {
                _logViewerState.update {
                    it.copy(
                        source = source,
                        loading = true,
                        filterServerName = filterServerName,
                        filterTag = filterTag,
                        levelFilter = levelFilter,
                        maxVisibleLines = maxVisibleLines,
                        maxVisibleAiBlocks = maxVisibleAiBlocks,
                        error = null
                    )
                }
            }
            val state = withContext(Dispatchers.IO) {
                runCatching {
                    when (source) {
                        LogSourceTab.APP -> loadAppLogsState(
                            filterServerName = filterServerName,
                            filterTag = filterTag,
                            levelFilter = levelFilter,
                            preferredFileName = preferredFileName,
                            maxVisibleLines = maxVisibleLines,
                            silent = silent
                        )
                        LogSourceTab.AI -> loadAiLogsState(
                            preferredFileName = preferredFileName,
                            maxVisibleAiBlocks = maxVisibleAiBlocks
                        )
                        LogSourceTab.CRASH -> loadCrashLogsState(
                            preferredFileName = preferredFileName
                        )
                    }
                }.getOrElse { e ->
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    LogViewerUiState(
                        source = source,
                        filterServerName = filterServerName,
                        filterTag = filterTag,
                        levelFilter = levelFilter,
                        maxVisibleLines = maxVisibleLines,
                        maxVisibleAiBlocks = maxVisibleAiBlocks,
                        error = context.getString(R.string.settings_log_read_failed, e.message ?: "")
                    )
                }
            }
            if (state != null) {
                _logViewerState.value = state
            }
        }
    }

    internal fun SettingsViewModel.loadAppLogsState(
        filterServerName: String?,
        filterTag: String?,
        levelFilter: LogLevelFilter,
        preferredFileName: String?,
        maxVisibleLines: Int,
        silent: Boolean
    ): LogViewerUiState? {
        val rawFiles = FileLogger.listLogFiles()
        val files = rawFiles.reversed().map { file ->
            LogFileItem(
                fileName = file.name,
                displayName = file.name.removePrefix("log-").removeSuffix(".txt"),
                sizeBytes = file.length(),
                lastModified = file.lastModified()
            )
        }
        val todayName = "log-${java.time.LocalDate.now()}.txt"
        val selected = rawFiles.firstOrNull { it.name == preferredFileName }
            ?: rawFiles.firstOrNull { it.name == todayName }
            ?: rawFiles.lastOrNull()
        if (selected == null) {
            lastLoadedLogSignature = null
            return LogViewerUiState(
                source = LogSourceTab.APP,
                files = files,
                filterServerName = filterServerName,
                filterTag = filterTag,
                levelFilter = levelFilter,
                maxVisibleLines = maxVisibleLines
            )
        }

        val signature = "APP|${selected.name}|${selected.length()}|${selected.lastModified()}|$filterServerName|$filterTag|$levelFilter|$maxVisibleLines"
        if (silent && signature == lastLoadedLogSignature) {
            return null
        }

        val tail = LogViewerHelper.readFilteredAppLogTail(
            file = selected,
            mcpServerName = filterServerName,
            levelFilter = levelFilter,
            tagFilter = filterTag,
            maxLines = maxVisibleLines
        )
        lastLoadedLogSignature = signature
        return LogViewerUiState(
            source = LogSourceTab.APP,
            files = files,
            selectedFileName = selected.name,
            filterServerName = filterServerName,
            filterTag = filterTag,
            levelFilter = levelFilter,
            maxVisibleLines = maxVisibleLines,
            content = tail.visibleLines.joinToString("\n"),
            totalLines = tail.totalLines,
            shownLines = tail.visibleLines.size,
            hasMoreEarlier = tail.hasMoreEarlier
        )
    }

    internal suspend fun SettingsViewModel.loadAiLogsState(
        preferredFileName: String?,
        maxVisibleAiBlocks: Int
    ): LogViewerUiState {
        val rawFiles = AILogger.listLogFiles().sortedByDescending { it.lastModified() }
        val sessionTitles = runCatching {
            chatSessionDao.getAllOnce().associate { it.id to it.title }
        }.getOrDefault(emptyMap())

        val files = rawFiles.map { file ->
            val archiveSuffix = file.name.substringAfter(".log", "").takeIf { it.startsWith(".") }
            val sessionId = file.name
                .removePrefix("session-")
                .substringBefore(".log")
            val title = sessionTitles[sessionId]?.takeIf { it.isNotBlank() }
            val shortId = sessionId.take(8)
            val display = when {
                title != null && archiveSuffix != null -> "$title ($archiveSuffix)"
                title != null -> title
                archiveSuffix != null -> "${shortId}$archiveSuffix"
                else -> shortId
            }
            LogFileItem(
                fileName = file.name,
                displayName = display,
                sizeBytes = file.length(),
                lastModified = file.lastModified(),
                subLabel = "session-$shortId"
            )
        }
        val selected = rawFiles.firstOrNull { it.name == preferredFileName } ?: rawFiles.firstOrNull()
        if (selected == null) {
            return LogViewerUiState(source = LogSourceTab.AI, files = files)
        }

        val allBlocks = LogViewerHelper.indexAiLogFile(selected)
        val visibleBlocks = allBlocks.takeLast(maxVisibleAiBlocks)
        return LogViewerUiState(
            source = LogSourceTab.AI,
            files = files,
            selectedFileName = selected.name,
            maxVisibleAiBlocks = maxVisibleAiBlocks,
            aiBlocks = visibleBlocks,
            aiBlockDetails = emptyMap(),
            totalLines = allBlocks.size,
            shownLines = visibleBlocks.size,
            hasMoreEarlier = allBlocks.size > visibleBlocks.size
        )
    }

    internal fun SettingsViewModel.loadCrashLogsState(preferredFileName: String?): LogViewerUiState {
        val rawFiles = FileLogger.listCrashTraceFiles()
        val files = rawFiles.map { file ->
            val display = file.name
                .removePrefix("tombstone-")
                .removeSuffix(".pb")
                .removeSuffix(".txt")
            LogFileItem(
                fileName = file.name,
                displayName = display,
                sizeBytes = file.length(),
                lastModified = file.lastModified(),
                subLabel = if (file.name.endsWith(".pb", ignoreCase = true)) "Native Tombstone" else file.name
            )
        }
        val selected = rawFiles.firstOrNull { it.name == preferredFileName } ?: rawFiles.firstOrNull()
        if (selected == null) {
            return LogViewerUiState(source = LogSourceTab.CRASH, files = files)
        }

        val text = LogViewerHelper.readCrashTraceText(selected) { name, size ->
            context.getString(R.string.log_tombstone_unparsable, name, size)
        }
        val lines = text.lineSequence().count()
        return LogViewerUiState(
            source = LogSourceTab.CRASH,
            files = files,
            selectedFileName = selected.name,
            content = text,
            totalLines = lines,
            shownLines = lines
        )
    }
