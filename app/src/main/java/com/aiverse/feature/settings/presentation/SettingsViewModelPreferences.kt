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

// 从 SettingsViewModel 拆出的扩展函数：余额、输入栏、欢迎语、终端与代理偏好

    /** 取某提供商的余额配置；不适配（非 deepseek/硅基流动）返回 null。 */
    internal fun SettingsViewModel.balanceConfigFor(provider: AIProviderConfig?): BalanceConfig? =
        provider?.let { balanceSettingsRepository.configFor(it) }

    /** 更新某提供商的余额配置（模型编辑页「余额信息」开关/字段变更时落盘）。 */
    internal fun SettingsViewModel.updateBalanceConfig(providerId: String, config: BalanceConfig) {
        balanceSettingsRepository.updateConfig(providerId, config)
    }

    /** 刷新某提供商余额（编辑页「余额信息」标题下显示）。 */
    internal fun SettingsViewModel.refreshBalanceFor(provider: AIProviderConfig) {
        val config = balanceSettingsRepository.configFor(provider) ?: return
        if (!config.enabled) return
        viewModelScope.launch {
            _balanceResults.value = _balanceResults.value + (provider.id to balanceFetcher.fetchBalance(config, provider))
        }
    }

    /** 更新输入框快捷栏开关并落盘。 */
    internal fun SettingsViewModel.updateInputBarPrefs(newPrefs: InputBarPrefs) {
        inputBarSettingsRepository.updateInputBarPrefs(newPrefs)
    }

    /** 新增欢迎卡片；达到上限时 [onResult] 收到 false（调用方可据此提示，不落盘）。 */
    internal fun SettingsViewModel.addWelcomeEntry(entry: WelcomeEntry, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch { onResult(welcomeEntriesRepository.add(entry)) }
    }

    /** 更新欢迎卡片（按 id 匹配；id 不存在时忽略）。 */
    internal fun SettingsViewModel.updateWelcomeEntry(entry: WelcomeEntry) {
        viewModelScope.launch { welcomeEntriesRepository.update(entry) }
    }

    /** 删除欢迎卡片（按 id；图片图标时同步清理图片文件）。 */
    internal fun SettingsViewModel.removeWelcomeEntry(id: String) {
        viewModelScope.launch { welcomeEntriesRepository.remove(id) }
    }

    /** 启用/停用欢迎卡片（按 id）。 */
    internal fun SettingsViewModel.setWelcomeEntryEnabled(id: String, enabled: Boolean) {
        viewModelScope.launch { welcomeEntriesRepository.setEnabled(id, enabled) }
    }

    /** 移动欢迎卡片到目标索引（0 起，上下移）。 */
    internal fun SettingsViewModel.moveWelcomeEntry(id: String, toIndex: Int) {
        viewModelScope.launch { welcomeEntriesRepository.move(id, toIndex) }
    }

    /** 恢复欢迎卡片为默认预置（清空含图片后重建预置项）。 */
    internal fun SettingsViewModel.restoreWelcomeDefaults() {
        viewModelScope.launch { welcomeEntriesRepository.restoreDefaults() }
    }

    /**
     * 保存欢迎卡片图标图片到私有目录，成功后经 [onResult] 回调绝对路径（失败回调 null）。
     * 调用方把返回路径存入 [WelcomeEntry.iconValue]（iconKind = IMAGE）后再 [updateWelcomeEntry]。
     */
    internal fun SettingsViewModel.saveWelcomeIconImage(uri: Uri, onResult: (String?) -> Unit) {
        viewModelScope.launch { onResult(welcomeEntriesRepository.saveIconImage(uri)) }
    }

    internal fun SettingsViewModel.setTerminalTheme(themeId: String) {
        viewModelScope.launch { terminalSettingsRepository.setThemeId(themeId) }
    }

    internal fun SettingsViewModel.setTerminalFontSize(sizeSp: Int) {
        viewModelScope.launch { terminalSettingsRepository.setFontSizeSp(sizeSp) }
    }

    internal fun SettingsViewModel.setTerminalCursorStyle(style: Int) {
        viewModelScope.launch { terminalSettingsRepository.setCursorStyle(style) }
    }

    internal fun SettingsViewModel.setTerminalFontPath(path: String) {
        viewModelScope.launch { terminalSettingsRepository.setFontPath(path) }
    }

    internal fun SettingsViewModel.setProxyEnabled(enabled: Boolean) = proxySettingsRepository.setEnabled(enabled)

    internal fun SettingsViewModel.setProxyType(type: ProxyType) = proxySettingsRepository.setType(type)

    internal fun SettingsViewModel.setProxyHost(host: String) = proxySettingsRepository.setHost(host)

    internal fun SettingsViewModel.setProxyPort(port: Int) = proxySettingsRepository.setPort(port)

    internal fun SettingsViewModel.setProxyUsername(username: String) = proxySettingsRepository.setUsername(username)

    internal fun SettingsViewModel.setProxyPassword(password: String) = proxySettingsRepository.setPassword(password)

    internal fun SettingsViewModel.setProxyNoProxy(noProxy: String) = proxySettingsRepository.setNoProxy(noProxy)

    internal fun SettingsViewModel.testProxy(probeUrl: String) = testProxy(proxySettingsRepository.config.value, probeUrl)

    /** 测任意一份代理配置（供提供商代理独立页复用表单态配置）。 */
    internal fun SettingsViewModel.testProxy(cfg: ProxyConfig, probeUrl: String) {
        if (_proxyTestState.value is SettingsViewModel.ProxyTestUiState.Testing) return
        _proxyTestState.value = SettingsViewModel.ProxyTestUiState.Testing
        viewModelScope.launch {
            val result = AppProxy.testProxy(context, cfg, probeUrl)
            _proxyTestState.value = if (result.ok) {
                SettingsViewModel.ProxyTestUiState.Success(result.message)
            } else {
                SettingsViewModel.ProxyTestUiState.Error(result.message)
            }
        }
    }
