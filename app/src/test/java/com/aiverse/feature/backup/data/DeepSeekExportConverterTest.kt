package com.aiverse.feature.backup.data

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DeepSeekExportConverterTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val sessionJson = """
        {
          "id": "s1",
          "title": "导出测试",
          "inserted_at": "2026-12-01T10:00:00Z",
          "updated_at": "2026-12-02T11:30:00Z",
          "current_message_id": "m3",
          "messages": [
            {"id": "m1", "parent_id": null, "role": "USER", "inserted_at": "2026-12-01T10:00:00Z",
             "fragments": [{"type": "REQUEST", "content": "你好"}]},
            {"id": "m2", "parent_id": "m1", "role": "ASSISTANT", "inserted_at": "2026-12-01T10:00:05Z",
             "fragments": [{"type": "RESPONSE", "content": "旧分支回复"}]},
            {"id": "m3", "parent_id": "m1", "role": "ASSISTANT", "inserted_at": "2026-12-01T10:00:10Z",
             "fragments": [{"type": "THINK", "content": "思考内容"},
                           {"type": "TOOL_SEARCH", "content": "搜索结果"},
                           {"type": "FILE", "content": "附件"},
                           {"type": "RESPONSE", "content": "当前分支回复"}]}
          ]
        }
    """.trimIndent()

    /** 官网导出的助手 inserted_at 常比配对的提问早几毫秒（实测每个会话都有，最多早 32ms）。 */
    private val invertedSessionJson = """
        {
          "id": "s2",
          "title": "时间倒挂",
          "inserted_at": "2026-12-18T07:19:35.426Z",
          "updated_at": "2026-12-18T07:19:42.101Z",
          "current_message_id": 2,
          "messages": [
            {"id": 1, "parent_id": null, "role": "USER", "inserted_at": "2026-12-18T07:19:41.736Z",
             "fragments": [{"type": "REQUEST", "content": "一小时多少秒"}]},
            {"id": 2, "parent_id": 1, "role": "ASSISTANT", "inserted_at": "2026-12-18T07:19:41.731Z",
             "fragments": [{"type": "RESPONSE", "content": "一小时有 3600 秒"}]}
          ]
        }
    """.trimIndent()

    private fun zipBytes(manifestVersion: Int = 3, includeSession: Boolean = true): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write("""{"export_format_version": $manifestVersion}""".toByteArray())
            zip.closeEntry()
            if (includeSession) {
                zip.putNextEntry(ZipEntry("chat_sessions/s1.json"))
                zip.write(sessionJson.toByteArray())
                zip.closeEntry()
            }
        }
        return bytes.toByteArray()
    }

    private fun zipWith(session: String): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write("""{"export_format_version": 3}""".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("chat_sessions/s2.json"))
            zip.write(session.toByteArray())
            zip.closeEntry()
        }
        return bytes.toByteArray()
    }

    private fun convert(bytes: ByteArray): Map<String, String> {
        val adapted = runBlocking { DeepSeekExportConverter.adapt(ByteArrayInputStream(bytes), temp.root) }
        assertTrue(adapted.converted)
        assertTrue(adapted.tempFile != null)
        val entries = HashMap<String, String>()
        adapted.stream.use { stream ->
            TarArchiveInputStream(GzipCompressorInputStream(stream.buffered())).use { tar ->
                var entry = tar.nextTarEntry
                while (entry != null) {
                    entries[entry.name] = tar.readBytes().decodeToString()
                    entry = tar.nextTarEntry
                }
            }
        }
        adapted.tempFile?.delete()
        return entries
    }

    @Test
    fun adapt_deepSeekExport_convertsCurrentBranchOnly() {
        val entries = convert(zipBytes())

        val sessions = entries.getValue("chatSessions.jsonl").trim().lines()
        assertEquals(1, sessions.size)
        val session = Json.parseToJsonElement(sessions[0]).jsonObject
        assertEquals("导出测试", session["title"]!!.jsonPrimitive.content)
        assertEquals(1796119200000L, session["createdAt"]!!.jsonPrimitive.content.toLong())

        val messages = entries.getValue("messages.jsonl").trim().lines().map {
            Json.parseToJsonElement(it).jsonObject
        }
        // 旧分支上的 m2 不在当前分支，不导入
        assertEquals(listOf("你好", "当前分支回复"), messages.map { it["content"]!!.jsonPrimitive.content })
        assertEquals(listOf("USER", "ASSISTANT"), messages.map { it["role"]!!.jsonPrimitive.content })
        assertTrue(messages[0]["reasoning"] == null || messages[0]["reasoning"] is JsonNull)
        // 思考片段写入思考字段，搜索与附件片段丢弃
        assertEquals("思考内容", messages[1]["reasoning"]!!.jsonPrimitive.content)
        assertEquals(session["id"]!!.jsonPrimitive.content, messages[0]["sessionId"]!!.jsonPrimitive.content)
        assertTrue(messages[0]["timestamp"]!!.jsonPrimitive.content.toLong() < messages[1]["timestamp"]!!.jsonPrimitive.content.toLong())
    }

    /** 消息表按 timestamp 排序：助手时间比提问早时也必须先提问后回答，不能倒过来。 */
    @Test
    fun adapt_assistantTimestampEarlier_keepsQuestionFirst() {
        val messages = convert(zipWith(invertedSessionJson)).getValue("messages.jsonl").trim().lines().map {
            Json.parseToJsonElement(it).jsonObject
        }
        assertEquals(listOf("USER", "ASSISTANT"), messages.map { it["role"]!!.jsonPrimitive.content })
        assertTrue(
            messages[1]["timestamp"]!!.jsonPrimitive.content.toLong() >
                messages[0]["timestamp"]!!.jsonPrimitive.content.toLong()
        )
    }

    @Test
    fun adapt_deepSeekExport_sameIdOnReimport() {
        val first = convert(zipBytes()).getValue("messages.jsonl")
        val second = convert(zipBytes()).getValue("messages.jsonl")
        assertEquals(first, second)
    }

    /** 清单版本不是 3：确实是官网导出包，给出可读提示，而不是让它掉进「不是有效的备份文件」。 */
    @Test
    fun adapt_otherVersion_failsWithReadableMessage() {
        val error = runCatching { convert(zipBytes(manifestVersion = 2)) }.exceptionOrNull()
        assertTrue(error is IllegalStateException)
        assertTrue(error!!.message!!.contains("版本不支持"))
    }

    /** 普通 zip（没有任何官网导出标记）原样透传，不能当成转换好的备份包。 */
    @Test
    fun adapt_otherZip_passesThroughUnchanged() {
        val bytes = ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use { zip ->
                zip.putNextEntry(ZipEntry("notes.txt"))
                zip.write("hello".toByteArray())
                zip.closeEntry()
            }
        }.toByteArray()
        val adapted = runBlocking { DeepSeekExportConverter.adapt(ByteArrayInputStream(bytes), temp.root) }
        assertFalse(adapted.converted)
        // 透传时临时文件是原 zip 的副本，内容必须完整（不足 8KB 的尾巴也要落盘）
        assertArrayEquals(bytes, adapted.tempFile!!.readBytes())
        assertArrayEquals(bytes, adapted.stream.use { it.readBytes() })
        adapted.tempFile?.delete()
    }

    @Test
    fun adapt_plainBackup_passesThroughUnchanged() {
        val bytes = "not a zip".toByteArray()
        val adapted = runBlocking { DeepSeekExportConverter.adapt(ByteArrayInputStream(bytes), temp.root) }
        assertNull(adapted.tempFile)
        assertFalse(adapted.converted)
        assertArrayEquals(bytes, adapted.stream.use { it.readBytes() })
    }

    @Test
    fun adapt_exportWithoutSessions_fails() {
        val error = runCatching { convert(zipBytes(includeSession = false)) }.exceptionOrNull()
        assertTrue(error is IllegalStateException)
    }
}
