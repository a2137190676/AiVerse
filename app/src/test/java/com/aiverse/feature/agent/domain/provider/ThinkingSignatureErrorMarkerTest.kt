package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertNotNull
import org.junit.Test
class ThinkingSignatureErrorMarkerTest {
    @Test fun detectsMarker() { assertNotNull(thinkingSignatureError("Invalid `signature` in `thinking` block", emptyList())) }
}
