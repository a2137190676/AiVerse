package com.aiverse.feature.agent.di

import com.aiverse.feature.agent.domain.dashboard.DashboardSource
import com.aiverse.feature.plugins.runtime.PluginDashboardSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** 将卡片面板数据来源绑定到插件运行时实现。 */
@Module
@InstallIn(SingletonComponent::class)
abstract class PluginDashboardModule {
    @Binds
    @Singleton
    abstract fun bindDashboardSource(impl: PluginDashboardSource): DashboardSource
}