package com.aiverse.feature.agent.domain.dashboard

import com.aiverse.feature.settings.domain.model.DashboardContext
import com.aiverse.feature.settings.domain.model.ProviderDashboardResult
import kotlinx.coroutines.flow.Flow

/** 卡片面板的数据来源：供应商脚本和插件自定义面板共用同一套刷新/提交协议。 */
interface DashboardSource {
    val definitions: Flow<List<DashboardDefinition>>

    /** 渲染面板卡片；返回 null 表示本次不展示该面板（不占位，之后按刷新时机再问）；失败抛异常。 */
    suspend fun render(definition: DashboardDefinition, context: DashboardContext): ProviderDashboardResult?

    suspend fun action(
        definition: DashboardDefinition,
        actionId: String,
        formValues: Map<String, Any>,
        context: DashboardContext
    ): ProviderDashboardResult?
}