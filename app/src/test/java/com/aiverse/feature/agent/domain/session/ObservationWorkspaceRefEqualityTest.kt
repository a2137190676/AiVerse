package com.aiverse.feature.agent.domain.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ObservationWorkspaceRefEqualityTest {
    @Test
    fun equalityUsesKey() {
        assertEquals(ObservationWorkspaceRef("k"), ObservationWorkspaceRef("k"))
        assertNotEquals(ObservationWorkspaceRef("k1"), ObservationWorkspaceRef("k2"))
    }
}
