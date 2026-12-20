package com.aiverse.feature.plugins.runtime

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.json.JsonObject

/** 轻量观察事件总线：业务层发布事件，插件 Hook 分发器订阅并转给声明的 observe hook。 */
@Singleton
class PluginObservationBus @Inject constructor() {
    private val _events = MutableSharedFlow<Pair<String, JsonObject>>(extraBufferCapacity = 128)
    val events: SharedFlow<Pair<String, JsonObject>> = _events.asSharedFlow()

    fun publish(event: String, payload: JsonObject) {
        _events.tryEmit(event to payload)
    }
}
