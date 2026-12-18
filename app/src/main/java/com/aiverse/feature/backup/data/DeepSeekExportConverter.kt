package com.aiverse.feature.backup.data

import com.aiverse.feature.agent.data.local.database.AgentDatabase
import com.aiverse.feature.backup.domain.AgentMessageDto
import com.aiverse.feature.backup.domain.BackupMetadata
import com.aiverse.feature.backup.domain.ChatSessionDto
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.time.Instant
import java.util.UUID
import java.util.zip.ZipFile
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream

/** 导入来源适配后的结果：[stream] 交给常规导入流程读取，[tempFile] 用完由调用方删除。 */
class AdaptedImportSource(
    val stream: InputStream,
    val tempFile: File?
)

/**
 * 把 DeepSeek 官网导出的数据包转换为本应用的备份包，随后交给常规导入流程。
 *
 * 识别方式：zip 包根目录有 `manifest.json` 且 `export_format_version` 为 3。
 * 转换范围：会话标题与时间、当前分支上的用户 / 助手消息，思考片段归入消息的思考字段。
 * 附件、联网搜索等片段不转换。同一个导出包重复导入时，会话与消息按固定 id 覆盖，不会重复。
 */
object DeepSeekExportConverter {
    private const val EXPORT_FORMAT_VERSION = 3
    private const val SESSION_DIR = "chat_sessions/"
    private const val MAX_ENTRY_BYTES = 64L * 1024 * 1024

    private val json = Json { ignoreUnknownKeys = true }
    private val encodeJson = Json { encodeDefaults = true }

    /**
     * 输入是 DeepSeek 导出包时转换成备份包并落到临时文件；其余输入原样返回。
     * 传入的 [input] 在本方法内被读完并关闭。
     */
    suspend fun adapt(input: InputStream, cacheDir: File): AdaptedImportSource {
        val buffered = BufferedInputStream(input, 32 * 1024)
        if (!looksLikeZip(buffered)) {
            return AdaptedImportSource(buffered, null)
        }
        // zip 的清单不一定排在最前，流式读取拿不到，先落到临时文件再按条目名打开。
        val zip = File.createTempFile("import", ".zip", cacheDir)
        try {
            buffered.use { it.copyTo(FileOutputStream(zip).buffered()) }
            if (!isDeepSeekExport(zip)) return AdaptedImportSource(zip.inputStream().buffered(), zip)
            val backup = convert(zip, cacheDir)
            return AdaptedImportSource(backup.inputStream().buffered(), backup)
        } catch (e: Exception) {
            zip.delete()
            throw e
        }
    }

    /** 只看文件头是否为 zip；是则把读过的字节退回，交给后面继续读。 */
    private fun looksLikeZip(input: BufferedInputStream): Boolean {
        input.mark(4)
        val head = ByteArray(4)
        var read = 0
        while (read < 4) {
            val count = input.read(head, read, 4 - read)
            if (count < 0) break
            read += count
        }
        input.reset()
        return read == 4 && head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte() &&
            head[2] == 3.toByte() && head[3] == 4.toByte()
    }

    private fun isDeepSeekExport(zip: File): Boolean = runCatching {
        ZipFile(zip).use { file ->
            val manifest = file.getEntry("manifest.json") ?: return false
            val text = file.getInputStream(manifest).use { it.readBytes().decodeToString() }
            ((json.parseToJsonElement(text) as? JsonObject)?.get("export_format_version") as? JsonPrimitive)
                ?.intOrNull == EXPORT_FORMAT_VERSION
        }
    }.getOrDefault(false)

    /** 逐个会话转换并写入备份包。 */
    suspend fun convert(zipFile: File, cacheDir: File): File {
        val sessions = StringBuilder()
        val messages = StringBuilder()
        var converted = 0
        ZipFile(zipFile).use { zip ->
            val manifest = readObject(zip, "manifest.json")
            check(version(manifest) == EXPORT_FORMAT_VERSION) { "DeepSeek 导出包版本不受支持" }
            val entries = zip.entries().asSequence().filter {
                !it.isDirectory && it.name.startsWith(SESSION_DIR) &&
                    it.name.removePrefix(SESSION_DIR).let { name -> name.isNotEmpty() && '/' !in name && name.endsWith(".json") }
            }.toList()
            check(entries.isNotEmpty()) { "DeepSeek 导出包里没有会话" }
            for (entry in entries) {
                currentCoroutineContext().ensureActive()
                val session = readObject(zip, entry.name)
                val sessionId = session.text("id") ?: entry.name
                val rawMessages = session["messages"] as? JsonArray ?: continue
                val byId = rawMessages.mapNotNull { it as? JsonObject }
                    .filter { it.text("id") != null }
                    .associateBy { it.text("id")!! }
                if (byId.isEmpty()) continue
                val identity = "deepseek:session:$sessionId"
                val conversationId = stableUuid(identity)
                val createdAt = session.instant("inserted_at") ?: 0L
                val updatedAt = session.instant("updated_at") ?: createdAt
                val branch = currentBranch(byId, session.text("current_message_id"))
                if (branch.isEmpty()) continue
                sessions.appendLine(
                    encodeJson.encodeToString(
                        ChatSessionDto.serializer(),
                        ChatSessionDto(
                            id = conversationId,
                            title = session.text("title")?.takeIf { it.isNotBlank() } ?: "DeepSeek",
                            createdAt = createdAt,
                            updatedAt = updatedAt
                        )
                    )
                )
                var order = 0L
                branch.mapNotNull { byId[it] }.forEach { message ->
                    val dto = toMessageDto(message, identity, conversationId, createdAt, order++) ?: return@forEach
                    messages.appendLine(encodeJson.encodeToString(AgentMessageDto.serializer(), dto))
                }
                converted++
            }
        }
        check(converted > 0) { "DeepSeek 导出包里没有可导入的会话" }
        return writeBackup(cacheDir, sessions.toString(), messages.toString())
    }

