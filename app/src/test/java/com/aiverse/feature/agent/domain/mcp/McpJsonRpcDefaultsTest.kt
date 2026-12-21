package com.aiverse.feature.agent.domain.mcp

import org.junit.Assert.assertEquals
import org.junit.Test
class McpJsonRpcDefaultsTest {
    @Test fun requestDefaultsVersion() { assertEquals("2.0", JsonRpcRequest(1L, "init").jsonrpc) }
}
