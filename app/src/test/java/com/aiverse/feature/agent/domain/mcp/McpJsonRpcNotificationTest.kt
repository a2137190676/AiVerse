package com.aiverse.feature.agent.domain.mcp

import org.junit.Assert.assertEquals
import org.junit.Test

class McpJsonRpcNotificationTest {
    @Test fun notificationHasVersion() { assertEquals("2.0", JsonRpcNotification("notifications/initialized").jsonrpc) }
}
