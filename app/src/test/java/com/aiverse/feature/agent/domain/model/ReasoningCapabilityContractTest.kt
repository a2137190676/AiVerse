package com.aiverse.feature.agent.domain.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReasoningCapabilityContractTest {
    @Test fun unknownCapabilityHasSafeDefaults() {
        val u = ReasoningCapability.UNKNOWN
        assertTrue(u.levels.isEmpty())
        assertFalse(u.canDisable)
        assertEquals(ReasoningCapability.DisableKind.UNSUPPORTED, u.disableKind)
        assertNull(u.budgetMin)
        assertEquals(ReasoningCapability.Source.UNKNOWN, u.source)
        assertFalse(u.isKnown)
    }

    @Test fun knownSourcesMakeCapabilityKnown() {
        listOf(
            ReasoningCapability.Source.MODELS_DEV,
            ReasoningCapability.Source.VENDOR_TABLE,
            ReasoningCapability.Source.MANUAL,
            ReasoningCapability.Source.LEARNED
        ).forEach { src ->
            assertTrue(ReasoningCapability(source = src).isKnown)
        }
        assertFalse(ReasoningCapability(source = ReasoningCapability.Source.UNKNOWN).isKnown)
    }

    @Test fun selectableLevelsPrependsNoneOnlyWhenDisableAllowed() {
        val levels = listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH)
        assertEquals(levels, ReasoningCapability(levels = levels).selectableLevels)
        assertEquals(
            listOf(ReasoningEffort.NONE, ReasoningEffort.LOW, ReasoningEffort.HIGH),
            ReasoningCapability(levels = levels, canDisable = true).selectableLevels
        )
    }

    @Test fun dataEqualityCopyAndSerializationRoundTrip() {
        val c = ReasoningCapability(
            levels = listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), canDisable = true,
            disableKind = ReasoningCapability.DisableKind.TOGGLE_FIELD,
            effortWhileDisabled = ReasoningEffort.LOW,
            budgetMin = 100, budgetMax = 1000, defaultLevel = ReasoningEffort.HIGH,
            source = ReasoningCapability.Source.MANUAL
        )
        assertEquals(c, c.copy())
        assertEquals(c.copy(levels = listOf(ReasoningEffort.LOW)).hashCode(),
            c.copy(levels = listOf(ReasoningEffort.LOW)).hashCode())
        val decoded = Json.decodeFromString(ReasoningCapability.serializer(), Json.encodeToString(c))
        assertEquals(c, decoded)
    }

    @Test fun disableKindsAndSourcesAreStable() {
        assertEquals(
            listOf("TOGGLE_FIELD", "EFFORT_NONE", "BUDGET_ZERO", "BETWEEN_TOOLS", "UNSUPPORTED"),
            ReasoningCapability.DisableKind.entries.map { it.name }
        )
        assertEquals(
            listOf("MODELS_DEV", "VENDOR_TABLE", "MANUAL", "LEARNED", "UNKNOWN"),
            ReasoningCapability.Source.entries.map { it.name }
        )
    }
}
