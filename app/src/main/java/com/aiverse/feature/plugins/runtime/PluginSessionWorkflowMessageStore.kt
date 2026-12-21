package com.aiverse.feature.plugins.runtime

import android.content.Context
import com.aiverse.feature.agent.presentation.AgentUIMessage
import com.aiverse.feature.agent.presentation.MessageRole
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.security.MessageDigest
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 外部插件会话的宿主工作流回合消息持久化：按 `sourceKey + sessionId` 稳定哈希建键，
 * 存放在应用私有 filesDir 下的 JSON 覆盖存储中，重启后按会话重新载入合并。
 */
@Singleton
class PluginSessionWorkflowMessageStore internal constructor(
    private val baseDir: File
) {

    @Serializable
    private data class StoredMessage(
        val id: String,
        val role: String,
        val content: String,
        val timestamp: Long,
        val toolName: String? = null,
        val toolArgs: String? = null,
        val isError: Boolean = false,
        val reasoning: String? = null
    )

    @Serializable
    private data class StoredEnvelope(
        val sourceKey: String = "",
        val sessionId: String = "",
        val messages: List<StoredMessage> = emptyList()
    )

    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    internal fun keyOf(sourceKey: String, sessionId: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$sourceKey\u0000$sessionId".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun load(sourceKey: String, sessionId: String): List<AgentUIMessage> = withContext(Dispatchers.IO) {
        mutex.withLock {
            readLocked(fileFor(sourceKey, sessionId)).map { it.toUiMessage() }
        }
    }

    suspend fun upsert(sourceKey: String, sessionId: String, message: AgentUIMessage) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = fileFor(sourceKey, sessionId)
            val current = readLocked(file).toMutableList()
            val stored = message.toStored()
            val index = current.indexOfFirst { it.id == stored.id }
            if (index >= 0) current[index] = stored else current += stored
            writeLocked(file, sourceKey, sessionId, current)
        }
    }

    suspend fun delete(sourceKey: String, sessionId: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = fileFor(sourceKey, sessionId)
            file.delete()
            file.parentFile?.deleteIfEmpty()
        }
    }

    /** 卸载插件或来源消失时清理该插件名下所有会话的工作流消息文件。 */
    suspend fun deleteByPlugin(pluginId: String) = withContext(Dispatchers.IO) {
        if (pluginId.isBlank()) return@withContext
        mutex.withLock {
            val prefix = "$pluginId:"
            baseDir.listFiles { file -> file.isFile && file.name.endsWith(".json") }.orEmpty().forEach { file ->
                val envelope = readEnvelopeLocked(file)
                if (envelope?.sourceKey?.startsWith(prefix) == true) {
                    file.delete()
                }
            }
            baseDir.deleteIfEmpty()
        }
    }

    private fun File.deleteIfEmpty() {
        if (isDirectory && listFiles().orEmpty().isEmpty()) delete()
    }

    private fun fileFor(sourceKey: String, sessionId: String): File = File(baseDir, "${keyOf(sourceKey, sessionId)}.json")

    private fun readLocked(file: File): List<StoredMessage> = readEnvelopeLocked(file)?.messages.orEmpty()

    private fun readEnvelopeLocked(file: File): StoredEnvelope? {
        if (!file.isFile) return null
        val raw = runCatching { file.readText() }.getOrNull() ?: return null
        runCatching { json.decodeFromString<StoredEnvelope>(raw) }.getOrNull()?.let { return it }
        // 兼容升级前的纯消息数组文件。
        return runCatching {
            StoredEnvelope(messages = json.decodeFromString<List<StoredMessage>>(raw))
        }.getOrNull()
    }

    private fun writeLocked(file: File, sourceKey: String, sessionId: String, messages: List<StoredMessage>) {
        if (messages.isEmpty()) {
            file.delete()
            return
        }
        val dir = file.parentFile
        if (dir != null && !dir.isDirectory) dir.mkdirs()
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.writeText(json.encodeToString(StoredEnvelope(sourceKey, sessionId, messages)))
        if (!temp.renameTo(file)) {
            file.writeText(temp.readText())
            temp.delete()
        }
    }

    private fun AgentUIMessage.toStored() = StoredMessage(
        id = id,
        role = role.name,
        content = content,
        timestamp = timestamp,
        toolName = toolName,
        toolArgs = toolArgs,
        isError = isError,
        reasoning = reasoning
    )

    private fun StoredMessage.toUiMessage() = AgentUIMessage(
        id = id,
        role = runCatching { MessageRole.valueOf(role) }.getOrDefault(MessageRole.ASSISTANT),
        content = content,
        timestamp = timestamp,
        toolName = toolName,
        toolArgs = toolArgs,
        isError = isError,
        reasoning = reasoning
    )

    companion object {
        internal const val DIRECTORY_NAME = "plugin-workflow-messages"
    }
}

@Module
@InstallIn(SingletonComponent::class)
object PluginWorkflowMessageStoreModule {
    @Provides
    @Singleton
    fun providePluginSessionWorkflowMessageStore(
        @ApplicationContext context: Context
    ): PluginSessionWorkflowMessageStore = PluginSessionWorkflowMessageStore(
        File(context.filesDir, PluginSessionWorkflowMessageStore.DIRECTORY_NAME)
    )
}

/**
 * 合并宿主持久化的工作流消息与当前页面回放：同 id 或同角色同正文视为同一条，
 * 避免插件页面回放与宿主覆盖存储各显示一遍。
 */
internal fun mergePersistedWorkflowMessages(
    replay: List<AgentUIMessage>,
    persisted: List<AgentUIMessage>
): List<AgentUIMessage> {
    if (persisted.isEmpty()) return replay
    val ids = replay.mapTo(HashSet()) { it.id }
    val signatures = replay.asSequence()
        .map { it.role to it.content.trim() }
        .filter { it.second.isNotEmpty() }
        .toHashSet()
    val appended = persisted.filter { message ->
        val signature = message.role to message.content.trim()
        message.id !in ids && !(signature.second.isNotEmpty() && signature in signatures)
    }
    if (appended.isEmpty()) return replay
    val merged = (replay + appended).toMutableList()
    // 用户提问若只存在于持久层，不能因为插件回放缺少该条就落到助手回复之后；按时间戳插回合理位置。
    val persistedUsers = appended.filter { it.role == MessageRole.USER }
    for (user in persistedUsers) {
        if (merged.firstOrNull()?.id == user.id) continue
        val currentIndex = merged.indexOfFirst { it.id == user.id }
        if (currentIndex <= 0) continue
        val earlierAssistant = merged.withIndex().any { (i, m) ->
            i < currentIndex && m.role == MessageRole.ASSISTANT && m.timestamp > 0L && m.timestamp <= user.timestamp
        }
        if (earlierAssistant) {
            val insertAt = merged.indexOfFirst { it.id != user.id && it.role != MessageRole.USER && it.timestamp > 0L && it.timestamp >= user.timestamp }
            if (insertAt >= 0 && insertAt < currentIndex) {
                merged.removeAt(currentIndex)
                merged.add(insertAt, user)
            }
        } else if (merged.take(currentIndex).none { it.role == MessageRole.USER }) {
            // 回放无用户消息（常见于插件页只回放助手/工具）时，把持久层用户提问放在本轮助手/工具之前。
            merged.removeAt(currentIndex)
            val firstReply = merged.indexOfFirst { it.role == MessageRole.ASSISTANT || it.role == MessageRole.TOOL }
            merged.add(if (firstReply >= 0) firstReply else 0, user)
        }
    }
    return merged
}
