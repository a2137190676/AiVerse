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

// 从 SettingsViewModel 拆出的扩展函数：技能与子代理管理

    /** 重新扫描技能（进入设置页 / 启停切换后调用，反映磁盘上增删改）。 */
    internal fun SettingsViewModel.refreshSkills() {
        viewModelScope.launch {
            _skills.value = withContext(Dispatchers.IO) {
                val disabled = skillRepository.disabledNames()
                val entries = try {
                    skillRepository.listAllSkills()
                } catch (error: java.io.IOException) {
                    if (error is java.io.InterruptedIOException) throw error
                    // 刚启动/刚切远程时 SSH 未就绪、或读取中连接身份变化均为瞬态，后续会自动重扫，降为 DEBUG。
                    if (isTransientRemoteConfigError(error)) {
                        FileLogger.d("SettingsViewModel", "技能清单等待 SSH 就绪")
                    } else {
                        FileLogger.w("SettingsViewModel", "技能清单读取失败", error)
                    }
                    emptyList()
                }
                entries.map { entry ->
                    SkillUiEntry(
                        name = entry.skill.name,
                        description = entry.skill.description,
                        scope = entry.scope,
                        disabled = entry.skill.name.lowercase() in disabled,
                        instructions = entry.skill.instructions,
                        requiredTools = entry.skill.requiredTools,
                        fileWhitelist = entry.skill.fileWhitelist
                    )
                }
            }
        }
    }

    /**
     * 把若干技能打包为单个 zip 字节流（每个技能一个子目录，zip 内路径为 `技能名/相对路径`）。
     * 任一技能目录读取失败时整体失败（onResult(null)），避免导出一个残缺的包。
     */
    internal fun SettingsViewModel.buildSkillExportZip(targets: List<Pair<String, SkillScope>>, onResult: (ByteArray?) -> Unit) {
        if (targets.isEmpty()) {
            onResult(null)
            return
        }
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                val bundles = targets.mapNotNull { (name, scope) -> skillRepository.exportSkill(name, scope) }
                if (bundles.size != targets.size) return@withContext null
                // 同名技能可能同时存在于全局与项目作用域并被同时选中：仅当存在名称冲突时
                // 才在 zip 里加作用域前缀消歧，避免两个技能写到同一个目录互相覆盖（静默丢一个）。
                buildZip(bundles.flatMap { bundle ->
                    val collide = bundles.count { it.name.equals(bundle.name, ignoreCase = true) } > 1
                    val prefix = if (collide) "${bundle.scope.name.lowercase()}/" else ""
                    bundle.files.map { (rel, bytes) -> "$prefix${bundle.name}/$rel" to bytes }
                })
            }
            onResult(bytes)
        }
    }

    /** 切换技能的启用/禁用状态（写入对应作用域的 skills.json）。 */
    internal fun SettingsViewModel.setSkillEnabled(name: String, enabled: Boolean, scope: SkillScope) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { skillRepository.setSkillDisabled(name, !enabled, scope) }
            refreshSkills()
        }
    }

    /** 批量启用 / 停用技能（列表多选批量操作）：一次 IO 写完后只刷新一次列表。 */
    internal fun SettingsViewModel.setSkillsEnabled(targets: List<Pair<String, SkillScope>>, enabled: Boolean) {
        if (targets.isEmpty()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                targets.forEach { (name, scope) -> skillRepository.setSkillDisabled(name, !enabled, scope) }
            }
            refreshSkills()
        }
    }

    /**
     * 删除指定作用域的技能（删除其目录，不可恢复），完成后刷新列表。
     * 删除本体在 IO 线程跑（远程模式经 SFTP 递归删，不能在主线程）；期间 [skillDeleting] 置名供 UI 转圈。
     */
    internal fun SettingsViewModel.deleteSkill(name: String, scope: SkillScope) = deleteSkills(listOf(name to scope))

    /**
     * 批量删除技能（列表多选批量操作）。逐条串行删除，每删完一条从 [skillDeleting] 集合里移出；
     * 远程模式下 SFTP 递归删除较慢，串行可避免把连接压满，界面也能看出删到哪了。
     */
    internal fun SettingsViewModel.deleteSkills(targets: List<Pair<String, SkillScope>>) {
        if (targets.isEmpty() || _skillDeleting.value.isNotEmpty()) return
        _skillDeleting.value = targets.map { it.first }.toSet()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    targets.forEach { (name, scope) ->
                        skillRepository.deleteSkill(name, scope)
                        _skillDeleting.value = _skillDeleting.value - name
                    }
                }
                refreshSkills()
            } finally {
                _skillDeleting.value = emptySet()
            }
        }
    }

    /**
     * 保存技能。[originalName] 为编辑前的名称，新建时为 null；
     * 结果转成 [skillSaveState]，编辑页据此退回列表或就地报错。
     */
    internal fun SettingsViewModel.saveSkill(form: SkillForm, scope: SkillScope, originalName: String? = null) {
        if (_skillSaveState.value is SkillSaveState.Saving) return
        _skillSaveState.value = SkillSaveState.Saving
        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                skillRepository.save(form, scope, originalName)
            }
            _skillSaveState.value = if (error == null) {
                SkillSaveState.Saved
            } else {
                SkillSaveState.Failed(error)
            }
            if (error == null) refreshSkills()
        }
    }

    internal fun SettingsViewModel.clearSkillSaveState() {
        _skillSaveState.value = SkillSaveState.Idle
    }

    /**
     * 从所选 Markdown 文件导入技能：读取文本并写入指定作用域。
     * 扩展名不在白名单内直接报「类型不支持」，不落盘。
     */
    internal fun SettingsViewModel.importSkillFromMarkdown(uri: Uri, scope: SkillScope) {
        if (_skillImportState.value is SkillImportState.Running) return
        _skillImportState.value = SkillImportState.Running
        viewModelScope.launch {
            val report = withContext(Dispatchers.IO) {
                val name = queryDisplayName(uri)
                if (!name.hasExtension(SettingsViewModel.MARKDOWN_EXTENSIONS)) {
                    SkillImportReport(emptyList(), fatal = SkillImportError.UNSUPPORTED_FILE)
                } else {
                    runCatching {
                        val text = context.contentResolver.openInputStream(uri)
                            ?.bufferedReader()?.use { it.readText() }
                            ?: throw java.io.IOException("openInputStream returned null")
                        skillRepository.importMarkdown(text, name.substringBeforeLast('.'), scope)
                    }.getOrElse { SkillImportReport(emptyList(), fatal = SkillImportError.IO_FAILED) }
                }
            }
            finishSkillImport(report)
        }
    }

    /** 从所选 zip 压缩包导入技能（可含多个技能），写入指定作用域。 */
    internal fun SettingsViewModel.importSkillsFromZip(uri: Uri, scope: SkillScope) {
        if (_skillImportState.value is SkillImportState.Running) return
        _skillImportState.value = SkillImportState.Running
        viewModelScope.launch {
            val report = withContext(Dispatchers.IO) {
                val name = queryDisplayName(uri)
                if (!name.hasExtension(SettingsViewModel.ZIP_EXTENSIONS)) {
                    SkillImportReport(emptyList(), fatal = SkillImportError.UNSUPPORTED_FILE)
                } else {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            skillRepository.importZip(input, name.substringBeforeLast('.'), scope)
                        } ?: throw java.io.IOException("openInputStream returned null")
                    }.getOrElse { SkillImportReport(emptyList(), fatal = SkillImportError.INVALID_ARCHIVE) }
                }
            }
            finishSkillImport(report)
        }
    }

    /**
     * 从 GitHub 仓库地址拉取技能：解析 URL → 下载仓库源码 zip → 交给 [SkillRepository.importZip] 导入。
     * 地址非法返回 [SkillImportError.INVALID_URL]，下载失败返回 [SkillImportError.NETWORK_ERROR]，均不落盘。
     */
    internal fun SettingsViewModel.importSkillFromGithub(url: String, scope: SkillScope) {
        if (_skillImportState.value is SkillImportState.Running) return
        val ref = GithubRepoRef.parse(url)
        if (ref == null) {
            _skillImportState.value = SkillImportState.Done(
                SkillImportReport(emptyList(), fatal = SkillImportError.INVALID_URL)
            )
            return
        }
        _skillImportState.value = SkillImportState.Running
        viewModelScope.launch {
            val report = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = downloadGithubArchive(ref.archiveUrl())
                    skillRepository.importZip(ByteArrayInputStream(bytes), ref.repo, scope)
                }.getOrElse { e ->
                    FileLogger.w("SettingsViewModel", "从 GitHub 拉取技能失败: $url", e)
                    SkillImportReport(emptyList(), fatal = SkillImportError.NETWORK_ERROR)
                }
            }
            finishSkillImport(report)
        }
    }

    /** 下载 GitHub 源码 zip 到内存；HTTP 非 2xx 或响应体为空时抛异常。 */
    internal fun SettingsViewModel.downloadGithubArchive(downloadUrl: String): ByteArray {
        val request = Request.Builder()
            .url(downloadUrl)
            .header("User-Agent", "AiVerse-android")
            .get()
            .build()
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw java.io.IOException("HTTP ${response.code} for $downloadUrl")
            val body = response.body ?: throw java.io.IOException("Empty body for $downloadUrl")
            val bytes = body.bytes()
            if (bytes.isEmpty()) throw java.io.IOException("Empty body for $downloadUrl")
            return bytes
        }
    }

    internal suspend fun SettingsViewModel.finishSkillImport(report: SkillImportReport) {
        _skillImportState.value = SkillImportState.Done(report)
        if (report.imported.isNotEmpty()) refreshSkills()
    }

    internal fun SettingsViewModel.clearSkillImportState() {
        _skillImportState.value = SkillImportState.Idle
    }

    /** 查询所选文件的显示名（含扩展名）；取不到时回退到 URI 末段。 */
    internal fun SettingsViewModel.queryDisplayName(uri: Uri): String {
        val queried = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return queried ?: uri.lastPathSegment?.substringAfterLast('/').orEmpty()
    }

    /** 重新扫描子代理定义（进入设置页 / 删除后调用，反映盘上增删改）。 */
    internal fun SettingsViewModel.refreshSubAgents() {
        viewModelScope.launch {
            _subAgents.value = withContext(Dispatchers.IO) {
                val disabled = agentDefinitionRepository.disabledNames()
                val entries = try {
                    agentDefinitionRepository.listAll()
                } catch (error: java.io.IOException) {
                    if (error is java.io.InterruptedIOException) throw error
                    if (isTransientRemoteConfigError(error)) {
                        FileLogger.d("SettingsViewModel", "子代理清单等待 SSH 就绪")
                    } else {
                        FileLogger.w("SettingsViewModel", "子代理清单读取失败", error)
                    }
                    emptyList()
                }
                entries.map { entry ->
                    SubAgentUiEntry(
                        name = entry.definition.name,
                        description = entry.definition.description,
                        scope = entry.scope,
                        disabled = entry.definition.name.lowercase() in disabled,
                        providerId = entry.definition.providerId,
                        model = entry.definition.model,
                        reasoningEffort = entry.definition.reasoningEffort,
                        mode = entry.definition.mode,
                        allowedTools = entry.definition.allowedTools,
                        disallowedTools = entry.definition.disallowedTools,
                        inject = entry.definition.inject,
                        prompt = entry.definition.prompt,
                        filePath = entry.definition.filePath
                    )
                }
            }
        }
    }

    /** 切换子代理启用/禁用（写入对应作用域的 agents.json）；禁用后不再进主代理的可派发清单。 */
    internal fun SettingsViewModel.setSubAgentEnabled(name: String, enabled: Boolean, scope: AgentDefinitionScope) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { agentDefinitionRepository.setDisabled(name, !enabled, scope) }
            refreshSubAgents()
        }
    }

    /** 批量启用 / 停用子代理（列表多选批量操作）：一次 IO 写完后只刷新一次列表。 */
    internal fun SettingsViewModel.setSubAgentsEnabled(targets: List<Pair<String, AgentDefinitionScope>>, enabled: Boolean) {
        if (targets.isEmpty()) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                targets.forEach { (name, scope) -> agentDefinitionRepository.setDisabled(name, !enabled, scope) }
            }
            refreshSubAgents()
        }
    }

    /**
     * 保存子代理定义。[originalName] 为编辑前的名称，新建时为 null；
     * 结果转成 [subAgentSaveState]，编辑页据此退回列表或就地报错。
     */
    internal fun SettingsViewModel.saveSubAgent(
        form: AgentDefinitionForm,
        scope: AgentDefinitionScope,
        originalName: String? = null
    ) {
        if (_subAgentSaveState.value is SubAgentSaveState.Saving) return
        _subAgentSaveState.value = SubAgentSaveState.Saving
        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                agentDefinitionRepository.save(form, scope, originalName)
            }
            _subAgentSaveState.value = if (error == null) {
                SubAgentSaveState.Saved
            } else {
                SubAgentSaveState.Failed(error)
            }
            if (error == null) refreshSubAgents()
        }
    }

    internal fun SettingsViewModel.clearSubAgentSaveState() {
        _subAgentSaveState.value = SubAgentSaveState.Idle
    }

    /** 当前已注册的全部工具名（含 MCP 动态工具），供编辑页勾选工具白名单与黑名单。 */
    internal fun SettingsViewModel.availableToolNames(): List<String> = toolRegistry.getAvailableTools().map { it.name }

    /** 删除指定作用域的子代理定义文件（不可恢复），随后立即刷新列表。 */
    internal fun SettingsViewModel.deleteSubAgent(name: String, scope: AgentDefinitionScope) = deleteSubAgents(listOf(name to scope))

    /**
     * 批量删除子代理（列表多选批量操作）。语义同 [deleteSkills]：串行删、逐条报进度。
     */
    internal fun SettingsViewModel.deleteSubAgents(targets: List<Pair<String, AgentDefinitionScope>>) {
        if (targets.isEmpty() || _subAgentDeleting.value.isNotEmpty()) return
        _subAgentDeleting.value = targets.map { it.first }.toSet()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    targets.forEach { (name, scope) ->
                        agentDefinitionRepository.delete(name, scope)
                        _subAgentDeleting.value = _subAgentDeleting.value - name
                    }
                }
                refreshSubAgents()
            } finally {
                _subAgentDeleting.value = emptySet()
            }
        }
    }
