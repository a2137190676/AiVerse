package com.aiverse.feature.web.routes

import com.aiverse.feature.agent.data.local.dao.AgentMessageDao
import com.aiverse.feature.agent.presentation.AgentAttachment
import com.aiverse.feature.web.ApiResponse
import com.aiverse.feature.workspace.domain.FileAccessProvider
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondFile
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.URLEncoder

private val attachmentJson = Json { ignoreUnknownKeys = true }

/**
 * 消息附件下载路由：`GET /api/messages/{id}/attachments/{index}`。
 *
 * 只按「消息 id + 下标」取库里 attachmentsJson 记录的文件，不接受任意路径参数，
 * 避免把宿主其他文件暴露给网页端。优先用附件里记录的宿主本地路径（上传/生成时已落好），
 * 本地副本不存在（如备份还原、临时目录被清）时回退到 [FileAccessProvider] 按容器路径取回。
 */
fun Route.attachmentRoutes(
    messageDao: AgentMessageDao,
    fileAccess: FileAccessProvider
) {
    get("/api/messages/{id}/attachments/{index}") {
        val messageId = call.parameters["id"]
        val index = call.parameters["index"]?.toIntOrNull()
        if (messageId == null || index == null || index < 0) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse(ok = false, error = "invalid attachment"))
            return@get
        }
        val message = messageDao.getMessageById(messageId)
        if (message == null) {
            call.respond(HttpStatusCode.NotFound, ApiResponse(ok = false, error = "message not found"))
            return@get
        }
        val attachment = runCatching {
            attachmentJson.decodeFromString<List<AgentAttachment>>(message.attachmentsJson.orEmpty())
        }.getOrDefault(emptyList()).getOrNull(index)
        if (attachment == null) {
            call.respond(HttpStatusCode.NotFound, ApiResponse(ok = false, error = "attachment not found"))
            return@get
        }
        val file = withContext(Dispatchers.IO) {
            val localPath = attachment.localPath
            if (localPath.isNotBlank()) {
                val local = File(localPath)
                if (local.isFile && local.canRead()) return@withContext local
            }
            runCatching { fileAccess.copyToLocal(attachment.containerPath) }
                .getOrNull()
                ?.takeIf { it.isFile }
        }
        if (file == null) {
            call.respond(HttpStatusCode.NotFound, ApiResponse(ok = false, error = "file unavailable"))
            return@get
        }
        val fileName = attachment.fileName.ifBlank { "file" }
        call.response.header(HttpHeaders.ContentType, attachment.mimeType.ifBlank { "application/octet-stream" })
        call.response.header(HttpHeaders.ContentDisposition, contentDisposition(fileName))
        call.respondFile(file)
    }
}

/** 中文/特殊字符文件名按 RFC 5987 编码，同时给不支持 filename* 的客户端一个 ASCII 兜底。 */
private fun contentDisposition(fileName: String): String {
    val encoded = URLEncoder.encode(fileName, "UTF-8").replace("+", "%20")
    val fallback = fileName
        .replace("\"", "'")
        .map { ch -> if (ch.code in 32..126) ch else '_' }
        .joinToString("")
    return "attachment; filename=\"$fallback\"; filename*=UTF-8''$encoded"
}