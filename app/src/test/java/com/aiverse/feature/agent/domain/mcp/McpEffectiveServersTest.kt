package com.aiverse.feature.agent.domain.mcp

import org.junit.Assert.assertEquals
import org.junit.Test

class McpEffectiveServersTest {

    @Test
    fun mergesUserAndPluginServers_userFirst() {
        val user = McpServerConfig(name = "github", url = "https://user.example/mcp")
        val plugin = McpServerConfig(name = "plugin__demo__search", url = "https://plugin.example/mcp")

        val merged = mergePluginMcpServers(listOf(user), listOf(plugin))

        assertEquals(listOf(user, plugin), merged)
    }

    @Test
    fun userConfigWinsOnSameName() {
        val user = McpServerConfig(name = "shared", url = "https://user.example/mcp")
        val plugin = McpServerConfig(name = "shared", url = "https://plugin.example/mcp")

        val merged = mergePluginMcpServers(listOf(user), listOf(plugin))

        assertEquals(listOf(user), merged)
    }

    @Test
    fun emptyPluginServersKeepsUserServers() {
        val user = listOf(McpServerConfig(name = "github", url = "https://user.example/mcp"))

        assertEquals(user, mergePluginMcpServers(user, emptyList()))
    }
}
