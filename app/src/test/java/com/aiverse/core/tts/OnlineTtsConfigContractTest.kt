package com.aiverse.core.tts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineTtsConfigContractTest {
    private fun config() = OnlineTtsConfig(baseUrl = "https://tts", apiKey = "k", model = "m", voice = "alloy", speed = 1.0f)

    @Test fun defaultsToAutoProvider() {
        assertEquals("auto", config().providerType)
        assertEquals("alloy", config().voice)
        assertEquals(1.0f, config().speed, 0.0001f)
    }

    @Test fun usableRequiresBaseUrlApiKeyAndModel() {
        assertTrue(config().isUsable)
        assertFalse(config().copy(baseUrl = "").isUsable)
        assertFalse(config().copy(baseUrl = "   ").isUsable)
        assertFalse(config().copy(apiKey = "").isUsable)
        assertFalse(config().copy(apiKey = " \t").isUsable)
        assertFalse(config().copy(model = "").isUsable)
        assertFalse(config().copy(model = "  ").isUsable)
    }

    @Test fun voiceAndSpeedDoNotAffectUsability() {
        assertTrue(config().copy(voice = "", speed = 2.5f).isUsable)
        assertTrue(config().copy(providerType = "openai").isUsable)
    }

    @Test fun copyChangesSingleFieldAndEqualityHolds() {
        val base = config()
        assertEquals(base, base.copy())
        assertEquals(base.hashCode(), base.copy().hashCode())
        assertEquals("openai", base.copy(providerType = "openai").providerType)
        assertEquals(2.0f, base.copy(speed = 2.0f).speed, 0f)
        assertTrue(base != base.copy(voice = "nova"))
    }
}
