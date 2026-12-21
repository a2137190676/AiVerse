package com.aiverse.feature.agent.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentModeContractTest {
    @Test fun permissivenessOrderingIsStable() {
        assertEquals(0, AgentMode.PLAN.permissiveness)
        assertEquals(1, AgentMode.BUILD.permissiveness)
        assertEquals(2, AgentMode.AUTO.permissiveness)
        assertEquals(1, AgentMode.EXPERT.permissiveness)
    }

    @Test fun limitedByNeverEscalatesBeyondParent() {
        listOf(AgentMode.PLAN, AgentMode.BUILD, AgentMode.AUTO, AgentMode.EXPERT).forEach { parent ->
            AgentMode.entries.forEach { child ->
                val got = child.limitedBy(parent)
                assertTrue(got.permissiveness <= parent.permissiveness)
                if (child.permissiveness <= parent.permissiveness) assertEquals(child, got) else assertEquals(parent, got)
            }
        }
    }

    @Test fun planParentRestrictsEveryChildToPlan() {
        AgentMode.entries.forEach { assertEquals(AgentMode.PLAN, it.limitedBy(AgentMode.PLAN)) }
    }

    @Test fun autoParentPreservesEverything() {
        AgentMode.entries.forEach { assertEquals(it, it.limitedBy(AgentMode.AUTO)) }
    }

    @Test fun buildAndExpertDoNotEscalateEachOther() {
        assertEquals(AgentMode.BUILD, AgentMode.EXPERT.limitedBy(AgentMode.BUILD))
        assertEquals(AgentMode.EXPERT, AgentMode.BUILD.limitedBy(AgentMode.EXPERT))
        assertEquals(AgentMode.EXPERT, AgentMode.EXPERT.limitedBy(AgentMode.EXPERT))
    }

    @Test fun enumOrderAndLabelsExist() {
        assertEquals(listOf("BUILD", "PLAN", "AUTO", "EXPERT"), AgentMode.entries.map { it.name })
        assertTrue(AgentMode.entries.all { it.labelRes != 0 && it.switchMessageRes != 0 })
    }

    @Test fun serviceTierStorageRoundTripAndDefault() {
        listOf(ServiceTier.STANDARD, ServiceTier.FAST, ServiceTier.ULTRAFAST).forEach { tier ->
            assertEquals(tier, ServiceTier.fromStored(tier.name))
        }
        assertEquals(ServiceTier.STANDARD, ServiceTier.fromStored(null))
        assertEquals(ServiceTier.STANDARD, ServiceTier.fromStored("bogus"))
        assertEquals(null, ServiceTier.STANDARD.wireValue)
        assertEquals("fast", ServiceTier.FAST.wireValue)
        assertEquals("ultrafast", ServiceTier.ULTRAFAST.wireValue)
    }

    @Test fun ultrafastOnlySupportedForGpt6Family() {
        assertEquals(true, ServiceTier.supports("gpt-6-preview", ServiceTier.ULTRAFAST))
        assertEquals(true, ServiceTier.supports("GPT-6-mini", ServiceTier.ULTRAFAST))
        assertEquals(false, ServiceTier.supports("gpt-4o", ServiceTier.ULTRAFAST))
        assertEquals(true, ServiceTier.supports("anything", ServiceTier.FAST))
        assertEquals(true, ServiceTier.supports("anything", ServiceTier.STANDARD))
    }
}
