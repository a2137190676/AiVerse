package com.aiverse.feature.agent.domain.session

import kotlinx.coroutines.runBlocking
import org.junit.Test

class NoOpMethodsNoThrowTest {
    @Test
    fun allMethodsAreSafe() = runBlocking {
        val o = NoOpChatObservationEvents
        o.sessionCreated("s")
        o.sessionSelected(null, "s")
        o.modelChanged("s", null, null, "p", "m")
        o.modeChanged("s", "PLAN", "BUILD", "user")
        o.approvalChanged("s", "r", "tool", "pending")
        o.messagesChanged("s")
    }
}
