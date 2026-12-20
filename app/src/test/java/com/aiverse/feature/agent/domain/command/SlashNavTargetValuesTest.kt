package com.aiverse.feature.agent.domain.command

import org.junit.Assert.assertTrue
import org.junit.Test
class SlashNavTargetValuesTest {
    @Test fun containsCoreTargets() { assertTrue(SlashNavTarget.entries.contains(SlashNavTarget.TERMINAL)) }
}
