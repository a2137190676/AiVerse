package com.aiverse.feature.agent.presentation.run

import com.aiverse.feature.agent.presentation.AgentUIState
import com.aiverse.feature.agent.presentation.WorkflowStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveSteeringPolicyTest {
    private fun canInterrupt(
        hasActiveJob: Boolean = true,
        isCancelling: Boolean = false,
        isRunningCommand: Boolean = false,
        hasRunningTools: Boolean = false,
        hasPreparingTool: Boolean = false,
        hasPendingToolInteraction: Boolean = false,
        state: AgentUIState = AgentUIState.Streaming,
        streamingSettled: Boolean? = false
    ) = LiveSteeringPolicy.canInterruptPureTextStreaming(
        hasActiveJob = hasActiveJob,
        isCancelling = isCancelling,
        isRunningCommand = isRunningCommand,
        hasRunningTools = hasRunningTools,
        hasPreparingTool = hasPreparingTool,
        hasPendingToolInteraction = hasPendingToolInteraction,
        state = state,
        streamingSettled = streamingSettled
    )

    @Test
    fun pureTextStreamingCanBeInterruptedImmediately() {
        assertTrue(canInterrupt())
        assertTrue(canInterrupt(state = AgentUIState.Loading))
    }

    @Test
    fun activeToolsAndPendingInteractionsAreNotInterrupted() {
        assertFalse(canInterrupt(hasRunningTools = true))
        assertFalse(canInterrupt(hasPreparingTool = true))
        assertFalse(canInterrupt(hasPendingToolInteraction = true))
    }

    @Test
    fun onlyUnsettledStreamingMessageWithFreeJobCanBeInterrupted() {
        assertFalse(canInterrupt(hasActiveJob = false))
        assertFalse(canInterrupt(isCancelling = true))
        assertFalse(canInterrupt(isRunningCommand = true))
        assertFalse(canInterrupt(state = AgentUIState.Idle))
        assertFalse(canInterrupt(state = AgentUIState.Result(WorkflowStatus.SUCCESS)))
        assertFalse(canInterrupt(streamingSettled = true))
        assertFalse(canInterrupt(streamingSettled = null))
    }
}
