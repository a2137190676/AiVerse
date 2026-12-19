package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.workspace.domain.model.Workspace
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 插件动态注册工作区的内存注册表，按 backendId 隔离。 */
@Singleton
class PluginWorkspaceRegistry @Inject constructor() {
    private val lock = Any()
    private val _workspacesByBackend = MutableStateFlow<Map<String, List<Workspace>>>(emptyMap())
    val workspacesByBackend: StateFlow<Map<String, List<Workspace>>> = _workspacesByBackend.asStateFlow()

    fun workspacesFor(backendId: String): List<Workspace> = _workspacesByBackend.value[backendId].orEmpty()

    fun allWorkspaces(): List<Workspace> = _workspacesByBackend.value.values.flatten()

    fun upsert(backendId: String, items: List<Workspace>) {
        if (items.isEmpty()) return
        synchronized(lock) {
            val merged = LinkedHashMap<String, Workspace>()
            _workspacesByBackend.value[backendId].orEmpty().forEach { merged[it.id] = it }
            items.forEach { merged[it.id] = normalize(backendId, it) }
            _workspacesByBackend.value = _workspacesByBackend.value + (backendId to merged.values.toList())
        }
    }

    fun remove(backendId: String, ids: Collection<String>) {
        if (ids.isEmpty()) return
        val idSet = ids.toSet()
        synchronized(lock) {
            val current = _workspacesByBackend.value[backendId] ?: return
            val filtered = current.filterNot { it.id in idSet }
            _workspacesByBackend.value = if (filtered.isEmpty()) {
                _workspacesByBackend.value - backendId
            } else {
                _workspacesByBackend.value + (backendId to filtered)
            }
        }
    }

    fun set(backendId: String, items: List<Workspace>) {
        synchronized(lock) {
            val deduped = LinkedHashMap<String, Workspace>()
            items.forEach { deduped[it.id] = normalize(backendId, it) }
            _workspacesByBackend.value = if (deduped.isEmpty()) {
                _workspacesByBackend.value - backendId
            } else {
                _workspacesByBackend.value + (backendId to deduped.values.toList())
            }
        }
    }

    fun clearPlugin(pluginId: String) {
        val prefix = "$pluginId:"
        synchronized(lock) {
            _workspacesByBackend.value = _workspacesByBackend.value.filterKeys { !it.startsWith(prefix) }
        }
    }

    private fun normalize(backendId: String, item: Workspace): Workspace {
        require(item.id.isNotBlank()) { "workspace.id is required" }
        return item.copy(backendId = backendId, instanceId = backendId)
    }
}
