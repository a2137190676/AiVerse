package com.aiverse.feature.plugins.runtime

import com.aiverse.core.util.FileLogger
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.put

/** 插件聊天展示转换：只把转换结果投影到 UI，不改写数据库里的原始消息。 */
@Singleton
class PluginChatDisplayService @Inject constructor(
    private val dispatcher: PluginHookDispatcher
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()
    private val attempts = LinkedHashMap<String, String>()
    private val _displays = MutableStateFlow<Map<String, String>>(emptyMap())
    val displays: StateFlow<Map<String, String>> = _displays.asStateFlow()
    private var sessionId: String? = null

    fun setSession(id: String?) {
        if (id == sessionId) return
        sessionId = id
        attempts.clear()
        if (_displays.value.isNotEmpty()) _displays.value = emptyMap()
    }

    fun request(sessionId: String?, messageId: String, text: String, active: Boolean) {
        if (!active || sessionId == null || text.isBlank()) return
        if (text.length > MAX_SOURCE_CHARS) return
        val key = "$sessionId\u0000$messageId"
        val fingerprint = hash("$text\u0000${active}")
        scope.launch {
            mutex.withLock {
                if (attempts[key] == fingerprint) return@launch
                attempts[key] = fingerprint
                if (attempts.size > MAX_ENTRIES) attempts.remove(attempts.keys.first())
            }
            val transformed = runCatching {
                dispatcher.transformChatMessageDisplay(sessionId, messageId, text)
            }.onFailure { FileLogger.w(TAG, "chat.message.display failed", it) }.getOrNull()
            mutex.withLock {
                if (this@PluginChatDisplayService.sessionId != sessionId) return@launch
                val current = _displays.value
                if (transformed == null || transformed == text) {
                    if (current.containsKey(messageId)) _displays.value = current - messageId
                } else {
                    _displays.value = (if (current.size >= MAX_ENTRIES) current - current.keys.first() else current) + (messageId to transformed)
                }
            }
        }
    }

    private fun hash(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

    companion object {
        private const val TAG = "PluginChatDisplay"
        private const val MAX_ENTRIES = 200
        private const val MAX_SOURCE_CHARS = 200_000
    }
}
