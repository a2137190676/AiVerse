package com.aiverse.feature.plugins.runtime

import com.aiverse.core.util.FileLogger
import com.aiverse.feature.agent.domain.workflow.AgentWorkflowRegistry
import com.aiverse.feature.agent.domain.workflow.WorkflowCapabilities
import com.aiverse.feature.agent.domain.workflow.WorkflowDescriptor
import com.aiverse.feature.plugins.domain.PluginManager
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 监听已启用插件流，把 `workflows[]` 注册进 [AgentWorkflowRegistry]，停用时撤销附件句柄。 */
@Singleton
class PluginWorkflowRegistrar @Inject constructor(
    private val pluginManager: PluginManager,
    private val runtimeManager: PluginRuntimeManager,
    private val workflowRegistry: AgentWorkflowRegistry,
    private val attachmentRegistry: PluginWorkflowAttachmentRegistry,
    private val workflowEventBus: PluginWorkflowEventBus,
    private val hookDispatcher: PluginHookDispatcher,
    private val workflowMessageStore: PluginSessionWorkflowMessageStore
) {
    private val started = AtomicBoolean(false)
    private var knownPluginIds: Set<String>? = null

    fun start(scope: CoroutineScope) {
        if (!started.compareAndSet(false, true)) return
        scope.launch {
            withContext(Dispatchers.IO) { runCatching { pluginManager.ensureLoaded() } }
            pluginManager.plugins.collectLatest { plugins ->
                val currentIds = plugins.map { it.id }.toSet()
                val removedIds = knownPluginIds?.minus(currentIds).orEmpty()
                knownPluginIds = currentIds
                removedIds.forEach { pluginId ->
                    runCatching { workflowMessageStore.deleteByPlugin(pluginId) }
                }
                val activeIds = plugins.filter { it.isActive }.map { it.id }.toSet()
                workflowRegistry.workflows.value.mapNotNull { it.pluginId }.distinct()
                    .filter { it !in activeIds }
                    .forEach { pluginId ->
                        workflowRegistry.unregisterPlugin(pluginId)
                        runCatching { attachmentRegistry.revokePlugin(pluginId) }
                    }
                plugins.filter { it.isActive }.forEach { plugin ->
                    runCatching { syncPlugin(plugin.id) }
                        .onFailure { FileLogger.w(TAG, "同步插件工作流失败: ${plugin.id}", it) }
                }
            }
        }
    }

    private fun syncPlugin(pluginId: String) {
        val plugin = pluginManager.plugins.value.firstOrNull { it.id == pluginId && it.isActive } ?: return
        val entries = plugin.content?.workflows.orEmpty().map { def ->
            val descriptor = WorkflowDescriptor(
                id = def.key,
                displayName = def.title.resolve("zh"),
                pluginId = pluginId,
                capabilities = WorkflowCapabilities(
                    streaming = def.capabilities.streaming,
                    tools = def.capabilities.tools,
                    compaction = def.capabilities.compaction,
                    titleGeneration = def.capabilities.titleGeneration,
                    attachments = def.capabilities.attachments
                )
            )
            descriptor to PluginAgentWorkflowAdapter(def, runtimeManager, attachmentRegistry, workflowEventBus, hookDispatcher)
        }
        workflowRegistry.syncPluginWorkflows(pluginId, entries)
    }

    private companion object { const val TAG = "PluginWorkflowRegistrar" }
}
