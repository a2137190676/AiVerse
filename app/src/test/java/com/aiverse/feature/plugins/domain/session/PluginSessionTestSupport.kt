package com.aiverse.feature.plugins.domain.session

internal fun testPluginSessionSummary(
    workflowId: String? = null,
    mode: String? = null
) = PluginSessionSummary(
    id = "plugin:source|session-1",
    sessionId = "session-1",
    sourceKey = "source",
    sourceTitle = "Source",
    pluginId = "demo.plugin",
    pluginName = "Demo",
    pluginVersion = "1.0.0",
    title = "Session",
    status = "idle",
    running = false,
    updatedAt = 1L,
    group = "g",
    hostName = "host",
    workspaceTitle = "workspace",
    workflowId = workflowId,
    mode = mode
)
