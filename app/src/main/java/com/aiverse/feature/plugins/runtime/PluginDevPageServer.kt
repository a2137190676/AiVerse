package com.aiverse.feature.plugins.runtime

import android.content.Context
import com.aiverse.R
import com.aiverse.core.util.FileLogger
import com.aiverse.feature.agent.domain.container.ContainerInstaller
import com.aiverse.feature.agent.domain.container.LinuxContainerEngine
import com.aiverse.feature.settings.data.repository.ExecutionMode
import com.aiverse.feature.settings.data.repository.ExecutionModeHolder
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** 正在运行的页面开发服务器；进程级登记，供页面加载与通信桥按插件 ID 读取。 */
object PluginDevPageServerState {
    class Server(val dir: File, val port: Int) {
        val origin: String get() = "http://127.0.0.1:$port"
    }

    @Volatile
    private var servers: Map<String, Server> = emptyMap()

    fun get(pluginId: String): Server? = servers[pluginId]

    fun ids(): Set<String> = servers.keys

    fun put(pluginId: String, dir: File, port: Int) {
        servers = servers + (pluginId to Server(dir, port))
    }

    fun remove(pluginId: String) {
        servers = servers - pluginId
    }

    fun clear() {
        servers = emptyMap()
    }

    /** 页面文件对应的开发地址；对应源码不存在时返回 null，页面继续使用构建产物。 */
    fun urlFor(pluginId: String, pageFile: String): String? {
        val server = get(pluginId) ?: return null
        val name = pageFile.substringAfterLast('/')
        if (!name.endsWith(".html") || !File(server.dir, "src/pages/$name").isFile) return null
        return "${server.origin}/$name"
    }
}

/** 容器内页面开发服务器进程：持有进程与最近输出行，供失活检测与退出回收。 */
private class RunningServer(val process: Process, @Volatile var lastOutput: String)

/**
 * 开发模式的页面开发服务器：在本地容器里用宿主自带的脚本为开发目录启动 Vite 开发服务器，
 * 页面从未编译的 Vue 源码加载并即时热更新。只在本地容器运行；远程模式下页面使用构建产物。
 */
