package com.aiverse.feature.agent.domain.workflow

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WorkflowNotFoundException(workflowId: String) : IllegalArgumentException("WORKFLOW_NOT_FOUND: $workflowId")

data class WorkflowCapabilities(
    val streaming: Boolean = true,
    val tools: Boolean = true,
    val compaction: Boolean = false,
    val titleGeneration: Boolean = false,
    val attachments: Boolean = false
)

data class WorkflowDescriptor(
    val id: String,
    val displayName: String,
    val pluginId: String? = null,
    val capabilities: WorkflowCapabilities = WorkflowCapabilities()
)

/** Agent 工作流注册表：内置工作流兜底，插件工作流按 `<pluginId>:<localId>` 注册与解析。 */
@Singleton
class AgentWorkflowRegistry @Inject constructor(
    private val defaultWorkflow: AgentWorkflow
) {
    private val lock = Any()
    private val builtinDescriptor = WorkflowDescriptor(BUILTIN_WORKFLOW_ID, "内置 Agent 工作流")
    private val pluginEntries = LinkedHashMap<String, Pair<WorkflowDescriptor, AgentWorkflow>>()
    private val _workflows = MutableStateFlow(listOf(builtinDescriptor))
    val workflows: StateFlow<List<WorkflowDescriptor>> = _workflows.asStateFlow()

    fun resolve(workflowId: String?): AgentWorkflow {
        if (workflowId.isNullOrBlank() || workflowId == BUILTIN_WORKFLOW_ID) return defaultWorkflow
        return synchronized(lock) { pluginEntries[workflowId]?.second ?: throw WorkflowNotFoundException(workflowId) }
    }

    fun normalizeWorkflowId(workflowId: String?): String? {
        val raw = workflowId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return if (raw == BUILTIN_WORKFLOW_ID) null else raw
    }

    fun findDescriptor(workflowId: String?): WorkflowDescriptor? {
        if (workflowId.isNullOrBlank()) return null
        if (workflowId == BUILTIN_WORKFLOW_ID) return builtinDescriptor
        return synchronized(lock) { pluginEntries[workflowId]?.first }
    }

    fun syncPluginWorkflows(pluginId: String, entries: List<Pair<WorkflowDescriptor, AgentWorkflow>>) {
        if (pluginId.isBlank()) return
        synchronized(lock) {
            pluginEntries.entries.removeAll { it.value.first.pluginId == pluginId }
            val prefix = "$pluginId:"
            for ((descriptor, workflow) in entries) {
                if (descriptor.id == BUILTIN_WORKFLOW_ID || !descriptor.id.startsWith(prefix)) continue
                val owner = pluginEntries[descriptor.id]?.first?.pluginId
                if (owner != null && owner != pluginId) continue
                val normalized = if (descriptor.pluginId == pluginId) descriptor else descriptor.copy(pluginId = pluginId)
                pluginEntries[descriptor.id] = normalized to workflow
            }
            publishLocked()
        }
    }

    fun unregisterPlugin(pluginId: String) {
        synchronized(lock) {
            if (pluginEntries.entries.removeAll { it.value.first.pluginId == pluginId }) publishLocked()
        }
    }

    private fun publishLocked() {
        _workflows.value = listOf(builtinDescriptor) + pluginEntries.values.map { it.first }
    }

    companion object { const val BUILTIN_WORKFLOW_ID = "builtin:stateful-agent" }
}
