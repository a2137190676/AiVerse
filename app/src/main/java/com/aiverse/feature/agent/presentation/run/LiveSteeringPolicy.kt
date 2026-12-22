package com.aiverse.feature.agent.presentation.run

import com.aiverse.feature.agent.presentation.AgentUIState

/**
 * 判断「立即插入给 AI」能否直接打断当前轮。
 *
 * 只有在没有工具执行/准备、没有待决授权或提问、且助手文本确实处于未结束的流式状态时，
 * 才能安全取消当前请求；其余情况继续走原有安全检查点注入，避免打断正在执行的工具。
 */
internal object LiveSteeringPolicy {
    fun canInterruptPureTextStreaming(
        hasActiveJob: Boolean,
        isCancelling: Boolean,
        isRunningCommand: Boolean,
        hasRunningTools: Boolean,
        hasPreparingTool: Boolean,
        hasPendingToolInteraction: Boolean,
        state: AgentUIState,
        streamingSettled: Boolean?
    ): Boolean {
        if (!hasActiveJob || isCancelling || isRunningCommand) return false
        if (hasRunningTools || hasPreparingTool || hasPendingToolInteraction) return false
        if (state !is AgentUIState.Streaming && state !is AgentUIState.Loading) return false
        return streamingSettled == false
    }
}
