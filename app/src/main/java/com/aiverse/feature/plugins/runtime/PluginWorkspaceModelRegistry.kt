package com.aiverse.feature.plugins.runtime

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 插件为执行后端工作区声明的默认模型。 */
data class WorkspaceDefaultModel(val providerId: String, val model: String)

/**
 * 插件工作区默认模型注册表。
 * 键为 `backendId -> workspaceId`（空串表示后端级默认），读取时先精确匹配工作区，再回退后端级。
 */
@Singleton
class PluginWorkspaceModelRegistry @Inject constructor() {
    private val lock = Any()
    private val _models = MutableStateFlow<Map<String, Map<String, WorkspaceDefaultModel>>>(emptyMap())
    val models: StateFlow<Map<String, Map<String, WorkspaceDefaultModel>>> = _models.asStateFlow()

    fun set(backendId: String, workspaceId: String?, providerId: String, model: String) {
        val wsKey = workspaceId?.trim().orEmpty()
        synchronized(lock) {
            val backend = _models.value[backendId].orEmpty()
            _models.value = _models.value + (backendId to (backend + (wsKey to WorkspaceDefaultModel(providerId, model))))
        }
    }

    fun defaultModelFor(backendInstanceId: String, workspaceId: String?): WorkspaceDefaultModel? {
        val backend = _models.value[backendInstanceId] ?: return null
        val wsKey = workspaceId?.trim().orEmpty()
        return backend[wsKey] ?: backend[""]
    }

    fun clearPlugin(pluginId: String) {
        val prefix = "$pluginId:"
        synchronized(lock) {
            _models.value = _models.value.filterKeys { !it.startsWith(prefix) }
        }
    }

    fun clearBackend(backendId: String) {
        synchronized(lock) {
            _models.value = _models.value - backendId
        }
    }
}
