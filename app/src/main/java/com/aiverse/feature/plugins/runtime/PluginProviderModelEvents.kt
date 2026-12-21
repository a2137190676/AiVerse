package com.aiverse.feature.plugins.runtime

import com.aiverse.feature.agent.domain.repository.ProviderModelEvents
import javax.inject.Inject

/** 将提供商模型变化转发给插件运行时；只路由给拥有该提供商的插件。 */
class PluginProviderModelEvents @Inject constructor(
    private val dispatcher: PluginHookDispatcher
) : ProviderModelEvents {
    override suspend fun modelsChanged(providerId: String, added: Collection<String>, removed: Collection<String>) {
        if (added.isEmpty() && removed.isEmpty()) return
        dispatcher.dispatchProviderModelsChanged(providerId, added, removed)
    }
}
