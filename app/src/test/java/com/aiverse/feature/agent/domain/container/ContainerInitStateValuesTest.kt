package com.aiverse.feature.agent.domain.container

import org.junit.Assert.assertEquals
import org.junit.Test
class ContainerInitStateValuesTest {
    @Test fun retainsProcessedCount() { assertEquals(3, (ContainerInitState.ExtractingRootfs(3) as ContainerInitState.ExtractingRootfs).processed) }
}
