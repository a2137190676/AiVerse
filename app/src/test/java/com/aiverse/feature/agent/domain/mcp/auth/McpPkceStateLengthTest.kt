package com.aiverse.feature.agent.domain.mcp.auth

import org.junit.Assert.assertEquals
import org.junit.Test
class McpPkceStateLengthTest {
    @Test fun stateHas43Chars() { assertEquals(43, McpPkce.generateState().length) }
}
