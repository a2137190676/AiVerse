package com.aiverse.feature.plugins.runtime

import android.content.Context
import com.aiverse.R
import com.aiverse.feature.plugins.domain.PluginManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 依赖准备的界面状态；按插件 ID 隔离。 */
data class PluginDependencyUiState(
    val running: Boolean = false,
    val ready: Boolean? = null,
    val message: String? = null
)

/**
 * 插件运行时依赖准备的应用级入口。
 *
 * 实际准备流程由插件域承担，本单例负责串联与安装记录更新；离开插件页或设置页后准备继续，
 * 重进页面直接读取这里的状态。与上游 `PluginDependencyCoordinator` 行为一致。
 */
@Singleton
class PluginDependencyCoordinator @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val manager: PluginManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _states = MutableStateFlow<Map<String, PluginDependencyUiState>>(emptyMap())
    val states: StateFlow<Map<String, PluginDependencyUiState>> = _states.asStateFlow()

    fun start(pluginId: String) {
        if (pluginId.isBlank()) return
        if (_states.value[pluginId]?.running == true) return
        _states.update { it + (pluginId to PluginDependencyUiState(running = true)) }
        scope.launch {
            val state = try {
                when (val result = manager.prepareDependencies(pluginId)) {
                    is com.aiverse.feature.plugins.domain.PluginDependencyResult.Ready ->
                        PluginDependencyUiState(ready = true)
                    is com.aiverse.feature.plugins.domain.PluginDependencyResult.MissingRuntime ->
                        PluginDependencyUiState(ready = false, message = result.message)
                    is com.aiverse.feature.plugins.domain.PluginDependencyResult.Failed -> PluginDependencyUiState(
                        ready = false,
                        message = if (result.code == "STATE_NOT_SAVED") {
                            context.getString(R.string.plugins_dependencies_state_not_saved)
                        } else {
                            result.message
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                PluginDependencyUiState(
                    ready = false,
                    message = e.message ?: "依赖准备失败"
                )
            }
            _states.update { it + (pluginId to state) }
        }
    }
}
