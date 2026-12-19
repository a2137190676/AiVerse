package com.aiverse.feature.web.routes

import com.aiverse.feature.agent.presentation.AgentUIState
import com.aiverse.feature.agent.presentation.StreamingAssistantMessage
import com.aiverse.feature.agent.presentation.run.AgentRunManager
import com.aiverse.feature.web.StreamingEventDto
import io.ktor.server.routing.Route
import io.ktor.server.sse.heartbeat
import io.ktor.server.sse.sse
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

private val streamingJson = Json { encodeDefaults = true }

/**
 * SSE 流式路由：订阅 [AgentRunManager.streamingAssistants] 与 [AgentRunManager.agentStates]，
 * 按 sessionId 过滤，把正文/推理变化以 `type=streaming` 推送；本轮结束推 `type=completed`；
 * 本轮失败推 `type=error`。
 *
 * 网页端只解析 `data:` 行里的 JSON，并按 `payload.type` 分支，所以类型必须写在 data 里，
 * 不能只依赖 SSE 的 `event:` 字段。心跳每 15 秒一次，避免移动网络/代理把空闲连接掐掉。
 *
 * 收尾语义：`completed` 只在整轮运行真正结束（状态回到 Result/Idle）时发一次。
 * 工具循环里每条 assistant 消息落库后 `msg.settled` 也会变 true，但此时运行还在继续，
 * 不能发 completed，否则网页端会提前收掉流式气泡并停止等待；更不能再在 Result 状态把
 * 保留的 settled 快照重发一遍 streaming——那会让气泡重新冒出来且永远等不到收尾，
 * 页面上就出现「同一条回答显示两份」。
 */
fun Route.streamingRoutes(agentRunManager: AgentRunManager) {
    sse("/api/sessions/{id}/stream") {
        heartbeat {
            period = 15.seconds
        }

        val sessionId = call.parameters["id"]
        if (sessionId == null) {
            send(
                event = "error",
                data = streamingJson.encodeToString(
                    StreamingEventDto(type = "error", settled = true, message = "missing session id")
                )
            )
            return@sse
        }

        var completedSent = false
        var errorSent = false
        var sawRun = false

        fun isActive(state: AgentUIState?): Boolean =
            state is AgentUIState.Loading || state is AgentUIState.Streaming

        fun streamingPayload(msg: StreamingAssistantMessage): String =
            streamingJson.encodeToString(
                StreamingEventDto(
                    type = "streaming",
                    content = msg.content,
                    reasoning = msg.reasoning,
                    settled = msg.settled,
                    messageId = msg.messageId
                )
            )

        fun completedPayload(): String =
            streamingJson.encodeToString(StreamingEventDto(type = "completed", settled = true))

        fun errorPayload(message: String): String =
            streamingJson.encodeToString(
                StreamingEventDto(type = "error", settled = true, message = message)
            )

        // 先按当前状态回执一次，让「迟连接」的客户端立刻对齐：
        // - 运行中：补发当前流式快照；
        // - 失败态：补发错误；
        // - 空闲/已结束：补发 completed，网页端据此清掉残留的流式气泡并刷新消息。
        val snapshot = agentRunManager.streamingAssistants.value[sessionId]
        val initialState = agentRunManager.agentStates.value[sessionId]
        when {
            isActive(initialState) -> {
                sawRun = true
                if (snapshot != null) {
                    send(event = "streaming", data = streamingPayload(snapshot))
                }
            }
            initialState is AgentUIState.Error -> {
                errorSent = true
                send(event = "error", data = errorPayload(initialState.message))
            }
            else -> {
                completedSent = true
                send(event = "completed", data = completedPayload())
            }
        }

        // 同时监听流式正文与运行状态：正文只在运行中推送，收尾只看运行状态。
        combine(
            agentRunManager.streamingAssistants.map { it[sessionId] }.distinctUntilChanged(),
            agentRunManager.agentStates.map { it[sessionId] }.distinctUntilChanged()
        ) { msg, state -> msg to state }
            .distinctUntilChanged()
            .collect { (msg, state) ->
                val active = isActive(state)
                if (active) {
                    // 新一轮开始（或仍在同一轮工具循环里）：旧一轮的收尾标记清掉。
                    sawRun = true
                    completedSent = false
                    errorSent = false
                }

                if (state is AgentUIState.Error && !errorSent) {
                    errorSent = true
                    send(event = "error", data = errorPayload(state.message))
                    return@collect
                }

                if (active) {
                    if (msg != null) {
                        send(event = "streaming", data = streamingPayload(msg))
                    }
                    return@collect
                }

                // 非运行态：本轮确实跑过（sawRun）才补收尾，避免页面刚连上就绪态时误发多余事件。
                if (sawRun && !completedSent && !errorSent &&
                    (state is AgentUIState.Result || state is AgentUIState.Idle)
                ) {
                    completedSent = true
                    send(event = "completed", data = completedPayload())
                }
            }
    }
}