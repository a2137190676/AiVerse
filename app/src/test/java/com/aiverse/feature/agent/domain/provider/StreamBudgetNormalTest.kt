package com.aiverse.feature.agent.domain.provider

import org.junit.Test
class StreamBudgetNormalTest {
    @Test fun acceptsWithinLimit() { val b = StreamBudget(3); b.add("ab"); b.add("c") }
}
