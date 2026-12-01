package com.aiverse.feature.settings.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 内置能力开关的同步内存缓存：App 启动阶段从三个 ToggleRepository 预热首帧值写入这里，
 * 供设置页各 ViewModel 构造时同步读取，避免进入设置页才冷读 DataStore、首帧先 null
 * 再纠正导致的入口行/详情一闪而过。
 *
 * 开关在设置页切换后，写 DataStore 的同时调对应 [setMemory] / [setTts] / [setScheduler]
 * 刷新缓存，即时生效。未预热完成前读回 null，此时入口不渲染，行为退化为现状，不会更差。
 */
@Singleton
class BuiltinToggleHolder @Inject constructor() {

    private val _memory = MutableStateFlow<Boolean?>(null)
    val memory: StateFlow<Boolean?> = _memory.asStateFlow()

    private val _tts = MutableStateFlow<Boolean?>(null)
    val tts: StateFlow<Boolean?> = _tts.asStateFlow()

    private val _scheduler = MutableStateFlow<Boolean?>(null)
    val scheduler: StateFlow<Boolean?> = _scheduler.asStateFlow()

    /** 启动预热：把三个 DataStore 首帧值一次性写入内存缓存。 */
    fun prefill(memory: Boolean, tts: Boolean, scheduler: Boolean) {
        _memory.value = memory
        _tts.value = tts
        _scheduler.value = scheduler
    }

    fun setMemory(enabled: Boolean) { _memory.value = enabled }

    fun setTts(enabled: Boolean) { _tts.value = enabled }

    fun setScheduler(enabled: Boolean) { _scheduler.value = enabled }

    fun currentMemory(): Boolean? = _memory.value

    fun currentTts(): Boolean? = _tts.value

    fun currentScheduler(): Boolean? = _scheduler.value
}
