package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.container.BackendCapabilities
import com.aiverse.feature.agent.domain.container.CommandEngine
import com.aiverse.feature.agent.domain.container.CommandEvent
import com.aiverse.feature.agent.domain.container.CommandResult
import com.aiverse.feature.agent.domain.container.ContainerInitState
import com.aiverse.feature.agent.domain.container.ExecutionBackend
import com.aiverse.feature.agent.domain.container.ProjectConfigLocation
import com.aiverse.feature.agent.domain.container.WorkspaceDiscoveryMode
import com.aiverse.feature.plugins.domain.PluginHostException
import com.aiverse.feature.plugins.domain.PluginBackendConfigLocations
import com.aiverse.feature.plugins.domain.PluginBackendDiscoveryModes
import com.aiverse.feature.plugins.domain.newmodel.PluginExecutionBackendDefinition
import com.aiverse.feature.terminal.domain.TabFinishedEvent
import com.aiverse.feature.terminal.domain.TabInfo
import com.aiverse.feature.terminal.domain.TerminalSessionProvider
import com.aiverse.feature.workspace.domain.FileAccessProvider
import com.aiverse.feature.workspace.domain.FileEntry
import com.aiverse.feature.workspace.domain.FileReadTooLargeException
import com.aiverse.feature.workspace.domain.model.Workspace
import com.aiverse.feature.workspace.domain.model.WorkspaceType
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * 插件执行后端适配器：把清单中 `executionBackends[]` 声明的能力转成统一的 [ExecutionBackend]。
 * 通过 `backend.invoke` JSON-RPC 调用插件 handler，文件与命令能力真实转发给插件进程。
 */
