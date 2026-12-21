package com.aiverse.feature.agent.domain.provider

import com.aiverse.feature.settings.domain.model.ModelMetadata
import org.junit.Assert.assertNull
import org.junit.Test
class ReasoningMetadataEmptyTest {
    @Test fun emptyMetadataReturnsNull() { assertNull(ModelMetadata(id = "m", contextTokens = 1).toReasoningCapability()) }
}
