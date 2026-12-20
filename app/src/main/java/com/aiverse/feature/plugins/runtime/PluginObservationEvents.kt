package com.aiverse.feature.plugins.runtime

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** 聊天/工作区观察事件的宿主发布入口；由 ViewModel 与仓储在状态变化时调用。 */
@Singleton
class PluginObservationEvents @Inject constructor(
    private val bus: PluginObservationBus
) {
    fun sessionCreated(sessionId: String) {
        bus.publish("chat.session.created", buildJsonObject { put("sessionId", sessionId) })
    }

    fun sessionSelected(sessionId: String) {
        bus.publish("chat.session.selected", buildJsonObject { put("sessionId", sessionId) })
    }

    fun modelChanged(sessionId: String?, providerId: String?, model: String?) {
        bus.publish("chat.model.changed", buildJsonObject {
            put("sessionId", sessionId ?: "")
            put("providerId", providerId)
            put("model", model)
        })
    }

    fun modeChanged(sessionId: String?, mode: String) {
        bus.publish("chat.mode.changed", buildJsonObject {
            put("sessionId", sessionId ?: "")
            put("mode", mode)
        })
    }

    fun messagesChanged(sessionId: String, messageCount: Int) {
        bus.publish("chat.messages.changed", buildJsonObject {
            put("sessionId", sessionId)
            put("messageCount", messageCount)
        })
    }

    fun approvalChanged(callId: String, status: String) {
        bus.publish("chat.approval.changed", buildJsonObject {
            put("callId", callId)
            put("status", status)
        })
    }
}
