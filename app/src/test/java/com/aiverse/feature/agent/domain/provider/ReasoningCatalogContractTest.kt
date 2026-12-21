package com.aiverse.feature.agent.domain.provider

import com.aiverse.feature.agent.domain.model.DisableFieldKind
import com.aiverse.feature.agent.domain.model.ReasoningCapability
import com.aiverse.feature.agent.domain.model.ReasoningCapability.DisableKind
import com.aiverse.feature.agent.domain.model.ReasoningCapability.Source
import com.aiverse.feature.agent.domain.model.ReasoningEffort
import com.aiverse.feature.agent.domain.model.ReasoningPlan
import com.aiverse.feature.agent.domain.model.ReasoningWire
import com.aiverse.feature.settings.domain.model.AIProviderConfig
import com.aiverse.feature.settings.domain.model.ProviderType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReasoningCatalogContractTest {
    private fun provider(type: ProviderType = ProviderType.OPENAI, responseApi: Boolean = false) =
        AIProviderConfig(id = "p", name = "n", type = type, apiKey = "k", baseUrl = "u", defaultModel = "m", useResponseApi = responseApi)

    private val known = ReasoningCapability(
        levels = listOf(ReasoningEffort.LOW, ReasoningEffort.MEDIUM, ReasoningEffort.HIGH),
        canDisable = true, disableKind = DisableKind.EFFORT_NONE,
        defaultLevel = ReasoningEffort.MEDIUM, source = Source.MODELS_DEV
    )

    @Test fun protocolSelectionFollowsProviderTypeAndEndpointFlag() {
        assertEquals(ReasoningProtocol.ANTHROPIC, reasoningProtocolOf(provider(ProviderType.ANTHROPIC)))
        assertEquals(ReasoningProtocol.GEMINI, reasoningProtocolOf(provider(ProviderType.GEMINI)))
        assertEquals(ReasoningProtocol.OPENAI_CHAT, reasoningProtocolOf(provider(ProviderType.OPENAI, false)))
        assertEquals(ReasoningProtocol.OPENAI_RESPONSES, reasoningProtocolOf(provider(ProviderType.OPENAI, true)))
        assertEquals(ReasoningProtocol.OPENAI_RESPONSES, reasoningProtocolOf(provider(ProviderType.CHATGPT_SUBSCRIPTION)))
        assertEquals(ReasoningProtocol.OPENAI_RESPONSES, reasoningProtocolOf(provider(ProviderType.GROK_SUBSCRIPTION)))
    }

    @Test fun capabilityReturnsUnknownForMissingProviderOrBlankModel() {
        assertEquals(ReasoningCapability.UNKNOWN, reasoningCapabilityOf(null, "m", emptyMap()))
        assertEquals(ReasoningCapability.UNKNOWN, reasoningCapabilityOf(provider(), "  ", emptyMap()))
    }

    @Test fun capabilityUsesDeclaredMetadataWhenKnown() {
        val meta = com.aiverse.feature.settings.domain.model.ModelMetadata(
            id = "m",
            contextTokens = 128_000,
            supportsReasoning = true,
            reasoningLevels = listOf("low", "high"),
            reasoningCanDisable = true,
            reasoningDefaultLevel = "high"
        )
        val cap = reasoningCapabilityOf(provider(), "m", mapOf(com.aiverse.feature.settings.domain.model.modelMetadataKey("p", "m") to meta))
        assertTrue(cap.isKnown)
        assertTrue(cap.levels.isNotEmpty())
        assertEquals(ReasoningEffort.HIGH, cap.defaultLevel)
    }

    @Test fun preferredOnLevelPrefersDefaultThenMediumThenLast() {
        assertEquals(ReasoningEffort.MEDIUM, known.preferredOnLevel())
        assertEquals(ReasoningEffort.HIGH, known.copy(defaultLevel = ReasoningEffort.HIGH).preferredOnLevel())
        assertEquals(ReasoningEffort.MEDIUM, known.copy(defaultLevel = ReasoningEffort.MAX).preferredOnLevel())
        assertEquals(ReasoningEffort.HIGH, known.copy(levels = listOf(ReasoningEffort.LOW, ReasoningEffort.HIGH), defaultLevel = null).preferredOnLevel())
        assertNull(known.copy(levels = emptyList(), defaultLevel = null).preferredOnLevel())
    }

    @Test fun selectableLevelsForUiDropsNoneAndHidesAllForUnknown() {
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.MEDIUM, ReasoningEffort.HIGH), known.selectableLevelsForUi())
        assertEquals(ReasoningEffort.entries.filter { it != ReasoningEffort.NONE }, ReasoningCapability.UNKNOWN.selectableLevelsForUi())
    }

    @Test fun thinkingToggleVisibleWhenDisableableOrUnknown() {
        assertTrue(known.showsThinkingToggle())
        assertFalse(known.copy(canDisable = false).showsThinkingToggle())
        assertTrue(ReasoningCapability.UNKNOWN.showsThinkingToggle())
    }

    @Test fun reasoningLevelsForUiHandlesKnownUnknownAndEmpty() {
        assertEquals(listOf(ReasoningEffort.NONE, ReasoningEffort.LOW, ReasoningEffort.MEDIUM, ReasoningEffort.HIGH), known.reasoningLevelsForUi())
        assertEquals(listOf(ReasoningEffort.LOW, ReasoningEffort.MEDIUM, ReasoningEffort.HIGH), known.copy(canDisable = false).reasoningLevelsForUi())
        assertEquals(ReasoningEffort.entries, known.copy(levels = emptyList(), canDisable = false).reasoningLevelsForUi())
        assertEquals(ReasoningEffort.entries, ReasoningCapability.UNKNOWN.reasoningLevelsForUi())
    }

    @Test fun wireSummaryCoversEveryWireShape() {
        assertEquals("effort=high", ReasoningPlan(ReasoningWire.Effort("high")).wireSummary())
        assertEquals("budget=1024", ReasoningPlan(ReasoningWire.Budget(1024)).wireSummary())
        assertEquals("thinking=disabled", ReasoningPlan(ReasoningWire.DisableToggle(DisableFieldKind.THINKING_TYPE)).wireSummary())
        assertEquals("enable_thinking=false", ReasoningPlan(ReasoningWire.DisableToggle(DisableFieldKind.ENABLE_THINKING)).wireSummary())
        assertEquals("effort=none", ReasoningPlan(ReasoningWire.DisableEffortNone).wireSummary())
        assertEquals("thinking=between_tools", ReasoningPlan(ReasoningWire.BetweenTools).wireSummary())
        assertEquals("omitted", ReasoningPlan(ReasoningWire.Omit).wireSummary())
    }

    @Test fun clampedFromReportsRequestedOnlyForDowngrades() {
        assertEquals(null, ReasoningPlan(ReasoningWire.Omit, reason = ReasoningPlan.Reason.FOLLOW_DEFAULT).clampedFrom("high"))
        assertEquals(null, ReasoningPlan(ReasoningWire.Omit, reason = ReasoningPlan.Reason.FOLLOW_DEFAULT).clampedFrom(null))
        assertEquals(null, ReasoningPlan(ReasoningWire.Omit, reason = ReasoningPlan.Reason.FOLLOW_DEFAULT).clampedFrom(" "))
        assertEquals("max", ReasoningPlan(ReasoningWire.Effort("high"), reason = ReasoningPlan.Reason.CLAMPED_DOWN).clampedFrom("max"))
        assertEquals("minimal", ReasoningPlan(ReasoningWire.Effort("low"), reason = ReasoningPlan.Reason.CLAMPED_UP).clampedFrom("minimal"))
        assertEquals("none", ReasoningPlan(ReasoningWire.Effort("low"), reason = ReasoningPlan.Reason.CANNOT_DISABLE).clampedFrom("none"))
        assertEquals(null, ReasoningPlan(ReasoningWire.Effort("high"), reason = ReasoningPlan.Reason.NONE).clampedFrom("high"))
    }

    @Test fun resolverPlanHandlesNullAutoAndInvalidEffort() {
        val omitted = ReasoningPlan(ReasoningWire.Omit, reason = ReasoningPlan.Reason.FOLLOW_DEFAULT)
        assertEquals(omitted, ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", null))
        assertEquals(omitted, ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "auto"))
        assertEquals(omitted, ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "default"))
        assertEquals(omitted, ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "not-a-level"))
    }

    @Test fun resolverPlanPassesThroughSupportedLevel() {
        val plan = ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "high", known)
        assertEquals(ReasoningWire.Effort("high"), plan.wire)
        assertEquals(ReasoningEffort.HIGH, plan.effectiveLevel)
        assertEquals(ReasoningPlan.Reason.NONE, plan.reason)
    }

    @Test fun resolverPlanClampsDownAndUp() {
        val down = ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "max", known)
        assertEquals(ReasoningWire.Effort("high"), down.wire)
        assertEquals(ReasoningPlan.Reason.CLAMPED_DOWN, down.reason)
        val up = ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "minimal", known)
        assertEquals(ReasoningWire.Effort("low"), up.wire)
        assertEquals(ReasoningPlan.Reason.CLAMPED_UP, up.reason)
    }

    @Test fun resolverDisableFollowsProtocolAndDisableKind() {
        val responses = ReasoningResolver.plan(ReasoningProtocol.OPENAI_RESPONSES, "m", "none", known)
        assertEquals(ReasoningWire.DisableEffortNone, responses.wire)
        assertEquals(ReasoningPlan.Reason.NONE, responses.reason)
        val chat = ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "none", known)
        assertEquals(ReasoningWire.Effort("none"), chat.wire)
        assertEquals(ReasoningPlan.Reason.ENDPOINT_MAY_IGNORE, chat.reason)
        val cannot = ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "m", "none", known.copy(canDisable = false))
        assertEquals(ReasoningWire.Effort("low"), cannot.wire)
        assertEquals(ReasoningPlan.Reason.CANNOT_DISABLE, cannot.reason)
        assertEquals(
            ReasoningWire.BetweenTools,
            ReasoningResolver.plan(ReasoningProtocol.ANTHROPIC, "claude-sonnet-5-5", "none", known.copy(disableKind = DisableKind.BETWEEN_TOOLS)).wire
        )
        assertEquals(
            ReasoningWire.Budget(0),
            ReasoningResolver.plan(ReasoningProtocol.GEMINI, "gemini-2.5-flash", "none", known.copy(disableKind = DisableKind.BUDGET_ZERO)).wire
        )
        val toggle = ReasoningResolver.plan(
            ReasoningProtocol.ANTHROPIC, "claude-opus-5-0", "none",
            known.copy(disableKind = DisableKind.TOGGLE_FIELD, effortWhileDisabled = ReasoningEffort.LOW)
        )
        assertEquals(ReasoningWire.DisableToggle(DisableFieldKind.THINKING_TYPE), toggle.wire)
        assertEquals("high", toggle.extraEffort)
        val unknownDisable = ReasoningResolver.plan(
            ReasoningProtocol.ANTHROPIC, "claude-opus-5-5", "none",
            known.copy(disableKind = DisableKind.UNSUPPORTED)
        )
        assertEquals(ReasoningPlan.Reason.CANNOT_DISABLE, unknownDisable.reason)
    }

    @Test fun resolverBudgetModelEmitsBudgetWire() {
        val budget = known.copy(budgetMin = 1024, budgetMax = 32_000)
        val anthropic = ReasoningResolver.plan(ReasoningProtocol.ANTHROPIC, "m", "high", budget)
        assertTrue(anthropic.wire is ReasoningWire.Budget)
        assertTrue((anthropic.wire as ReasoningWire.Budget).tokens >= 1024)
        val gemini = ReasoningResolver.plan(ReasoningProtocol.GEMINI, "m", "low", budget)
        assertTrue(gemini.wire is ReasoningWire.Budget)
        assertTrue((gemini.wire as ReasoningWire.Budget).tokens >= 1024)
    }

    @Test fun switchOnlyModelOmitsLevelsButKeepsKnownOrInferredReason() {
        val switchOnly = ReasoningCapability(canDisable = true, disableKind = DisableKind.TOGGLE_FIELD, source = Source.VENDOR_TABLE)
        val plan = ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "kimi-k2.5", "high", switchOnly)
        assertEquals(ReasoningWire.Omit, plan.wire)
        assertEquals(ReasoningPlan.Reason.UNSUPPORTED, plan.reason)
        val inferred = ReasoningResolver.plan(ReasoningProtocol.OPENAI_CHAT, "some-unknown-model", "high")
        assertEquals(ReasoningWire.Effort("high"), inferred.wire)
        assertEquals(ReasoningPlan.Reason.INFERRED, inferred.reason)
    }
}
