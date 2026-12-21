package com.aiverse.feature.plugins.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PluginWorkspaceModelRegistryTest {
    @Test
    fun workspaceModelFallsBackToBackendDefaultAndClearPluginRemovesAll() {
        val registry = PluginWorkspaceModelRegistry()
        registry.set("demo.backend:remote", null, "plugin:demo.backend:p1", "m-default")
        registry.set("demo.backend:remote", "ws-1", "plugin:demo.backend:p1", "m-ws")

        assertEquals("m-ws", registry.defaultModelFor("demo.backend:remote", "ws-1")?.model)
        assertEquals("m-default", registry.defaultModelFor("demo.backend:remote", "ws-2")?.model)
        assertNull(registry.defaultModelFor("other:remote", "ws-1"))

        registry.clearPlugin("demo.backend")
        assertNull(registry.defaultModelFor("demo.backend:remote", "ws-1"))
    }
}
