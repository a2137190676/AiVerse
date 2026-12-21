package com.aiverse.feature.agent.domain.subagent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubagentModelResolverContractTest {
    private val selections = mapOf(
        SubagentModelTier.LIGHT to SubagentTierSelection("p1", "light-model"),
        SubagentModelTier.STANDARD to SubagentTierSelection("p2", "standard-model"),
        SubagentModelTier.STRONG to SubagentTierSelection("p3", "strong-model")
    )
    private val allAvailable: (String) -> Boolean = { true }

    @Test fun tierTokensParseCaseInsensitivelyWithWhitespace() {
        assertEquals(SubagentModelTier.LIGHT, SubagentModelTier.fromToken("light"))
        assertEquals(SubagentModelTier.STANDARD, SubagentModelTier.fromToken("  STANDARD "))
        assertEquals(SubagentModelTier.STRONG, SubagentModelTier.fromToken("Strong"))
        assertNull(SubagentModelTier.fromToken(null))
        assertNull(SubagentModelTier.fromToken(""))
        assertNull(SubagentModelTier.fromToken("heavy"))
    }

    @Test fun tierApiValuesAreStable() {
        assertEquals(listOf("light", "standard", "strong"), SubagentModelTier.entries.map { it.apiValue })
    }

    @Test fun configuredSelectionRequiresBothFieldsNonBlank() {
        assertTrue(SubagentTierSelection("p", "m").isConfigured)
        assertFalse(SubagentTierSelection("", "m").isConfigured)
        assertFalse(SubagentTierSelection("p", "").isConfigured)
        assertFalse(SubagentTierSelection("  ", "  ").isConfigured)
        assertFalse(SubagentTierSelection().isConfigured)
    }

    @Test fun noRequestedTierInheritsParentWithoutFallback() {
        val r = SubagentModelResolver.resolve(null, null, null, selections, allAvailable)
        assertNull(r.providerId)
        assertNull(r.model)
        assertNull(r.tier)
        assertNull(r.requestedTier)
        assertNull(r.fallback)
        assertTrue(r.inheritsParent)
    }

    @Test fun requestedUsableTierWins() {
        listOf(SubagentModelTier.LIGHT, SubagentModelTier.STANDARD, SubagentModelTier.STRONG).forEach { tier ->
            val r = SubagentModelResolver.resolve(tier, null, null, selections, allAvailable)
            assertEquals(tier, r.tier)
            assertEquals(tier, r.requestedTier)
            assertEquals(selections.getValue(tier).providerId, r.providerId)
            assertEquals(selections.getValue(tier).model, r.model)
            assertNull(r.fallback)
            assertFalse(r.inheritsParent)
        }
    }

    @Test fun definitionPinnedModelOverridesRequestedTier() {
        val r = SubagentModelResolver.resolve(
            SubagentModelTier.STRONG, "pinned-model", "pinned-provider", selections, allAvailable
        )
        assertEquals("pinned-model", r.model)
        assertEquals("pinned-provider", r.providerId)
        assertNull(r.tier)
        assertEquals(SubagentModelTier.STRONG, r.requestedTier)
        assertEquals(SubagentModelFallback.DEFINITION_PINNED, r.fallback)
        assertFalse(r.inheritsParent)
    }

    @Test fun definitionPinnedModelWithoutRequestedTierHasNoFallbackNote() {
        val r = SubagentModelResolver.resolve(null, "pinned", null, selections, allAvailable)
        assertEquals("pinned", r.model)
        assertNull(r.providerId)
        assertNull(r.requestedTier)
        assertNull(r.fallback)
    }

    @Test fun blankDefinitionModelIsNotPinned() {
        val r = SubagentModelResolver.resolve(SubagentModelTier.LIGHT, "  ", "p", selections, allAvailable)
        assertEquals("light-model", r.model)
        assertEquals(SubagentModelTier.LIGHT, r.tier)
        assertNull(r.fallback)
    }

    @Test fun unavailableStrongFallsBackToStandard() {
        val r = SubagentModelResolver.resolve(
            SubagentModelTier.STRONG, null, null, selections
        ) { it == "p2" }
        assertEquals(SubagentModelTier.STANDARD, r.tier)
        assertEquals("standard-model", r.model)
        assertEquals(SubagentModelTier.STRONG, r.requestedTier)
        assertEquals(SubagentModelFallback.TIER_UNAVAILABLE, r.fallback)
    }

    @Test fun unavailableLightFallsBackToStandard() {
        val r = SubagentModelResolver.resolve(
            SubagentModelTier.LIGHT, null, null, selections
        ) { it == "p2" }
        assertEquals("standard-model", r.model)
        assertEquals(SubagentModelTier.STANDARD, r.tier)
        assertEquals(SubagentModelTier.LIGHT, r.requestedTier)
        assertEquals(SubagentModelFallback.TIER_UNAVAILABLE, r.fallback)
    }

    @Test fun unavailableStandardDoesNotFallbackToItself() {
        val r = SubagentModelResolver.resolve(
            SubagentModelTier.STANDARD, null, null, selections
        ) { it == "p1" }
        assertNull(r.tier)
        assertNull(r.model)
        assertEquals(SubagentModelTier.STANDARD, r.requestedTier)
        assertEquals(SubagentModelFallback.TIER_UNAVAILABLE, r.fallback)
        assertTrue(r.inheritsParent)
    }

    @Test fun unconfiguredRequestedTierFallsBackToConfiguredStandard() {
        val map = mapOf(SubagentModelTier.STANDARD to SubagentTierSelection("p2", "std"))
        val r = SubagentModelResolver.resolve(SubagentModelTier.STRONG, null, null, map, allAvailable)
        assertEquals("std", r.model)
        assertEquals(SubagentModelTier.STANDARD, r.tier)
        assertEquals(SubagentModelFallback.TIER_UNAVAILABLE, r.fallback)
    }

    @Test fun noUsableTierInheritsParentAndExplainsFallback() {
        val empty = emptyMap<SubagentModelTier, SubagentTierSelection>()
        listOf(SubagentModelTier.LIGHT, SubagentModelTier.STANDARD, SubagentModelTier.STRONG).forEach { tier ->
            val r = SubagentModelResolver.resolve(tier, null, null, empty, allAvailable)
            assertTrue(r.inheritsParent)
            assertNull(r.providerId)
            assertNull(r.tier)
            assertEquals(tier, r.requestedTier)
            assertEquals(SubagentModelFallback.TIER_UNAVAILABLE, r.fallback)
        }
    }

    @Test fun partiallyConfiguredStandardIsIgnored() {
        val map = mapOf(SubagentModelTier.STANDARD to SubagentTierSelection("p2", ""))
        val r = SubagentModelResolver.resolve(SubagentModelTier.STRONG, null, null, map, allAvailable)
        assertTrue(r.inheritsParent)
        assertEquals(SubagentModelFallback.TIER_UNAVAILABLE, r.fallback)
    }
}
