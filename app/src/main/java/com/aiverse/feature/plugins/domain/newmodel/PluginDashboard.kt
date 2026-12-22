package com.aiverse.feature.plugins.domain.newmodel

import com.aiverse.feature.agent.domain.dashboard.DashboardRefreshReason

/** 已加载的插件自定义面板定义；runtime 用于宿主通过 `dashboard.invoke` 调用其 handler。 */
data class PluginDashboard(
    val pluginId: String,
    val localId: String,
    val handler: String,
    val refreshOn: Set<DashboardRefreshReason>,
    val runtime: PluginRuntime,
    val pluginVersion: String
) {
    val key: String get() = "$pluginId:$localId"
}