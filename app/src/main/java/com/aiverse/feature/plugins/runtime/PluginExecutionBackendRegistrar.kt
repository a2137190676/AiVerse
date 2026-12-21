package com.aiverse.feature.plugins.runtime

import com.aiverse.core.util.FileLogger
import com.aiverse.feature.agent.domain.container.ExecutionBackendRegistry
import com.aiverse.feature.plugins.domain.PluginManager
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 监听已启用插件流，把 `executionBackends[]` 注册为全局执行后端，并同步其工作区列表。 */
@Singleton
class PluginExecutionBackendRegistrar @Inject constructor(
    private val pluginManager: PluginManager,
    private val runtimeManager: PluginRuntimeManager,
    private val backendRegistry: ExecutionBackendRegistry,
    private val workspaceRegistry: PluginWorkspaceRegistry,
    private val workspaceModelRegistry: PluginWorkspaceModelRegistry
) {
    private val started = AtomicBoolean(false)

    fun start(scope: CoroutineScope) {
        if (!started.compareAndSet(false, true)) return
        scope.launch {
            withContext(Dispatchers.IO) { runCatching { pluginManager.ensureLoaded() } }
            pluginManager.plugins.collectLatest { plugins ->
                val activeIds = plugins.filter { it.isActive }.map { it.id }.toSet()
                // 清理停用/卸载插件的后端与工作区
                backendRegistry.list().map { it.id.substringBefore(':') }.distinct()
                    .filter { it !in activeIds && backendRegistry.list().any { b -> b.id.startsWith("$it:") } }
                    .forEach { pluginId ->
                        backendRegistry.clearPlugin(pluginId)
                        workspaceRegistry.clearPlugin(pluginId)
                        workspaceModelRegistry.clearPlugin(pluginId)
                    }
                plugins.filter { it.isActive }.forEach { plugin ->
                    runCatching { syncPlugin(plugin.id) }
                        .onFailure { FileLogger.w(TAG, "同步插件执行后端失败: ${plugin.id}", it) }
                }
            }
        }
    }

    private suspend fun syncPlugin(pluginId: String) {
        val plugin = pluginManager.plugins.value.firstOrNull { it.id == pluginId && it.isActive } ?: return
        val defs = plugin.content?.executionBackends.orEmpty()
        val desired = defs.map { it.key }.toSet()
        backendRegistry.list().filter { it.id.startsWith("$pluginId:") && it.id !in desired }
            .forEach {
                backendRegistry.unregister(it.id)
                workspaceModelRegistry.clearBackend(it.id)
            }
        defs.forEach { def ->
            val adapter = PluginExecutionBackendAdapter(def, runtimeManager)
            backendRegistry.register(adapter)
            val workspaces = runCatching { adapter.listWorkspaces() }.getOrDefault(emptyList())
            if (workspaces.isNotEmpty()) workspaceRegistry.set(adapter.id, workspaces)
        }
    }

    private companion object { const val TAG = "PluginBackendRegistrar" }
}
