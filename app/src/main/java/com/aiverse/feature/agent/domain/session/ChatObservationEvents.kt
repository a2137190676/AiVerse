package com.aiverse.feature.agent.domain.session

/** 观察事件绑定的工作区标识；不同后端/路径生成稳定哈希。 */
data class ObservationWorkspaceRef(val key: String)

/**
 * agent 向插件等观察者发布会话事件的领域端口。
 *
 * agent / domain / run 层只依赖该接口，具体实现由插件运行时提供并通过 Hilt 绑定。
 */
interface ChatObservationEvents {
    fun captureWorkspaceRef(): ObservationWorkspaceRef?

    suspend fun sessionCreated(sessionId: String, source: String = "user", workspacePath: String? = null)

    suspend fun sessionSelected(previousSessionId: String?, sessionId: String, workspacePath: String? = null)

    suspend fun modelChanged(
        sessionId: String?,
        previousProviderId: String?,
        previousModel: String?,
        providerId: String?,
        model: String?,
        workspacePath: String? = null
    )

    suspend fun modeChanged(
        sessionId: String?,
        previousMode: String?,
        mode: String,
        source: String = "user",
        workspacePath: String? = null
    )

    suspend fun approvalChanged(
        sessionId: String?,
        requestId: String,
        kind: String,
        status: String
    )

    suspend fun messagesChanged(sessionId: String, workspacePath: String? = null)
}

/** 测试/无观察者场景的空实现；生产由插件运行时实现并通过 Hilt 提供。 */
object NoOpChatObservationEvents : ChatObservationEvents {
    override fun captureWorkspaceRef(): ObservationWorkspaceRef? = null
    override suspend fun sessionCreated(sessionId: String, source: String, workspacePath: String?) = Unit
    override suspend fun sessionSelected(previousSessionId: String?, sessionId: String, workspacePath: String?) = Unit
    override suspend fun modelChanged(sessionId: String?, previousProviderId: String?, previousModel: String?, providerId: String?, model: String?, workspacePath: String?) = Unit
    override suspend fun modeChanged(sessionId: String?, previousMode: String?, mode: String, source: String, workspacePath: String?) = Unit
    override suspend fun approvalChanged(sessionId: String?, requestId: String, kind: String, status: String) = Unit
    override suspend fun messagesChanged(sessionId: String, workspacePath: String?) = Unit
}
