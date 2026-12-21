package com.aiverse.feature.agent.domain.session

import org.junit.Assert.assertNull
import org.junit.Test

class NoOpCaptureNullTest {
    @Test
    fun captureReturnsNull() {
        assertNull(NoOpChatObservationEvents.captureWorkspaceRef())
    }
}
