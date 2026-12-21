package com.aiverse.feature.agent.domain.provider

import com.aiverse.feature.settings.domain.model.ModelMetadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
class ReasoningMetadataNoneLevelTest {
    @Test fun noneBecomesCanDisable() {
        val capability = ModelMetadata(id = "m", contextTokens = 1, reasoningLevels = listOf("low", "none")).toReasoningCapability()
        assertTrue(capability?.canDisable == true)
        assertEquals(1, capability?.levels?.size)
    }
}
