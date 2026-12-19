package com.aiverse.feature.agent.domain.container

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 全局执行后端注册表：内置与插件后端统一按 ID 管理。 */
@Singleton
class ExecutionBackendRegistry @Inject constructor() {
    private val lock = Any()
    private val _backends = MutableStateFlow<Map<String, ExecutionBackend>>(emptyMap())
    val backends: StateFlow<Map<String, ExecutionBackend>> = _backends.asStateFlow()

    fun register(backend: ExecutionBackend) {
        synchronized(lock) { _backends.value = _backends.value + (backend.id to backend) }
    }

    fun unregister(id: String) {
        synchronized(lock) { _backends.value = _backends.value - id }
    }

    fun get(id: String): ExecutionBackend? = _backends.value[id]

    fun list(): List<ExecutionBackend> = _backends.value.values.toList()

    fun clearPlugin(pluginId: String) {
        val prefix = "$pluginId:"
        synchronized(lock) { _backends.value = _backends.value.filterKeys { !it.startsWith(prefix) } }
    }
}
