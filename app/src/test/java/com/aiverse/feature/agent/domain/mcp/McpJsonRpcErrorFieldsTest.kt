package com.aiverse.feature.agent.domain.mcp

import org.junit.Assert.assertEquals
import org.junit.Test
class McpJsonRpcErrorFieldsTest {
    @Test fun storesCodeAndMessage() { val e = JsonRpcError(-32601, "not found"); assertEquals(-32601, e.code); assertEquals("not found", e.message) }
}
