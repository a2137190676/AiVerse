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

// 从 SettingsViewModel 拆出的扩展函数：MCP 服务管理与授权

    internal fun SettingsViewModel.upsertMcpServer(originalName: String?, initialScope: McpScope?, config: McpServerConfig, scope: McpScope) {
        viewModelScope.launch {
            saveMcpServerInternal(originalName, initialScope, config, scope)
        }
    }

    internal suspend fun SettingsViewModel.saveMcpServerInternal(
        originalName: String?,
        initialScope: McpScope?,
        config: McpServerConfig,
        scope: McpScope
    ) {
        // 作用域迁移：仅当保存作用域与原来不同时，从原作用域移除旧条目，
        // 避免残留条目在合并时（项目优先）继续覆盖新作用域的配置。
        if (originalName != null && initialScope != null && initialScope != scope) {
            val oldBase = if (initialScope == McpScope.GLOBAL) mcpConfigRepository.getGlobalServers() else mcpConfigRepository.getProjectServers()
            val oldUpdated = oldBase.filterNot { it.name == originalName }
            if (initialScope == McpScope.GLOBAL) mcpConfigRepository.setGlobalServers(oldUpdated) else mcpConfigRepository.setProjectServers(oldUpdated)
        }
        val base = if (scope == McpScope.GLOBAL) mcpConfigRepository.getGlobalServers() else mcpConfigRepository.getProjectServers()
        val ordered = LinkedHashMap<String, McpServerConfig>()
        base.forEach { ordered[it.name] = it }
        if (originalName != null && originalName != config.name) {
            ordered.remove(originalName)
        }
        ordered[config.name] = config
        val updated = ordered.values.toList()
        if (scope == McpScope.GLOBAL) mcpConfigRepository.setGlobalServers(updated) else mcpConfigRepository.setProjectServers(updated)
        _mcpReloading.value = true
        try {
            // 仅重连被改动的 server，其他 server 不受影响；重命名时先断开旧名。
            if (originalName != null && originalName != config.name) {
                mcpManager.removeServer(originalName)
            }
            mcpManager.reloadServer(config.name)
        } finally {
            _mcpReloading.value = false
        }
    }

    /** 保存最新表单配置并立即发起 OAuth 授权，确保弹窗中修改的 client_id 等字段即时生效。 */
    internal fun SettingsViewModel.saveAndAuthorizeMcpServer(
        originalName: String?,
        initialScope: McpScope?,
        config: McpServerConfig,
        scope: McpScope
    ) {
        if (_mcpAuthState.value.inProgress) return
        viewModelScope.launch {
            saveMcpServerInternal(originalName, initialScope, config, scope)
            _mcpAuthState.value = McpAuthUiState(serverName = config.name, inProgress = true)
            val result = mcpManager.authorize(config.name)
            _mcpAuthState.value = when {
                result.isSuccess -> McpAuthUiState(serverName = config.name, success = true)
                result.exceptionOrNull() is McpOAuthCancelledException -> McpAuthUiState()
                else -> McpAuthUiState(serverName = config.name, error = result.exceptionOrNull()?.message)
            }
        }
    }

    internal fun SettingsViewModel.deleteMcpServer(name: String, scope: McpScope) {
        viewModelScope.launch {
            val base = if (scope == McpScope.GLOBAL) mcpConfigRepository.getGlobalServers() else mcpConfigRepository.getProjectServers()
            val updated = base.filterNot { it.name == name }
            if (scope == McpScope.GLOBAL) mcpConfigRepository.setGlobalServers(updated) else mcpConfigRepository.setProjectServers(updated)
            _mcpReloading.value = true
            try {
                mcpManager.removeServer(name)
            } finally {
                _mcpReloading.value = false
            }
        }
    }

    /**
     * 批量删除 MCP server（列表多选批量操作）。
     * 配置按作用域分组写：同作用域只读一次、写一次；写文件不能逐条做，否则 N 条就是 N 次全量重写。
     * 删完一次性断开（[McpManager.removeServers]），避免反复抢连接锁。
     */
    internal fun SettingsViewModel.deleteMcpServers(targets: List<Pair<String, McpScope>>) {
        if (targets.isEmpty()) return
        viewModelScope.launch {
            targets.groupBy({ it.second }, { it.first }).forEach { (scope, names) ->
                val nameSet = names.toSet()
                val base = if (scope == McpScope.GLOBAL) {
                    mcpConfigRepository.getGlobalServers()
                } else {
                    mcpConfigRepository.getProjectServers()
                }
                val updated = base.filterNot { it.name in nameSet }
                if (scope == McpScope.GLOBAL) {
                    mcpConfigRepository.setGlobalServers(updated)
                } else {
                    mcpConfigRepository.setProjectServers(updated)
                }
            }
            _mcpReloading.value = true
            try {
                mcpManager.removeServers(targets.map { it.first })
            } finally {
                _mcpReloading.value = false
            }
        }
    }

    /** 批量启用 / 停用 MCP server：配置按作用域分组各写一次，再逐个重连（停用的会落到 DISABLED 状态）。 */
    internal fun SettingsViewModel.setMcpServersEnabled(targets: List<Pair<String, McpScope>>, enabled: Boolean) {
        if (targets.isEmpty()) return
        viewModelScope.launch {
            targets.groupBy({ it.second }, { it.first }).forEach { (scope, names) ->
                val nameSet = names.toSet()
                val base = if (scope == McpScope.GLOBAL) {
                    mcpConfigRepository.getGlobalServers()
                } else {
                    mcpConfigRepository.getProjectServers()
                }
                val updated = base.map { if (it.name in nameSet) it.copy(enabled = enabled) else it }
                if (scope == McpScope.GLOBAL) {
                    mcpConfigRepository.setGlobalServers(updated)
                } else {
                    mcpConfigRepository.setProjectServers(updated)
                }
            }
            _mcpReloading.value = true
            try {
                targets.map { it.first }.distinct().forEach { mcpManager.reloadServer(it) }
            } finally {
                _mcpReloading.value = false
            }
        }
    }

    /** 批量重连 MCP server（多选后一次性刷新连接状态）。 */
    internal fun SettingsViewModel.reconnectMcpServers(names: Collection<String>) {
        if (names.isEmpty()) return
        viewModelScope.launch {
            _mcpReloading.value = true
            try {
                names.distinct().forEach { mcpManager.reloadServer(it) }
            } finally {
                _mcpReloading.value = false
            }
        }
    }

    internal fun SettingsViewModel.setMcpServerEnabled(name: String, enabled: Boolean, scope: McpScope) {
        viewModelScope.launch {
            val base = if (scope == McpScope.GLOBAL) mcpConfigRepository.getGlobalServers() else mcpConfigRepository.getProjectServers()
            val updated = base.map { if (it.name == name) it.copy(enabled = enabled) else it }
            if (scope == McpScope.GLOBAL) mcpConfigRepository.setGlobalServers(updated) else mcpConfigRepository.setProjectServers(updated)
            _mcpReloading.value = true
            try {
                mcpManager.reloadServer(name)
            } finally {
                _mcpReloading.value = false
            }
        }
    }

    /** 触发某个 server 的 OAuth 授权，结果（含失败原因）写入 [mcpAuthState] 供编辑弹窗展示。 */
    internal fun SettingsViewModel.authorizeMcpServer(name: String) {
        if (_mcpAuthState.value.inProgress) return
        viewModelScope.launch {
            _mcpAuthState.value = McpAuthUiState(serverName = name, inProgress = true)
            val result = mcpManager.authorize(name)
            _mcpAuthState.value = when {
                result.isSuccess -> McpAuthUiState(serverName = name, success = true)
                result.exceptionOrNull() is McpOAuthCancelledException -> McpAuthUiState()
                else -> McpAuthUiState(serverName = name, error = result.exceptionOrNull()?.message)
            }
        }
    }

    internal fun SettingsViewModel.cancelMcpAuthorize(name: String) {
        mcpManager.cancelAuthorize(name)
    }

    /** 从标准 mcpServers JSON 批量导入到指定作用域；同名覆盖。 */
    internal fun SettingsViewModel.importMcpServersFromJson(raw: String, scope: McpScope) {
        viewModelScope.launch {
            _mcpImportState.value = McpImportUiState(inProgress = true)
            val parsed = runCatching { mcpConfigRepository.parse(raw) }.getOrElse {
                _mcpImportState.value = McpImportUiState(error = it.message)
                return@launch
            }
            val valid = parsed.filter { McpServerConfig.isValidName(it.name) }
            if (valid.isEmpty()) {
                _mcpImportState.value = McpImportUiState(error = context.getString(R.string.mcp_json_import_empty))
                return@launch
            }
            runCatching {
                val existing = if (scope == McpScope.GLOBAL) {
                    mcpConfigRepository.getGlobalServers()
                } else {
                    mcpConfigRepository.getProjectServers()
                }
                val merged = LinkedHashMap<String, McpServerConfig>()
                existing.forEach { merged[it.name] = it }
                valid.forEach { merged[it.name] = it }
                val list = merged.values.toList()
                if (scope == McpScope.GLOBAL) {
                    mcpConfigRepository.setGlobalServers(list)
                } else {
                    mcpConfigRepository.setProjectServers(list)
                }
            }.onSuccess {
                _mcpImportState.value = McpImportUiState(importedCount = valid.size)
                mcpManager.reload()
            }.onFailure {
                _mcpImportState.value = McpImportUiState(error = it.message)
            }
        }
    }

    internal fun SettingsViewModel.clearMcpImportState() {
        _mcpImportState.value = McpImportUiState()
    }

    internal fun SettingsViewModel.logoutMcpServer(name: String) {
        viewModelScope.launch {
            mcpManager.logout(name)
            _mcpAuthState.value = McpAuthUiState()
        }
    }

    internal fun SettingsViewModel.clearMcpAuthState() {
        _mcpAuthState.value = McpAuthUiState()
    }

    internal fun SettingsViewModel.reloadMcp() {
        viewModelScope.launch {
            _mcpReloading.value = true
            try {
                mcpManager.reload()
            } finally {
                _mcpReloading.value = false
            }
        }
    }

    /** 仅重连指定 server（编辑弹窗右上角刷新工具用）。 */
    internal fun SettingsViewModel.reloadMcpServer(name: String) {
        viewModelScope.launch {
            _mcpReloading.value = true
            try {
                mcpManager.reloadServer(name)
            } finally {
                _mcpReloading.value = false
            }
        }
    }

    internal fun SettingsViewModel.getMcpServerTools(serverName: String?): List<McpToolDescriptor> {
        if (serverName.isNullOrBlank()) return emptyList()
        return mcpManager.getServerTools(serverName)
    }
