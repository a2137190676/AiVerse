package com.aiverse.feature.agent.domain.mcp.auth

import org.junit.Assert.assertEquals
import org.junit.Test
class McpPkceVerifierLengthTest {
    @Test fun verifierHas43Chars() { assertEquals(43, McpPkce.generateCodeVerifier().length) }
}
