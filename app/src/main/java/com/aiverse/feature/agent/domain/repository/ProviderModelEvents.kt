package com.aiverse.feature.agent.domain.repository

/** 提供商模型列表变化事件端口；由设置层在保存用户编辑后的提供商配置时调用。 */
interface ProviderModelEvents {
    suspend fun modelsChanged(
        providerId: String,
        added: Collection<String>,
        removed: Collection<String>
    )
}