@Singleton
class PluginDevPageServer @Inject constructor(
    private val installer: ContainerInstaller,
    private val engine: LinuxContainerEngine,
    private val executionModeHolder: ExecutionModeHolder,
    @param:ApplicationContext private val appContext: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processes = ConcurrentHashMap<String, RunningServer>()
    private val starting = ConcurrentHashMap.newKeySet<String>()

    /** 页面开发服务器可用：本地容器，且开发目录存在 src/pages 下的页面入口。 */
    fun supports(dir: File): Boolean =
        executionModeHolder.currentMode() == ExecutionMode.LOCAL_PROOT &&
            File(dir, "src/pages").listFiles()?.any { it.isFile && it.name.endsWith(".html") } == true

    fun isRunning(pluginId: String): Boolean = PluginDevPageServerState.get(pluginId) != null

    fun start(pluginId: String, dir: File) {
        if (isRunning(pluginId) || processes.containsKey(pluginId) || starting.contains(pluginId)) return
        starting.add(pluginId)
        scope.launch {
            try {
                var restarts = 0
                var server = launchServer(pluginId, dir) ?: return@launch
                processes[pluginId] = server
                while (true) {
                    if (!server.process.isAlive) break
                    // esbuild 子进程被系统杀掉后 Vite 不会自行恢复，只能重启开发服务器。
                    if (server.lastOutput.contains(ESBUILD_DEAD)) {
                        if (restarts >= MAX_RESTARTS) {
                            FileLogger.w(TAG, "页面开发服务器反复失去 esbuild，停止重启: $pluginId")
                            break
                        }
                        restarts++
                        FileLogger.w(TAG, "页面开发服务器失去 esbuild，重启 ($restarts): $pluginId")
                        stopProcess(server)
                        server = launchServer(pluginId, dir) ?: break
                        processes[pluginId] = server
                    }
                    delay(SERVER_POLL_MS)
                }
            } finally {
                PluginDevPageServerState.remove(pluginId)
                processes.remove(pluginId)
                starting.remove(pluginId)
            }
        }
    }

    fun stop(pluginId: String) {
        val server = processes.remove(pluginId) ?: return
        PluginDevPageServerState.remove(pluginId)
        starting.remove(pluginId)
        stopProcess(server)
    }

    fun stopAll() {
        processes.keys.toList().forEach(::stop)
    }

    private fun stopProcess(server: RunningServer) {
        runCatching {
            // 先发 Ctrl+C 让 Vite 清理退出；超时再强杀。
            server.process.outputStream.write(3)
            server.process.outputStream.flush()
            if (!server.process.waitFor(STOP_GRACE_MS, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                server.process.destroy()
            }
        }.onFailure { FileLogger.w(TAG, "关闭页面开发服务器失败", it) }
    }

    /** 启动服务器并等待它报告端口；失败或超时返回 null。 */
    private suspend fun launchServer(pluginId: String, dir: File): RunningServer? {
        val script = ensureScript() ?: return null
        val preferredPort = BASE_PORT + (pluginId.hashCode().rem(PORT_RANGE) + PORT_RANGE).rem(PORT_RANGE)
        val command = "cd ${quote(containerPathFor(dir))} && node ${quote(containerPathFor(script))} " +
            "${quote(containerPathFor(dir))} $preferredPort"
        val process = try {
            engine.startProotProcess(command, projectPath = null)
        } catch (e: Exception) {
            FileLogger.w(TAG, "启动页面开发服务器失败: $pluginId", e)
            return null
        }
        val running = RunningServer(process, "")
        val reader = Thread {
            runCatching {
                process.inputStream.bufferedReader().use { reader ->
                    while (true) {
                        val line = reader.readLine() ?: break
                        running.lastOutput = line
                    }
                }
            }
        }.apply { isDaemon = true; start() }
        val port = withTimeoutOrNull(START_TIMEOUT_MS) {
            var found: Int? = null
            while (found == null) {
                found = PORT_LINE.find(running.lastOutput)?.groupValues?.get(1)?.toIntOrNull()
                if (found != null) break
                if (!process.isAlive) break
                delay(SERVER_POLL_MS)
            }
            found
        }
        if (port == null) {
            FileLogger.w(TAG, "页面开发服务器未报告端口: $pluginId")
            stopProcess(running)
            reader.interrupt()
            return null
        }
        PluginDevPageServerState.put(pluginId, dir, port)
        FileLogger.i(TAG, "页面开发服务器已启动: $pluginId -> 127.0.0.1:$port")
        return running
    }

    /** 把 APK 内的开发服务器脚本释放到容器可见目录；内容一致时不重写。 */
    private fun ensureScript(): File? {
        val target = File(installer.aiverseDir, "lib/plugin-dev/$SCRIPT_NAME")
        // 旧版本把脚本放在 plugins/dev-tools/ 下，容易和已安装插件混淆；首次启动时清理。
        val legacy = File(installer.aiverseDir, "plugins/dev-tools/$SCRIPT_NAME")
        if (legacy.isFile && legacy.delete()) {
            legacy.parentFile?.takeIf { it.list()?.isEmpty() == true }?.delete()
        }
        return try {
            val bytes = appContext.assets.open("plugin-dev/$SCRIPT_NAME").use { it.readBytes() }
            if (!target.isFile || !target.readBytes().contentEquals(bytes)) {
                target.parentFile?.mkdirs()
                target.writeBytes(bytes)
            }
            target
        } catch (e: Exception) {
            FileLogger.w(TAG, "释放页面开发服务器脚本失败", e)
            null
        }
    }

    /** 宿主文件 → 容器内路径；仅对 aiverseDir 下的文件有效（与依赖准备同一映射）。 */
    private fun containerPathFor(file: File): String {
        val base = installer.aiverseDir
        val relative = runCatching { file.relativeTo(base).path }
            .getOrElse { file.absolutePath.trimStart('/') }
        return "/root/.aiverse/$relative"
    }

    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"

    private companion object {
        const val TAG = "PluginDevPages"
        const val SCRIPT_NAME = "page-dev-server.mjs"
        const val BASE_PORT = 5173
        const val PORT_RANGE = 2000
        const val START_TIMEOUT_MS = 30_000L
        const val SERVER_POLL_MS = 500L
        const val STOP_GRACE_MS = 1_500L
        const val MAX_RESTARTS = 5
        const val ESBUILD_DEAD = "The service is no longer running"
        val PORT_LINE = Regex("AICODE_PAGE_DEV_PORT=(\\d+)")
    }
}
