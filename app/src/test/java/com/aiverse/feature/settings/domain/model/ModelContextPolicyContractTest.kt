package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelContextPolicyContractTest {
    @Test fun preserveRecentTokensUsesOneEighthWithClamp() {
        assertEquals(2_000, ModelContextPolicy.preserveRecentTokens(0))
        assertEquals(2_000, ModelContextPolicy.preserveRecentTokens(8_000))
        assertEquals(4_000, ModelContextPolicy.preserveRecentTokens(32_000))
        assertEquals(128_000, ModelContextPolicy.preserveRecentTokens(2_000_000))
    }

    @Test fun estimateTokensCeilsDivision() {
        assertEquals(0, ModelContextPolicy.estimateTokens(0))
        assertEquals(1, ModelContextPolicy.estimateTokens(1))
        assertEquals(1, ModelContextPolicy.estimateTokens(4))
        assertEquals(2, ModelContextPolicy.estimateTokens(5))
        assertEquals(3, ModelContextPolicy.estimateTokens(7, charsPerToken = 3))
    }

    @Test fun estimateTextTokensCountsNonAsciiAsOneTokenEach() {
        assertEquals(0, ModelContextPolicy.estimateTextTokens(""))
        assertEquals(2, ModelContextPolicy.estimateTextTokens("abcdefgh"))
        assertEquals(3, ModelContextPolicy.estimateTextTokens("你好吗"))
        assertEquals(3, ModelContextPolicy.estimateTextTokens("ab你"))
        assertEquals(4, ModelContextPolicy.estimateTextTokens("abcd你"))
    }

    @Test fun outputReserveDefaultsAndClamps() {
        val default = ModelMetadata("m", contextTokens = 128_000)
        assertEquals(6_400, ModelContextPolicy.outputReserveTokens(default))
        assertEquals(1_000, ModelContextPolicy.outputReserveTokens(ModelMetadata("m", contextTokens = 4_000)))
        assertEquals(8_192, ModelContextPolicy.outputReserveTokens(ModelMetadata("m", contextTokens = 200_000)))
        assertEquals(3_000, ModelContextPolicy.outputReserveTokens(ModelMetadata("m", contextTokens = 200_000, outputTokens = 3_000)))
        assertEquals(6_400, ModelContextPolicy.outputReserveTokens(ModelMetadata("m", contextTokens = 128_000, outputTokens = -1)))
    }

    @Test fun effectiveInputBudgetSubtractsReservedOutputAndHonoursCatalogLimit() {
        assertEquals(128_000 - 6_400, ModelContextPolicy.effectiveInputBudget(ModelMetadata("m", contextTokens = 128_000)))
        assertEquals(3_000, ModelContextPolicy.effectiveInputBudget(ModelMetadata("m", contextTokens = 4_000)))
        assertEquals(2_000, ModelContextPolicy.effectiveInputBudget(ModelMetadata("m", contextTokens = 128_000, inputTokens = 2_000)))
        assertEquals(121_600, ModelContextPolicy.effectiveInputBudget(ModelMetadata("m", contextTokens = 128_000, inputTokens = 999_999)))
        assertTrue(ModelContextPolicy.effectiveInputBudget(ModelMetadata("m", contextTokens = 100, outputTokens = 100)) >= 1)
    }
}
