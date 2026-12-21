package com.aiverse.feature.agent.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReasoningPlanContractTest {
    @Test fun onlyDisableWiresRequestDisable() {
        assertFalse(ReasoningPlan(ReasoningWire.Effort("high")).isDisableRequested)
        assertFalse(ReasoningPlan(ReasoningWire.Budget(100)).isDisableRequested)
        assertFalse(ReasoningPlan(ReasoningWire.Omit).isDisableRequested)
        assertTrue(ReasoningPlan(ReasoningWire.DisableEffortNone).isDisableRequested)
        assertTrue(ReasoningPlan(ReasoningWire.BetweenTools).isDisableRequested)
        assertTrue(ReasoningPlan(ReasoningWire.DisableToggle(DisableFieldKind.THINKING_TYPE)).isDisableRequested)
        assertTrue(ReasoningPlan(ReasoningWire.DisableToggle(DisableFieldKind.ENABLE_THINKING)).isDisableRequested)
    }

    @Test fun planDefaultsToNoReasonAndNoExtraEffort() {
        val p = ReasoningPlan(ReasoningWire.Omit)
        assertEquals(ReasoningPlan.Reason.NONE, p.reason)
        assertEquals(null, p.effectiveLevel)
        assertEquals(null, p.extraEffort)
    }

    @Test fun wireDataEqualityAndCopy() {
        assertEquals(ReasoningWire.Effort("high"), ReasoningWire.Effort("high"))
        assertTrue(ReasoningWire.Effort("high") != ReasoningWire.Effort("low"))
        assertEquals(ReasoningWire.Budget(10), ReasoningWire.Budget(10))
        assertEquals(ReasoningWire.Omit, ReasoningWire.Omit)
        assertEquals(ReasoningWire.DisableEffortNone, ReasoningWire.DisableEffortNone)
    }

    @Test fun reasonEnumCoversAllFallbacks() {
        assertEquals(
            listOf("NONE", "CLAMPED_DOWN", "CLAMPED_UP", "CANNOT_DISABLE", "UNSUPPORTED", "INFERRED", "ENDPOINT_MAY_IGNORE", "FOLLOW_DEFAULT"),
            ReasoningPlan.Reason.entries.map { it.name }
        )
    }

    @Test fun disableFieldKindsAreStable() {
        assertEquals(listOf("THINKING_TYPE", "ENABLE_THINKING"), DisableFieldKind.entries.map { it.name })
    }

    @Test fun reasoningEffortApiValuesAndLookup() {
        assertEquals(
            listOf(ReasoningEffort.NONE, ReasoningEffort.AUTO, ReasoningEffort.MINIMAL, ReasoningEffort.LOW,
                ReasoningEffort.MEDIUM, ReasoningEffort.HIGH, ReasoningEffort.XHIGH, ReasoningEffort.MAX),
            ReasoningEffort.entries
        )
        ReasoningEffort.entries.forEach { assertEquals(it, ReasoningEffort.fromApiValue(it.apiValue)) }
        assertEquals(null, ReasoningEffort.fromApiValue(null))
        assertEquals(null, ReasoningEffort.fromApiValue("default"))
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), ReasoningEffort.fromValues(listOf("low", "bad", "high")))
    }
}
