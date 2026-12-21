package com.aiverse.feature.agent.domain.mcp.auth

import org.junit.Assert.assertEquals
import org.junit.Test
class McpPkceChallengeKnownVectorTest {
    @Test fun matchesRfc7636Vector() {
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", McpPkce.codeChallengeS256("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"))
    }
}
