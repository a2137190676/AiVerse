package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertEquals
import org.junit.Test
class ThinkingSignatureMessageIdTest {
    @Test fun resolvesMessageId() {
        val e = thinkingSignatureError("Invalid signature in thinking block at messages.1.content.0", listOf("m0", "m1"))
        assertEquals("m1", e?.fromMessageId)
    }
}
