package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.repository.ProviderModelEvents
import com.aiverse.feature.agent.domain.session.ChatObservationEvents
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** 将 agent 领域观察端口绑定到插件运行时实现。 */
@Module
@InstallIn(SingletonComponent::class)
abstract class PluginObservationModule {
    @Binds
    @Singleton
    abstract fun bindChatObservationEvents(impl: PluginObservationEvents): ChatObservationEvents

    @Binds
    @Singleton
    abstract fun bindProviderModelEvents(impl: PluginProviderModelEvents): ProviderModelEvents
}
