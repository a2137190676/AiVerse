package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertFalse
import org.junit.Test
class KeyFailureClassifierNonKeyTest {
    @Test fun timeoutDoesNotQualify() { assertFalse(IllegalStateException("request timeout").isKeySwitchFailure()) }
}
