package com.aiverse.feature.agent.domain.session

import org.junit.Assert.assertEquals
import org.junit.Test

class ObservationWorkspaceRefKeyTest {
    @Test
    fun keepsKey() {
        assertEquals("workspace-hash", ObservationWorkspaceRef("workspace-hash").key)
    }
}
