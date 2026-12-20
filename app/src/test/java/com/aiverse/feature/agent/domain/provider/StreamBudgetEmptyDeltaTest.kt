package com.aiverse.feature.agent.domain.provider

import org.junit.Test

class StreamBudgetEmptyDeltaTest {
    @Test fun emptyDeltaIgnored() { val b = StreamBudget(1); repeat(100) { b.add("") } }
}
