package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertTrue
import org.junit.Test
class KeyFailureClassifierQuotaTest {
    @Test fun quotaMessageQualifies() { assertTrue(IllegalStateException("insufficient_quota").isKeySwitchFailure()) }
}
