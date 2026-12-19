package com.aiverse.feature.agent.domain.container

import com.aiverse.feature.terminal.domain.TerminalSessionProvider
import com.aiverse.feature.workspace.domain.FileAccessProvider

/** 工作区发现策略：扫描目录 / 后端主动注册 / 混合模式。 */
enum class WorkspaceDiscoveryMode { SCAN, REGISTER, HYBRID }

/** 项目级 `.aiverse` 配置存储位置。 */
enum class ProjectConfigLocation { WORKSPACE_DIR, APP_PRIVATE_DIR }

data class BackendCapabilities(
    val filesystem: Boolean = true,
    val command: Boolean = true,
    val terminal: Boolean = true,
    val fileWatch: Boolean = false,
    val portForward: Boolean = false,
    val isRemoteEnvironment: Boolean = false,
    val workspaceDiscovery: WorkspaceDiscoveryMode = WorkspaceDiscoveryMode.SCAN,
    val projectConfigLocation: ProjectConfigLocation = ProjectConfigLocation.WORKSPACE_DIR
)

/** 统一执行后端抽象；插件后端 ID 为 `<pluginId>:<localId>`。 */
interface ExecutionBackend {
    val id: String
    val instanceId: String get() = id
    val displayName: String
    val capabilities: BackendCapabilities
    fun environmentDescription(): String
    fun environmentCacheKey(): String
    fun workspaceRootDisplay(workspacePath: String): String
    fun projectConfigKey(workspacePath: String): String
    val commandEngine: CommandEngine?
    val fileAccess: FileAccessProvider?
    val terminalSessionProvider: TerminalSessionProvider?
}
