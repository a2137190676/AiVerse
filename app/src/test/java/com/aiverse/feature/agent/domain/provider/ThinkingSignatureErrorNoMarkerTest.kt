package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertNull
import org.junit.Test
class ThinkingSignatureErrorNoMarkerTest {
    @Test fun ignoresOtherErrors() { assertNull(thinkingSignatureError("bad request", emptyList())) }
}
