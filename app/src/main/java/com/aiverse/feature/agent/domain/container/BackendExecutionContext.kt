package com.aiverse.feature.agent.domain.container

import com.aiverse.feature.workspace.domain.model.Workspace
import kotlinx.coroutines.ThreadContextElement
import kotlinx.coroutines.asContextElement

/**
 * 一次后台运行固定下来的执行上下文：后端实例（可选）+ 工作区。
 *
 * 绑定后观察事件、工作区解析不再跟随 UI 当前选中的工作区；内置本地/远程后端没有注册
 * [ExecutionBackend] 实例，此时以工作区自身的 backendId/instanceId 作为实例身份。
 */
class BackendExecutionBinding(
    val backend: ExecutionBackend?,
    val workspace: Workspace?
) {
    val backendId: String = backend?.id ?: workspace?.backendId.orEmpty()
    val instanceId: String = backend?.instanceId ?: workspace?.instanceId.orEmpty()
    val environmentCacheKey: String = backend?.environmentCacheKey().orEmpty()

    /** 绑定工作区必须属于同一后端实例；显式绑定的插件后端必须仍注册为同一对象且环境未变化。 */
    fun isAvailable(registry: ExecutionBackendRegistry): Boolean {
        if (workspace != null && workspace.instanceId != instanceId) return false
        if (backend != null) {
            val current = registry.get(backendId) ?: return false
            if (current !== backend) return false
            if (current.id != backendId || current.instanceId != instanceId ||
                current.environmentCacheKey() != environmentCacheKey
            ) return false
        } else if (workspace != null && workspace.backendId.isNotBlank()) {
            // 插件后端在绑定时未解析到实例，不能假装仍可用。
            return false
        }
        return true
    }
}

object BackendExecutionContext {
    private val current = ThreadLocal<BackendExecutionBinding?>()

    fun binding(): BackendExecutionBinding? = current.get()

    fun bind(
        workspace: Workspace?,
        backend: ExecutionBackend? = null
    ): ThreadContextElement<BackendExecutionBinding?> =
        current.asContextElement(BackendExecutionBinding(backend, workspace))

    /** 把当前线程已有的绑定快照带进 runBlocking / 新线程。 */
    fun inherit(): ThreadContextElement<BackendExecutionBinding?> =
        current.asContextElement(current.get())
}
