package com.aiverse.feature.agent.domain.mcp

import org.junit.Assert.assertNull
import org.junit.Test

class McpRpcResponseDefaultsTest {
    @Test fun idIsOptional() { assertNull(JsonRpcResponse().id) }
}
