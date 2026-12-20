package com.aiverse.feature.agent.domain.provider

import com.aiverse.feature.settings.domain.model.ModelMetadata
import org.junit.Assert.assertEquals
import org.junit.Test

class ReasoningMetadataBudgetOnlyTest {
    @Test fun budgetOnlyProducesCapability() {
        val capability = ModelMetadata(id = "m", contextTokens = 1, reasoningBudgetMin = 1024).toReasoningCapability()
        assertEquals(1024, capability?.budgetMin)
    }
}
