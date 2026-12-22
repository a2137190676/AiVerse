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
import com.aiverse.feature.agent.domain.permission.PermissionDecision
import com.aiverse.feature.agent.domain.permission.PermissionRule
import com.aiverse.feature.agent.domain.permission.PermissionScope
import com.aiverse.feature.agent.domain.permission.isUserToggleableTool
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

// 从 SettingsViewModel 拆出的扩展函数：Provider 管理与模型元数据

    internal fun SettingsViewModel.loginSubscription(type: ProviderType) {
        subscriptionLoginJob?.cancel()
        _subscriptionLoginState.value = SubscriptionLoginState(
            providerType = type,
            status = SubscriptionLoginStatus.WAITING,
            message = "正在准备登录…"
        )
        subscriptionLoginJob = viewModelScope.launch {
            try {
                subscriptionAuthManager.login(type) { state ->
                    _subscriptionLoginState.value = state
                }
            } catch (e: CancellationException) {
                _subscriptionLoginState.value = SubscriptionLoginState(
                    providerType = type,
                    status = SubscriptionLoginStatus.CANCELLED,
                    message = "已取消登录"
                )
                throw e
            } catch (e: Exception) {
                _subscriptionLoginState.value = SubscriptionLoginState(
                    providerType = type,
                    status = SubscriptionLoginStatus.ERROR,
                    message = e.message ?: "登录失败"
                )
            }
        }
    }

    internal fun SettingsViewModel.cancelSubscriptionLogin() {
        subscriptionLoginJob?.cancel()
        subscriptionLoginJob = null
        _subscriptionLoginState.value = SubscriptionLoginState(
            providerType = _subscriptionLoginState.value.providerType,
            status = SubscriptionLoginStatus.CANCELLED,
            message = "已取消登录"
        )
    }

    internal fun SettingsViewModel.resetSubscriptionLoginState() {
        _subscriptionLoginState.value = SubscriptionLoginState()
    }

    internal suspend fun SettingsViewModel.prepareProviderForRequest(provider: AIProviderConfig): AIProviderConfig =
        if (provider.type.isSubscription) subscriptionAuthManager.ensureFresh(provider) else provider

    internal fun SettingsViewModel.effectiveBaseUrl(provider: AIProviderConfig): String =
        if (provider.type.isSubscription) {
            provider.baseUrl.ifBlank { defaultSubscriptionBaseUrl(provider.type) }
        } else provider.baseUrl

    internal fun SettingsViewModel.effectiveRequestKey(provider: AIProviderConfig): String =
        if (provider.type.isSubscription) provider.subscriptionAccessToken else provider.firstUsableApiKey

    internal fun SettingsViewModel.effectiveHeaders(provider: AIProviderConfig): Map<String, String> =
        if (provider.type.isSubscription) subscriptionAuthManager.subscriptionHeaders(provider) else provider.customHeaders

    internal fun SettingsViewModel.setProviderEnabled(id: String, isEnabled: Boolean) {
        viewModelScope.launch {
            repository.setProviderEnabled(id, isEnabled)
        }
    }

    /** 批量启用 / 停用提供商（列表多选批量操作）。 */
    internal fun SettingsViewModel.setProvidersEnabled(ids: Collection<String>, isEnabled: Boolean) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.setProvidersEnabled(ids, isEnabled)
        }
    }

    /** 置顶 / 取消置顶提供商（常用专区）。只写 pinned 列，不影响其它配置。 */
    internal fun SettingsViewModel.setProviderPinned(id: String, pinned: Boolean) {
        viewModelScope.launch {
            repository.setPinned(id, pinned)
        }
    }

    /**
     * 一键同步所有已启用提供商的模型列表：并行拉取、错误隔离（单个失败不影响其它），
     * 逐个将拉到的模型列表写回数据库，并汇总成功 / 无密钥 / 失败计数。
     * [noKey] 表示该提供商未配置可用 Key，跳过拉取但单独计数，不算失败。
     */
    internal fun SettingsViewModel.syncAllProviders() {
        val enabled = _providers.value.filter { it.isEnabled }
        if (enabled.isEmpty()) return
        if (_syncAllState.value.running) return
        _syncAllState.value = SyncAllState(running = true, total = enabled.size)
        viewModelScope.launch {
            var success = 0
            var noKey = 0
            var failed = 0
            var done = 0
            // 并行拉取：每个提供商独立 async，互不阻塞；结果按完成顺序逐个落库与计数。
            val deferred = enabled.map { provider ->
                async {
                    val result = try {
                        val effective = prepareProviderForRequest(provider)
                        val requestKey = effectiveRequestKey(effective)
                        if (requestKey.isBlank()) {
                            Result.failure(IllegalStateException("no api key"))
                        } else {
                            modelApiService.fetchModels(
                                effectiveBaseUrl(effective),
                                requestKey,
                                effective.type,
                                effective.useFullUrl,
                                effectiveHeaders(effective)
                            )
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                    provider to result
                }
            }
            deferred.awaitAll().forEach { (provider, result) ->
                result.onSuccess { fetched ->
                    if (fetched.models.isNotEmpty()) {
                        repository.updateModels(provider.id, fetched.models)
                    }
                    success++
                }.onFailure {
                    if (!provider.hasUsableApiKey) noKey++ else failed++
                }
                done++
                _syncAllState.value = _syncAllState.value.copy(done = done, success = success, noKey = noKey, failed = failed)
            }
            _syncAllState.value = _syncAllState.value.copy(running = false)
        }
    }

    /** 重置一键同步状态，避免下次进入残留上一次的进度 / 结果。 */
    internal fun SettingsViewModel.resetSyncAllState() {
        _syncAllState.value = SyncAllState()
    }

    internal fun SettingsViewModel.saveProvider(provider: AIProviderConfig) {
        viewModelScope.launch {
            val previousModels = repository.getProviderById(provider.id)?.models.orEmpty().toSet()
            val currentModels = provider.models.toSet()
            val removedModels = previousModels - currentModels
            val addedModels = currentModels - previousModels
            repository.saveProvider(provider)
            providerModelEvents.modelsChanged(provider.id, addedModels, removedModels)
            if (removedModels.isNotEmpty()) cleanupRemovedModels(provider, removedModels)
            // 保存后重置该提供商在内存中的面板状态，以便主页即时以最新脚本与配置重新加载
            _providerDashboards.update { it - provider.id }
        }
    }

    /**
     * 模型被移出列表后，清掉仍指向它的各处选中态，否则主页与各专用模型仍会拿已删除的模型发请求。
     * 会话绑定模型不在此清理，由 resolveProviderConfig / AIChatPanel 读取时校验回退，避免遍历全部历史会话。
     */
    internal suspend fun SettingsViewModel.cleanupRemovedModels(provider: AIProviderConfig, removed: Set<String>) {
        if (provider.selectedModel in removed) {
            repository.setSelectedModel(provider.id, provider.models.firstOrNull() ?: "")
        }
        if (defaultModelSettingsRepository.getDefaultProviderId() == provider.id &&
            defaultModelSettingsRepository.getDefaultModel() in removed
        ) {
            defaultModelSettingsRepository.clear()
        }
        if (visionModelSettingsRepository.getVisionProviderId() == provider.id &&
            visionModelSettingsRepository.getVisionModel() in removed
        ) {
            visionModelSettingsRepository.clear()
        }
        if (imageGenModelSettingsRepository.getImageGenProviderId() == provider.id &&
            imageGenModelSettingsRepository.getImageGenModel() in removed
        ) {
            imageGenModelSettingsRepository.clear()
        }
        if (compactionModelSettingsRepository.getCompactionProviderId() == provider.id &&
            compactionModelSettingsRepository.getCompactionModel() in removed
        ) {
            compactionModelSettingsRepository.clear()
        }
        if (titleModelSettingsRepository.getTitleProviderId() == provider.id &&
            titleModelSettingsRepository.getTitleModel() in removed
        ) {
            titleModelSettingsRepository.clear()
        }
        if (optimizeInputModelSettingsRepository.getOptimizeInputProviderId() == provider.id &&
            optimizeInputModelSettingsRepository.getOptimizeInputModel() in removed
        ) {
            optimizeInputModelSettingsRepository.clear()
        }
        // 档位绑定的是 provider + model，提供商整个被删时按 provider 直接清档。
        subagentTierSettingsRepository.clearTiersUsingProvider(provider.id)
    }

    internal fun SettingsViewModel.deleteProvider(id: String) {
        viewModelScope.launch {
            repository.deleteProvider(id)
        }
    }

    /** 批量删除提供商（列表多选批量操作）。Room 单事务提交，删完 Flow 自动刷新列表。 */
    internal fun SettingsViewModel.deleteProviders(ids: Collection<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.deleteProviders(ids)
        }
    }

    /**
     * 提供商列表长按拖拽排序：松手时把最终顺序一次性持久化。
     * 拖拽中的顺序由 UI 本地状态驱动，这里不再逐次写盘——多次异步落盘会被 Room Flow
     * 回写覆盖，表现为拖拽项回弹后二次落位。
     */
    internal fun SettingsViewModel.reorderProviders(ordered: List<AIProviderConfig>) {
        if (ordered.map { it.id } == _providers.value.map { it.id }) return
        _providers.value = ordered
        viewModelScope.launch {
            repository.reorderProviders(ordered)
        }
    }

    internal fun SettingsViewModel.fetchModels(provider: AIProviderConfig) {
        viewModelScope.launch {
            _fetchState.value = FetchState.Loading
            val effective = try {
                prepareProviderForRequest(provider)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _fetchState.value = FetchState.Error(e.message ?: context.getString(R.string.settings_models_fetch_failed))
                return@launch
            }
            requestConcurrencyLimiter.withPermit(effective.id, effective.maxConcurrentRequests) {
                modelApiService.fetchModels(
                    effectiveBaseUrl(effective),
                    effectiveRequestKey(effective),
                    effective.type,
                    effective.useFullUrl,
                    effectiveHeaders(effective)
                )
            }.onSuccess { result ->
                    // 先把接口自带的元数据写入 fetched 中间层（键 渠道:模型），再 resolve；
                    // resolve 内部会以「目录 < 接口 < 自定义」叠加，避免目录/默认盖掉接口声明的上下文与能力。
                    _fetchedMetadata.update { current ->
                        current + result.modelMetadata.mapKeys { (model, _) -> modelMetadataKey(provider.id, model) }
                    }
                    _fetchState.value = FetchState.Success(result.models, result.debugInfo)
                    resolveModelMetadata(provider.id, provider.type, result.models)
                }
                .onFailure { error ->
                    val debug = (error as? com.aiverse.feature.settings.data.remote.FetchModelsException)?.debugInfo
                    _fetchState.value = FetchState.Error(
                        error.message ?: context.getString(R.string.settings_models_fetch_failed),
                        debug
                    )
                }
        }
    }

    internal suspend fun SettingsViewModel.resolveAutoModelMetadata(type: ProviderType, modelId: String): ModelMetadata =
        modelMetadataService.resolveAuto(type, modelId)

    internal fun SettingsViewModel.resolveModelMetadata(providerId: String, type: ProviderType, modelIds: List<String>) {
        val normalizedIds = modelIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (normalizedIds.isEmpty()) return
        viewModelScope.launch {
            // 取出该渠道已缓存的接口层元数据（仍以模型 id 为键）传给 resolveAll 叠加。
            val prefix = "$providerId:"
            val fetched = _fetchedMetadata.value
                .filterKeys { it.startsWith(prefix) }
                .mapKeys { (key, _) -> key.removePrefix(prefix) }
            val metadata = modelMetadataService.resolveAll(providerId, type, normalizedIds, fetched)
            _modelMetadata.update { current ->
                current + metadata.mapKeys { (model, _) -> modelMetadataKey(providerId, model) }
            }
        }
    }

    /**
     * 加载所有已启用 provider 的全部模型元数据，合并进 [modelMetadata]。
     * 供「识图模型」等需要展示跨 provider 模型能力标签的页面在进入时调用--
     * 这些页面不像 ProviderEditor 那样会在编辑单个 provider 时顺带 resolve，
     * 不主动加载则 map 为空、所有模型都被误判为不支持图片。
     *
     * 实现要点（避免设置页卡顿）：
     * - 单协程顺序处理各 provider：首个 resolveAll 触发 catalog 加载（内存/磁盘 24h 缓存/内置 assets）并写入内存缓存，
     *   后续 provider 命中缓存。resolve 链路不发网络请求，models.dev 刷新统一由 App 启动时异步触发。
     * - 全部解析完一次性 update，避免多次 emit 导致设置页反复重组。
     */
    internal fun SettingsViewModel.loadAllModelMetadata() {
        val enabled = _providers.value.filter { it.isEnabled }
        if (enabled.isEmpty()) return
        viewModelScope.launch {
            val resolved = mutableMapOf<String, ModelMetadata>()
            for (provider in enabled) {
                val ids = provider.models.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                if (ids.isEmpty()) continue
                // 同样叠加接口层：否则重进设置页时 loadAll 会用目录结果覆盖掉拉取时拿到的接口元数据。
                val prefix = "${provider.id}:"
                val fetched = _fetchedMetadata.value
                    .filterKeys { it.startsWith(prefix) }
                    .mapKeys { (key, _) -> key.removePrefix(prefix) }
                modelMetadataService.resolveAll(provider.id, provider.type, ids, fetched)
                    .forEach { (model, meta) -> resolved[modelMetadataKey(provider.id, model)] = meta }
            }
            if (resolved.isNotEmpty()) {
                _modelMetadata.update { it + resolved }
            }
        }
    }

    internal fun SettingsViewModel.resetFetchState() {
        _fetchState.value = FetchState.Idle
    }

    internal fun SettingsViewModel.testModel(provider: AIProviderConfig, model: String) {
        viewModelScope.launch {
            _testing.update { it + model }
            val effective = try {
                prepareProviderForRequest(provider)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _testResults.update { it + (model to ModelTestResult(success = false, latencyMs = 0, message = e.message ?: "请求失败")) }
                _testing.update { it - model }
                return@launch
            }
            val result = requestConcurrencyLimiter.withPermit(effective.id, effective.maxConcurrentRequests) {
                modelApiService.testModel(
                    effectiveBaseUrl(effective),
                    effectiveRequestKey(effective),
                    effective.type,
                    effective.useFullUrl,
                    effective.useResponseApi,
                    model,
                    effectiveHeaders(effective)
                )
            }
            _testResults.update { it + (model to result) }
            _testing.update { it - model }
        }
    }

    /**
     * 主页模型弹层用：直接跑一次连通性测试并返回结果。
     * 不落 ViewModel 状态——弹层跨多个 provider，同名模型会撞 key，
     * 测试中的行集合与结果由弹层自己按 provider+模型持有。
     */
    internal suspend fun SettingsViewModel.runModelTest(provider: AIProviderConfig, model: String): ModelTestResult {
        val effective = try {
            prepareProviderForRequest(provider)
        } catch (e: Exception) {
            return ModelTestResult(success = false, latencyMs = 0, message = e.message ?: "请求失败")
        }
        return requestConcurrencyLimiter.withPermit(effective.id, effective.maxConcurrentRequests) {
            modelApiService.testModel(
                effectiveBaseUrl(effective),
                effectiveRequestKey(effective),
                effective.type,
                effective.useFullUrl,
                effective.useResponseApi,
                model,
                effectiveHeaders(effective)
            )
        }
    }

    internal fun SettingsViewModel.clearTestResults() {
        _testResults.value = emptyMap()
        _testing.value = emptySet()
    }

    /**
     * 加载可用面板脚本列表（打开脚本选择器时调用）。经引擎在 IO 线程枚举，
     * 远程模式下即远端 `~/.aiverse/scripts`，避免在主线程上做 SFTP 枚举。
     */
    internal fun SettingsViewModel.loadDashboardScripts() {
        viewModelScope.launch {
            _dashboardScripts.value = withContext(Dispatchers.IO) {
                providerDashboardRunner.listAvailableScripts()
            }
        }
    }

    internal fun SettingsViewModel.testDashboardScript(provider: AIProviderConfig, scriptPath: String) {
        viewModelScope.launch {
            _dashboardTestState.value = ProviderDashboardState.Loading
            providerDashboardRunner.runScript(provider, scriptPath)
                .onSuccess { result ->
                    _dashboardTestState.value = ProviderDashboardState.Success(result)
                }
                .onFailure { error ->
                    _dashboardTestState.value = ProviderDashboardState.Error(
                        error.message ?: context.getString(R.string.dashboard_exec_failed),
                        error.localizedMessage ?: ""
                    )
                }
        }
    }

    internal fun SettingsViewModel.clearDashboardTestState() {
        _dashboardTestState.value = ProviderDashboardState.Idle
    }

    internal fun SettingsViewModel.refreshProviderDashboard(
        provider: AIProviderConfig,
        context: DashboardContext? = null,
        force: Boolean = false
    ) {
        if (provider.dashboardScriptPath.isBlank()) {
            _providerDashboards.update { it - provider.id }
            return
        }
        val current = _providerDashboards.value[provider.id]
        if (!force && current is ProviderDashboardState.Success) return
        if (current is ProviderDashboardState.Loading) return

        // 已有 Success 时不切 Loading，避免 UI 高度塌缩再恢复（收起→展开闪烁）
        val showLoading = current !is ProviderDashboardState.Success
        viewModelScope.launch {
            if (showLoading) {
                _providerDashboards.update { it + (provider.id to ProviderDashboardState.Loading) }
            }
            providerDashboardRunner.runScript(provider, context = context)
                .onSuccess { result ->
                    _providerDashboards.update { it + (provider.id to ProviderDashboardState.Success(result)) }
                }
                .onFailure { error ->
                    // 函数参数 context: DashboardContext 遮蔽了类的 ApplicationContext；
                    // 且此处位于 launch{} 内，this 已变为 CoroutineScope，必须用类标签限定
                    _providerDashboards.update { it + (provider.id to ProviderDashboardState.Error(error.message ?: this@refreshProviderDashboard.context.getString(R.string.dashboard_query_failed))) }
                }
        }
    }

    internal fun SettingsViewModel.selectModel(providerId: String, model: String) {
        viewModelScope.launch {
            repository.setSelectedModel(providerId, model)
        }
    }

    internal fun SettingsViewModel.deleteGlobalRule(rule: PermissionRule) {
        viewModelScope.launch { permissionRulesRepository.removeGlobalRule(rule) }
    }

    internal fun SettingsViewModel.deleteProjectRule(rule: PermissionRule) {
        val name = currentProjectName.value ?: return
        viewModelScope.launch { permissionRulesRepository.removeProjectRule(name, rule) }
    }

    internal fun SettingsViewModel.promoteRuleToGlobal(rule: PermissionRule) {
        val name = currentProjectName.value ?: return
        viewModelScope.launch { permissionRulesRepository.promoteToGlobal(name, rule) }
    }

    internal fun SettingsViewModel.setDisableSafetyInterception(disabled: Boolean) {
        viewModelScope.launch { toolSafetySettingsRepository.setDisableSafetyInterception(disabled) }
    }

    /** 当前已注册、可在工具开关中配置的内置工具名（按注册顺序）。 */
    internal fun SettingsViewModel.toggleableToolNames(): List<String> =
        toolRegistry.getAvailableTools().map { it.name }.filter(::isUserToggleableTool)

    /** 添加一条整工具禁止规则：被禁止的工具不下发给模型。取消禁止即在规则列表里删除该条。 */
    internal fun SettingsViewModel.denyTool(scope: PermissionScope, toolName: String) {
        val rule = PermissionRule(toolName, PermissionRule.WHOLE_TOOL, PermissionDecision.DENY)
        viewModelScope.launch { permissionRulesRepository.add(scope, rule) }
    }

    internal fun SettingsViewModel.setGlobalAutoApprove(enabled: Boolean) {
        viewModelScope.launch { toolSafetySettingsRepository.setGlobalAutoApprove(enabled) }
    }
