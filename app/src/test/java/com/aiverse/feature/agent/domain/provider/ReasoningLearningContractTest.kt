package com.aiverse.feature.agent.domain.provider

import com.aiverse.feature.agent.domain.model.ReasoningCapability
import com.aiverse.feature.agent.domain.model.ReasoningCapability.DisableKind
import com.aiverse.feature.agent.domain.model.ReasoningCapability.Source
import com.aiverse.feature.agent.domain.model.ReasoningEffort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ReasoningLearningContractTest {
    @Before fun clearAll() = ReasoningLearning.clear()

    @Test fun parseReturnsNullWhenMessageMissingOrNoWhitelist() {
        assertNull(ReasoningLearning.parseSupportedLevels(null))
        assertNull(ReasoningLearning.parseSupportedLevels(""))
        assertNull(ReasoningLearning.parseSupportedLevels("   "))
        assertNull(ReasoningLearning.parseSupportedLevels("invalid request"))
        assertNull(ReasoningLearning.parseSupportedLevels("valid levels: unknown, foo"))
    }

    @Test fun parseReadsValidLevelsForm() {
        val levels = ReasoningLearning.parseSupportedLevels("level \"minimal\" not supported, valid levels: low, medium, high, xhigh, max")
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.MEDIUM, ReasoningEffort.HIGH, ReasoningEffort.XHIGH, ReasoningEffort.MAX), levels)
    }

    @Test fun parseReadsSupportedValuesFormAndQuotes() {
        val levels = ReasoningLearning.parseSupportedLevels("Unsupported value: 'none' is not supported with the 'gpt-6-astra' model. Supported values are: 'low', 'medium', 'high'.")
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.MEDIUM, ReasoningEffort.HIGH), levels)
    }

    @Test fun parseAcceptsOtherSeparatorsAndDeduplicates() {
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), ReasoningLearning.parseSupportedLevels("valid level: low, high, low"))
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.MEDIUM), ReasoningLearning.parseSupportedLevels("Supported values are: \"low\", \"medium\""))
    }

    @Test fun observeStoresLearnedCapabilityPerProviderAndModel() {
        val current = ReasoningCapability(
            levels = listOf(ReasoningEffort.LOW, ReasoningEffort.MEDIUM, ReasoningEffort.HIGH),
            canDisable = true, disableKind = DisableKind.EFFORT_NONE, source = Source.MODELS_DEV
        )
        ReasoningLearning.observe("p", "m", RuntimeException("valid levels: low, high"), current)
        val learned = ReasoningLearning.recall("p", "m")
        assertNotNull(learned)
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), learned!!.levels)
        assertEquals(Source.LEARNED, learned.source)
        assertFalse(learned.canDisable)
        assertEquals(DisableKind.UNSUPPORTED, learned.disableKind)
        assertNull(ReasoningLearning.recall("other", "m"))
    }

    @Test fun observeWithoutWhitelistOrWithBlankIdsDoesNothing() {
        ReasoningLearning.observe("p", "m", RuntimeException("boom"), null)
        assertNull(ReasoningLearning.recall("p", "m"))
        ReasoningLearning.observe("", "m", RuntimeException("valid levels: low"), null)
        ReasoningLearning.observe("p", "", RuntimeException("valid levels: low"), null)
        assertNull(ReasoningLearning.recall("", "m"))
        ReasoningLearning.observe("p", "m", null, null)
        assertNull(ReasoningLearning.recall("p", "m"))
    }

    @Test fun effortNoneDisableRemovedWhenWhitelistExcludesNone() {
        val current = ReasoningCapability(levels = emptyList(), canDisable = true, disableKind = DisableKind.EFFORT_NONE, source = Source.UNKNOWN)
        ReasoningLearning.observe("p", "m", RuntimeException("valid levels: low, high"), current)
        val learned = ReasoningLearning.recall("p", "m")!!
        assertFalse(learned.canDisable)
        assertEquals(DisableKind.UNSUPPORTED, learned.disableKind)
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), learned.levels)
    }

    @Test fun effortNoneWhitelistEnablesDisableWhenPreviouslyUnsupported() {
        val base = ReasoningCapability(levels = emptyList(), canDisable = false, disableKind = DisableKind.UNSUPPORTED, source = Source.VENDOR_TABLE)
        ReasoningLearning.observe("p", "m", RuntimeException("valid levels: none, low"), base)
        val learned = ReasoningLearning.recall("p", "m")!!
        assertTrue(learned.canDisable)
        assertEquals(DisableKind.EFFORT_NONE, learned.disableKind)
        assertEquals(listOf(ReasoningEffort.LOW), learned.levels)
    }

    @Test fun nonValueSpaceDisableKeptWhenWhitelistOmitsNone() {
        val base = ReasoningCapability(levels = listOf(ReasoningEffort.LOW), canDisable = true, disableKind = DisableKind.TOGGLE_FIELD, source = Source.VENDOR_TABLE)
        ReasoningLearning.observe("p", "m", RuntimeException("valid levels: low, high"), base)
        val learned = ReasoningLearning.recall("p", "m")!!
        assertTrue(learned.canDisable)
        assertEquals(DisableKind.TOGGLE_FIELD, learned.disableKind)
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), learned.levels)
    }

    @Test fun observeFallsBackToTableWhenCurrentNull() {
        ReasoningLearning.observe("p", "some-unknown-model-xyz", RuntimeException("valid levels: low, high"), null)
        val learned = ReasoningLearning.recall("p", "some-unknown-model-xyz")!!
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), learned.levels)
        assertEquals(Source.LEARNED, learned.source)
    }

    @Test fun clearSupportsModelProviderAndAll() {
        ReasoningLearning.observe("p1", "m1", RuntimeException("valid levels: low"), null)
        ReasoningLearning.observe("p1", "m2", RuntimeException("valid levels: low"), null)
        ReasoningLearning.observe("p2", "m1", RuntimeException("valid levels: low"), null)
        ReasoningLearning.clear("p1", "m1")
        assertNull(ReasoningLearning.recall("p1", "m1"))
        assertNotNull(ReasoningLearning.recall("p1", "m2"))
        ReasoningLearning.clear("p1", null)
        assertNull(ReasoningLearning.recall("p1", "m2"))
        assertNotNull(ReasoningLearning.recall("p2", "m1"))
        ReasoningLearning.clear(null, null)
        assertNull(ReasoningLearning.recall("p2", "m1"))
    }
}