    /** 沿当前消息的父链取回当前分支，按时间先后排列；没有当前消息时按导出顺序。 */
    private fun currentBranch(messages: Map<String, JsonObject>, currentId: String?): List<String> {
        if (currentId == null || currentId !in messages) return messages.keys.toList()
        val path = ArrayList<String>()
        val visited = HashSet<String>()
        var id: String? = currentId
        while (id != null && visited.add(id)) {
            path += id
            id = messages[id]?.text("parent_id")?.takeIf { it in messages }
        }
        return path.asReversed()
    }

    /** 单条消息：思考片段写入思考字段，带文字的其余片段按顺序拼成正文。 */
    private fun toMessageDto(
        message: JsonObject,
        identity: String,
        conversationId: String,
        sessionCreatedAt: Long,
        order: Long
    ): AgentMessageDto? {
        val role = when (message.text("role")) {
            "USER" -> "USER"
            "ASSISTANT" -> "ASSISTANT"
            else -> return null
        }
        val reasoning = StringBuilder()
        val content = StringBuilder()
        (message["fragments"] as? JsonArray)?.forEach { element ->
            val fragment = element as? JsonObject ?: return@forEach
            val text = fragment.text("content")?.takeIf { it.isNotBlank() } ?: return@forEach
            if (fragment.text("type") == "THINK") reasoning.append(text).append('\n')
            else content.append(text).append('\n')
        }
        val reasoningText = reasoning.toString().trim()
        val contentText = content.toString().trim()
        if (reasoningText.isEmpty() && contentText.isEmpty()) return null
        val messageId = message.text("id") ?: return null
        val timestamp = message.instant("inserted_at")
            ?: (sessionCreatedAt.takeIf { it > 0 } ?: System.currentTimeMillis()) + order
        return AgentMessageDto(
            id = stableUuid("$identity:message:$messageId"),
            sessionId = conversationId,
            role = role,
            content = contentText,
            timestamp = timestamp,
            reasoning = reasoningText.takeIf { it.isNotEmpty() }
        )
    }

    private fun writeBackup(cacheDir: File, sessions: String, messages: String): File {
        val backup = File.createTempFile("import", ".tar.gz", cacheDir)
        try {
            TarArchiveOutputStream(GzipCompressorOutputStream(FileOutputStream(backup).buffered())).use { tar ->
                val metadata = encodeJson.encodeToString(
                    BackupMetadata.serializer(),
                    BackupMetadata(schemaVersion = AgentDatabase.SCHEMA_VERSION, createdAt = System.currentTimeMillis())
                )
                writeEntry(tar, "metadata.json", metadata.toByteArray(Charsets.UTF_8))
                writeEntry(tar, "chatSessions.jsonl", sessions.toByteArray(Charsets.UTF_8))
                writeEntry(tar, "messages.jsonl", messages.toByteArray(Charsets.UTF_8))
            }
        } catch (e: Exception) {
            backup.delete()
            throw e
        }
        return backup
    }

    private fun writeEntry(tar: TarArchiveOutputStream, name: String, bytes: ByteArray) {
        tar.putArchiveEntry(TarArchiveEntry(name).apply { size = bytes.size.toLong() })
        tar.write(bytes)
        tar.closeArchiveEntry()
    }

    private fun version(manifest: JsonObject): Int? =
        (manifest["export_format_version"] as? JsonPrimitive)?.intOrNull

    private fun readObject(zip: ZipFile, path: String): JsonObject {
        val entry = zip.getEntry(path) ?: throw IllegalArgumentException("DeepSeek 导出包缺少 $path")
        val bytes = zip.getInputStream(entry).use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                check(out.size() + count <= MAX_ENTRY_BYTES) { "DeepSeek 导出包里的 $path 过大" }
                out.write(buffer, 0, count)
            }
            out.toByteArray()
        }
        return json.parseToJsonElement(bytes.decodeToString()) as? JsonObject
            ?: throw IllegalArgumentException("DeepSeek 导出包里的 $path 格式不对")
    }

    private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.instant(key: String): Long? =
        text(key)?.let { text ->
            runCatching { Instant.parse(text).toEpochMilli() }
                .recoverCatching { java.time.OffsetDateTime.parse(text).toInstant().toEpochMilli() }
                .getOrNull()
        }

    /** 由固定字符串推导出稳定的 id：重复导入时同一条记录相互覆盖。 */
    private fun stableUuid(value: String): String =
        UUID.nameUUIDFromBytes(value.toByteArray(Charsets.UTF_8)).toString()
}