class PluginExecutionBackendAdapter(
    private val definition: PluginExecutionBackendDefinition,
    private val runtimeManager: PluginRuntimeManager
) : ExecutionBackend {
    private val caps = definition.capabilities

    override val id: String = definition.key
    override val displayName: String get() = definition.name.resolve("zh")
    override val capabilities: BackendCapabilities = BackendCapabilities(
        filesystem = caps.filesystem,
        command = caps.command,
        terminal = caps.terminal,
        fileWatch = false,
        portForward = false,
        isRemoteEnvironment = caps.isRemoteEnvironment,
        workspaceDiscovery = when (caps.workspaceDiscovery) {
            PluginBackendDiscoveryModes.REGISTER -> WorkspaceDiscoveryMode.REGISTER
            PluginBackendDiscoveryModes.HYBRID -> WorkspaceDiscoveryMode.HYBRID
            else -> WorkspaceDiscoveryMode.SCAN
        },
        projectConfigLocation = when (caps.projectConfigLocation) {
            PluginBackendConfigLocations.WORKSPACE_DIR -> ProjectConfigLocation.WORKSPACE_DIR
            else -> ProjectConfigLocation.APP_PRIVATE_DIR
        }
    )

    override val commandEngine: CommandEngine = PluginCommandEngine()
    override val fileAccess: FileAccessProvider = PluginFileAccessProvider()
    override val terminalSessionProvider: TerminalSessionProvider? =
        if (caps.terminal && definition.handlers.terminal != null) PluginTerminalSessionProvider() else null

    override fun environmentDescription(): String = "$displayName（插件：${definition.pluginId}）"
    override fun environmentCacheKey(): String = "plugin:${definition.pluginId}:${definition.localId}:${definition.pluginVersion}"
    override fun workspaceRootDisplay(workspacePath: String): String = workspacePath.trim()
    override fun projectConfigKey(workspacePath: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(workspacePath.toByteArray())
        return "plugin-${definition.key.replace(Regex("[^A-Za-z0-9._-]"), "_")}-${digest.take(6).joinToString("") { "%02x".format(it) }}"
    }

    private suspend fun call(handler: String, args: JsonObject, timeoutMs: Long = CommandEngine.DEFAULT_TIMEOUT_MS): JsonObject {
        val result = runtimeManager.invoke(
            pluginId = definition.pluginId,
            version = definition.pluginVersion,
            runtime = definition.runtime,
            handler = handler,
            args = args,
            method = "backend.invoke",
            timeoutMs = timeoutMs
        )
        return unwrap(result)
    }

    private fun unwrap(element: JsonElement): JsonObject {
        val obj = element as? JsonObject ?: return JsonObject(emptyMap())
        (obj["result"] as? JsonObject)?.let { return it }
        if (obj["ok"] == JsonPrimitive(false)) {
            val msg = (obj["error"] as? JsonObject)?.get("message")?.let { (it as? JsonPrimitive)?.contentOrNull }
                ?: "plugin backend call failed"
            throw PluginHostException("BACKEND_CALL_FAILED", msg)
        }
        return obj
    }

    private fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.bool(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull
    private fun JsonObject.long(key: String): Long? = (this[key] as? JsonPrimitive)?.longOrNull

    suspend fun listWorkspaces(): List<Workspace> {
        val handler = definition.handlers.workspaceList ?: return emptyList()
        val obj = call(handler, buildJsonObject { put("backendId", id) })
        val arr = (obj["workspaces"] ?: obj["items"]) as? JsonArray ?: return emptyList()
        val defaultType = if (caps.isRemoteEnvironment) WorkspaceType.REMOTE else WorkspaceType.INTERNAL
        return arr.mapNotNull { parseWorkspace(it as? JsonObject ?: return@mapNotNull null, defaultType) }
    }

    suspend fun createWorkspace(name: String, parentId: String? = null): Workspace? {
        val handler = definition.handlers.workspaceCreate ?: return null
        val obj = call(handler, buildJsonObject {
            put("backendId", id); put("name", name)
            if (parentId != null) put("parentId", parentId)
        })
        val wsObj = obj["workspace"] as? JsonObject ?: obj
        val defaultType = if (caps.isRemoteEnvironment) WorkspaceType.REMOTE else WorkspaceType.INTERNAL
        return parseWorkspace(wsObj, defaultType)
    }

    suspend fun deleteWorkspace(workspaceId: String): Boolean {
        val handler = definition.handlers.workspaceDelete ?: return false
        val obj = call(handler, buildJsonObject { put("backendId", id); put("workspaceId", workspaceId) })
        return obj.bool("ok") ?: true
    }

    suspend fun selectWorkspace(workspace: Workspace): Boolean {
        val handler = definition.handlers.workspaceSelect ?: return true
        val obj = call(handler, buildJsonObject {
            put("backendId", id); put("workspaceId", workspace.id); put("name", workspace.name); put("path", workspace.path)
        })
        return obj.bool("ok") ?: true
    }

    private fun parseWorkspace(obj: JsonObject, defaultType: WorkspaceType): Workspace? {
        val name = obj.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val path = obj.str("path")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val wsId = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() }
            ?: throw PluginHostException("WORKSPACE_INVALID", "workspace.id is required")
        val available = obj.bool("available") ?: true
        val group = obj.str("group")?.trim().orEmpty()
        val capObj = obj["capabilities"] as? JsonObject ?: JsonObject(emptyMap())
        fun cap(key: String): Boolean = capObj.bool(key) ?: true
        return Workspace(
            name = name, path = path, type = defaultType, available = available,
            id = wsId, backendId = id, instanceId = id, group = group,
            canCreateChild = cap("createChild"), canDelete = cap("delete")
        )
    }

    private fun resolveDisplay(text: com.aiverse.feature.plugins.domain.LocalizedText): String = text.resolve("zh")

    internal inner class PluginCommandEngine : CommandEngine {
        private val _initProgress = MutableStateFlow<ContainerInitState>(ContainerInitState.Ready)
        override val initProgress = _initProgress.asStateFlow()

        private fun execArgs(command: String, projectPath: String?, timeoutMs: Long): JsonObject = buildJsonObject {
            put("backendId", id); put("command", command)
            if (projectPath != null) put("projectPath", projectPath)
            put("timeoutMs", timeoutMs)
        }

        override fun runCommandStream(command: String, projectPath: String?, timeoutMs: Long): Flow<CommandEvent> = flow {
            val result = runCommandSyncWithExit(command, projectPath, timeoutMs)
            if (result.output.isNotEmpty()) emit(CommandEvent.Line(result.output))
            emit(CommandEvent.Exit(result.exitCode))
        }

        override suspend fun runCommandSync(command: String, projectPath: String?, timeoutMs: Long): String =
            runCommandSyncWithExit(command, projectPath, timeoutMs).output

        override suspend fun runCommandSyncWithExit(command: String, projectPath: String?, timeoutMs: Long): CommandResult =
            withContext(Dispatchers.IO) {
                val handler = definition.handlers.exec
                    ?: throw IOException("执行后端缺少 exec handler: $id")
                val obj = call(handler, execArgs(command, projectPath, timeoutMs), timeoutMs)
                CommandResult(
                    output = obj.str("stdout") ?: obj.str("output") ?: obj.str("content") ?: "",
                    exitCode = obj.long("exitCode")?.toInt(),
                    outputTruncated = obj.bool("truncated") ?: false
                )
            }

        override suspend fun runCommandSyncUnbounded(command: String, projectPath: String?, timeoutMs: Long): CommandResult =
            runCommandSyncWithExit(command, projectPath, timeoutMs)

        override suspend fun runCommandSyncIfReady(command: String, projectPath: String?, timeoutMs: Long): CommandResult =
            runCommandSyncWithExit(command, projectPath, timeoutMs)

        override fun isContainerInstalled(): Boolean = true
        override fun isProvisioned(): Boolean = true
        override fun defaultShell(): String = "/bin/sh"
        override suspend fun ensureInstalled() = Unit
    }


    /** 基于插件 `terminal` handler 的终端会话实现。 */
    internal inner class PluginTerminalSessionProvider : TerminalSessionProvider {
        private val _tabFinishedEvents = MutableSharedFlow<TabFinishedEvent>(extraBufferCapacity = 16)
        override val tabFinishedEvents: SharedFlow<TabFinishedEvent> = _tabFinishedEvents.asSharedFlow()

        private fun terminalHandler(): String =
            definition.handlers.terminal ?: throw IllegalStateException("执行后端缺少 terminal handler: $id")

        override suspend fun startBackgroundCommand(
            command: String, title: String?, notify: Boolean, sourceSessionId: String?
        ): String {
            val meta = call(terminalHandler(), buildJsonObject {
                put("backendId", id)
                put("op", "start")
                put("command", command)
                if (title != null) put("title", title)
                put("notify", notify)
                if (sourceSessionId != null) put("sourceSessionId", sourceSessionId)
            })
            return meta.str("tabId")?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("插件 terminal.start 未返回有效的 tabId")
        }

        override fun sendInput(id: String, input: String, appendNewline: Boolean): Boolean =
            runBlocking(Dispatchers.IO) {
                runCatching {
                    call(terminalHandler(), buildJsonObject {
                        put("backendId", this@PluginExecutionBackendAdapter.id)
                        put("op", "send")
                        put("tabId", id)
                        put("input", input)
                        put("appendNewline", appendNewline)
                    }).bool("ok") ?: true
                }.getOrDefault(false)
            }

        override fun writeToTab(id: String, text: String): Boolean =
            runBlocking(Dispatchers.IO) {
                runCatching {
                    call(terminalHandler(), buildJsonObject {
                        put("backendId", this@PluginExecutionBackendAdapter.id)
                        put("op", "write")
                        put("tabId", id)
                        put("text", text)
                    }).bool("ok") ?: true
                }.getOrDefault(false)
            }

        override fun writeBytesToTab(id: String, vararg bytes: Int): Boolean =
            runBlocking(Dispatchers.IO) {
                runCatching {
                    val raw = ByteArray(bytes.size) { bytes[it].toByte() }
                    call(terminalHandler(), buildJsonObject {
                        put("backendId", this@PluginExecutionBackendAdapter.id)
                        put("op", "writeBytes")
                        put("tabId", id)
                        put("payloadBase64", java.util.Base64.getEncoder().encodeToString(raw))
                    }).bool("ok") ?: true
                }.getOrDefault(false)
            }

        override fun getTabOutput(id: String): String? = runBlocking(Dispatchers.IO) {
            runCatching {
                val meta = call(terminalHandler(), buildJsonObject {
                    put("backendId", this@PluginExecutionBackendAdapter.id)
                    put("op", "read")
                    put("tabId", id)
                })
                if (meta.bool("exists") == false) return@runCatching null
                meta.str("output") ?: meta.str("text") ?: meta.str("content")
            }.getOrNull()
        }

        override fun listTabs(): List<TabInfo> = runBlocking(Dispatchers.IO) {
            runCatching {
                val arr = call(terminalHandler(), buildJsonObject {
                    put("backendId", this@PluginExecutionBackendAdapter.id)
                    put("op", "list")
                })["tabs"] as? JsonArray ?: return@runCatching emptyList()
                arr.mapNotNull { el ->
                    val item = el as? JsonObject ?: return@mapNotNull null
                    if (item.str("ownerPluginId") != null) return@mapNotNull null
                    val tabId = item.str("id") ?: return@mapNotNull null
                    TabInfo(
                        id = tabId,
                        title = item.str("title") ?: tabId,
                        isBackground = item.bool("isBackground") ?: true,
                        running = item.bool("running") ?: false,
                        command = item.str("command")
                    )
                }
            }.getOrDefault(emptyList())
        }

        override fun closeTab(id: String): Boolean = runBlocking(Dispatchers.IO) {
            runCatching {
                call(terminalHandler(), buildJsonObject {
                    put("backendId", this@PluginExecutionBackendAdapter.id)
                    put("op", "close")
                    put("tabId", id)
                }).bool("ok") ?: true
            }.getOrDefault(false)
        }
    }

    internal inner class PluginFileAccessProvider : FileAccessProvider {
        private fun fsHandler(): String {
            if (!caps.filesystem) throw IOException("当前执行后端不支持文件系统操作: $id")
            return definition.handlers.fs ?: throw IOException("执行后端缺少 fs handler: $id")
        }

        private fun fsCall(op: String, path: String, extra: JsonObject = JsonObject(emptyMap())): JsonObject {
            return runBlocking(Dispatchers.IO) {
                val args = buildJsonObject {
                    put("backendId", id); put("op", op); put("path", path)
                    extra.forEach { (k, v) -> put(k, v) }
                }
                call(fsHandler(), args)
            }
        }

        private fun extractBytes(obj: JsonObject): ByteArray {
            obj.str("base64")?.let { return java.util.Base64.getDecoder().decode(it) }
            obj.str("payloadBase64")?.let { return java.util.Base64.getDecoder().decode(it) }
            obj.str("content")?.let { return it.toByteArray(Charsets.UTF_8) }
            return ByteArray(0)
        }

        override fun readFile(path: String): String {
            val obj = fsCall("readFile", path)
            return if (obj.containsKey("content")) obj.str("content").orEmpty()
            else extractBytes(obj).toString(Charsets.UTF_8)
        }

        override fun readLines(path: String): Sequence<String> = readFile(path).lineSequence()

        override fun writeFile(path: String, content: String, overwrite: Boolean, encoding: java.nio.charset.Charset) {
            fsCall("writeFile", path, buildJsonObject {
                put("overwrite", overwrite); put("encoding", encoding.name())
                put("content", content)
            })
        }

        override fun exists(path: String): Boolean = fsCall("stat", path).bool("exists") ?: false
        override fun isDirectory(path: String): Boolean {
            val obj = fsCall("stat", path)
            return (obj.bool("exists") ?: true) && (obj.bool("isDirectory") ?: obj.bool("isDir") ?: false)
        }
        override fun isFile(path: String): Boolean {
            val obj = fsCall("stat", path)
            return (obj.bool("exists") ?: true) && (obj.bool("isFile") ?: false)
        }
        override fun fileSize(path: String): Long = fsCall("stat", path).long("size") ?: 0L
        override fun lastModified(path: String): Long =
            fsCall("stat", path).long("lastModified") ?: fsCall("stat", path).long("mtime") ?: 0L
        override fun fingerprint(path: String): String? {
            val bytes = runCatching { readBytes(path) }.getOrNull() ?: return null
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            return "sha256:" + digest.joinToString("") { "%02x".format(it) }
        }
        override fun permissions(path: String): String = fsCall("stat", path).str("permissions") ?: "---"
        override fun listFiles(path: String): List<FileEntry> {
            val arr = fsCall("listFiles", path)["entries"] as? JsonArray ?: return emptyList()
            return arr.mapNotNull { el ->
                val item = el as? JsonObject ?: return@mapNotNull null
                val name = item.str("name") ?: return@mapNotNull null
                FileEntry(
                    name = name,
                    isDirectory = item.bool("isDirectory") ?: item.bool("isDir") ?: false,
                    size = item.long("size") ?: 0L,
                    lastModified = item.long("lastModified") ?: item.long("mtime") ?: 0L,
                    localFile = null,
                    permissions = item.str("permissions") ?: "---"
                )
            }
        }
        override fun listFilesRecursive(path: String, maxDepth: Int): List<String> {
            val obj = runCatching { fsCall("listFilesRecursive", path, buildJsonObject { put("maxDepth", maxDepth) }) }.getOrNull()
            val arr = (obj?.get("paths") ?: obj?.get("files")) as? JsonArray
            if (arr != null && obj?.bool("unsupported") != true) return arr.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
            val collected = mutableListOf<String>()
            fun walk(dir: String, rel: String, depth: Int) {
                if (depth > maxDepth) return
                listFiles(dir).forEach { entry ->
                    val childRel = if (rel.isEmpty()) entry.name else "$rel/${entry.name}"
                    val childPath = dir.trimEnd('/') + "/" + entry.name
                    if (entry.isDirectory) { if (depth < maxDepth) walk(childPath, childRel, depth + 1) }
                    else collected += childRel
                }
            }
            if (isDirectory(path)) walk(path, "", 1)
            return collected
        }
        override fun readBytes(path: String): ByteArray = extractBytes(fsCall("readBytes", path))
        override fun readBytes(path: String, maxBytes: Long): ByteArray {
            val bytes = extractBytes(fsCall("readBytes", path, buildJsonObject { put("maxBytes", maxBytes) }))
            if (bytes.size.toLong() > maxBytes) throw FileReadTooLargeException(maxBytes)
            return bytes
        }
        override fun resolvePath(path: String, followFinalLink: Boolean): String =
            fsCall("resolvePath", path, buildJsonObject { put("followFinalLink", followFinalLink) }).str("path") ?: path
        override fun writeBytes(path: String, bytes: ByteArray, overwrite: Boolean) {
            fsCall("writeBytes", path, buildJsonObject {
                put("overwrite", overwrite)
                put("payloadBase64", java.util.Base64.getEncoder().encodeToString(bytes))
            })
        }
        override fun writeStream(path: String, input: InputStream, overwrite: Boolean): Long {
            val bytes = input.readBytes()
            writeBytes(path, bytes, overwrite)
            return bytes.size.toLong()
        }
        override fun copyToLocal(path: String): File {
            val temp = File.createTempFile("aiverse_plugin_", ".tmp").apply { deleteOnExit() }
            temp.writeBytes(readBytes(path))
            return temp
        }
        override fun delete(path: String) { fsCall("delete", path) }
        override fun deleteRecursively(path: String) { fsCall("deleteRecursively", path) }
        override fun rename(path: String, newPath: String) { fsCall("rename", path, buildJsonObject { put("newPath", newPath) }) }
        override fun copy(path: String, newPath: String, overwrite: Boolean) {
            fsCall("copy", path, buildJsonObject { put("newPath", newPath); put("overwrite", overwrite) })
        }
        override fun move(path: String, newPath: String, overwrite: Boolean) {
            fsCall("move", path, buildJsonObject { put("newPath", newPath); put("overwrite", overwrite) })
        }
        override fun mkdirs(path: String) { fsCall("mkdirs", path) }
        override fun parentPath(path: String): String? {
            val trimmed = path.trim().trimEnd('/')
            if (trimmed.isEmpty() || trimmed == "/") return null
            val idx = trimmed.lastIndexOf('/')
            if (idx < 0) return null
            return if (idx == 0) "/" else trimmed.substring(0, idx)
        }
        override fun toDisplayPath(path: String): String = path
    }
}
