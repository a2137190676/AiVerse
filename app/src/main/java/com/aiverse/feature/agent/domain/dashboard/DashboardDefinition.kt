package com.aiverse.feature.agent.domain.dashboard

import com.aiverse.feature.plugins.domain.LocalizedText

/** 面板可以声明的刷新时机。 */
enum class DashboardRefreshReason(val wireName: String) {
    SESSION("session"),
    LLM("llm"),
    DONE("done"),
    MANUAL("manual"),
    BUTTON("button");

    companion object {
        val DEFAULT: Set<DashboardRefreshReason> = setOf(SESSION, DONE, MANUAL, BUTTON)

        fun fromWire(value: String): DashboardRefreshReason? =
            entries.firstOrNull { it.wireName == value.trim().lowercase() }
    }
}

/** 一个可渲染的卡片面板：既可以来自供应商脚本，也可以来自插件的 `contributes.dashboards`。 */
data class DashboardDefinition(
    val pluginId: String,
    val localId: String,
    val title: LocalizedText,
    val handler: String? = null,
    val scriptPath: String? = null,
    val refreshOn: Set<DashboardRefreshReason> = DashboardRefreshReason.DEFAULT
) {
    val key: String get() = "$pluginId:$localId"

    /** 日志和缓存 key 使用的稳定名称。 */
    val displayName: String get() = title.resolve("zh-CN").ifBlank { localId }
}