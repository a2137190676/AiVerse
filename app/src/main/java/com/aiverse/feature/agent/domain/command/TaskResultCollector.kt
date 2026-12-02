package com.aiverse.feature.agent.domain.command

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/** `/result` 的统计范围。 */
@Serializable
enum class TaskResultScope {
    /** 最近一轮已完成任务。 */
    LATEST,

    /** 当前会话全部历史。 */
    ALL;

    companion object {
        fun fromArgument(raw: String): TaskResultScope? {
            val arg = raw.trim().lowercase()
            return when {
                arg.isEmpty() -> LATEST
                arg == "all" -> ALL
                else -> null
            }
        }
    }
}

/** 结果卡片里的一条文件改动；同一路径多次写入合并为一条。 */
@Serializable
data class TaskResultFile(
    val path: String,
    val isNew: Boolean = false,
    val addedLines: Int = 0,
    val removedLines: Int = 0,
)

/**
 * `/result` 汇总结果。直接编码进一条 `isContextExcluded=true` 的助手消息落库，
 * 因此字段必须可序列化；不新增 Room 列，也不参与模型上下文。
 */
@Serializable
data class TaskResultSummary(
    val scope: TaskResultScope,
    /** 去重后的文件总数（可能大于 [files] 的长度）。 */
    val fileCount: Int,
    val createdCount: Int,
    val modifiedCount: Int,
    val failedToolCalls: Int,
    val files: List<TaskResultFile> = emptyList(),
    /** 文件过多时未写入卡片的剩余条数。 */
    val omittedFileCount: Int = 0,
    /** 会话中是否存在真实用户任务；false 时只给轻量提示，不画结果卡片。 */
    val hasTask: Boolean = true,
)

/** 收集器输入：避免 domain 层直接依赖 Room 实体或 presentation 模型。 */
data class ResultRecord(
    val role: String,
    val content: String,
    val toolName: String? = null,
    val isError: Boolean = false,
    /** 压缩锚点 / 上下文摘要 / 后台通知等并非真实用户输入的消息。 */
    val isSyntheticUser: Boolean = false,
    /** 上下文压缩失败不是工具调用失败，不计入失败数。 */
    val isCompactionFailure: Boolean = false,
)

private const val ROLE_USER = "USER"
private const val ROLE_TOOL = "TOOL"
private const val WRITE_FILE_TOOL = "writeFile"
private const val EDIT_FILE_TOOL = "editFile"
private const val MAX_STORED_FILES = 100

/** `/result` 命令自身也会作为 USER 消息落库，不能让它成为「最近一轮」的起点。 */
private val RESULT_COMMAND_MESSAGE = Regex("^/result(?:\\s.*)?$")

private val resultJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

/**
 * 从整段会话消息中统计文件改动与失败工具调用。
 *
 * 文件口径：
 * - `writeFile` 结果 `created=true` 记为新增，否则记为修改；`editFile` 记为修改；
 * - 仅统计 `success` / `partial` 的工具结果，失败调用不产生文件改动；
 * - 同一路径多次改动合并，只要曾经新建过就归为新增，增删行数累加。
 *
 * 失败口径：TOOL 消息 `isError=true`；排除压缩失败卡片。
 */
fun collectTaskResults(records: List<ResultRecord>, scope: TaskResultScope): TaskResultSummary {
    val hasTask = records.any { it.isRealUserMessage() }
    if (!hasTask) {
        return TaskResultSummary(
            scope = scope,
            fileCount = 0,
            createdCount = 0,
            modifiedCount = 0,
            failedToolCalls = 0,
            hasTask = false,
        )
    }
    val start = when (scope) {
        TaskResultScope.LATEST -> records.indexOfLast { it.isRealUserMessage() }
        TaskResultScope.ALL -> 0
    }
    if (start < 0) {
        return TaskResultSummary(
            scope = scope,
            fileCount = 0,
            createdCount = 0,
            modifiedCount = 0,
            failedToolCalls = 0,
            hasTask = false,
        )
    }

    val scoped = records.subList(start, records.size)
    val files = LinkedHashMap<String, TaskResultFile>()
    var failed = 0

    scoped.forEach { record ->
        if (record.role == ROLE_TOOL && record.isError && !record.isCompactionFailure) {
            failed++
        }
        val change = parseFileChange(record) ?: return@forEach
        val previous = files[change.path]
        files[change.path] = if (previous == null) {
            change
        } else {
            previous.copy(
                isNew = previous.isNew || change.isNew,
                addedLines = previous.addedLines + change.addedLines,
                removedLines = previous.removedLines + change.removedLines,
            )
        }
    }

    val totals = files.values
    val created = totals.count { it.isNew }
    val modified = totals.size - created
    val ordered = if (scope == TaskResultScope.ALL) totals.reversed() else totals.toList()
    val stored = ordered.take(MAX_STORED_FILES)
    return TaskResultSummary(
        scope = scope,
        fileCount = totals.size,
        createdCount = created,
        modifiedCount = modified,
        failedToolCalls = failed,
        files = stored,
        omittedFileCount = (totals.size - stored.size).coerceAtLeast(0),
        hasTask = true,
    )
}

private fun ResultRecord.isRealUserMessage(): Boolean =
    role == ROLE_USER && !isSyntheticUser && !RESULT_COMMAND_MESSAGE.matches(content.trim())

private fun parseFileChange(record: ResultRecord): TaskResultFile? {
    if (record.role != ROLE_TOOL || record.isError) return null
    val tool = record.toolName ?: return null
    if (tool != WRITE_FILE_TOOL && tool != EDIT_FILE_TOOL) return null
    val root = runCatching { resultJson.parseToJsonElement(record.content) as? JsonObject }.getOrNull()
        ?: return null
    val status = root["status"]?.jsonPrimitive?.contentOrNull
    if (status != "success" && status != "partial") return null
    val data = root["data"] as? JsonObject ?: return null
    val path = data["path"]?.jsonPrimitive?.contentOrNull
        ?.trim()
        ?.replace('\\', '/')
        ?.removePrefix("./")
        ?.takeIf { it.isNotBlank() }
        ?: return null
    return TaskResultFile(
        path = path,
        isNew = tool == WRITE_FILE_TOOL && data["created"]?.jsonPrimitive?.contentOrNull == "true",
        addedLines = data["added_lines"]?.jsonPrimitive?.intOrNull ?: 0,
        removedLines = data["removed_lines"]?.jsonPrimitive?.intOrNull ?: 0,
    )
}

/** 结果卡片在消息正文里的固定标记，用于跨重启识别。 */
const val TASK_RESULT_CARD_PREFIX = "<<<AIVERSE_TASK_RESULT_V1>>>"

fun encodeTaskResultCard(summary: TaskResultSummary): String =
    TASK_RESULT_CARD_PREFIX + resultJson.encodeToString(summary)

fun decodeTaskResultCard(content: String): TaskResultSummary? {
    if (!content.startsWith(TASK_RESULT_CARD_PREFIX)) return null
    return runCatching {
        resultJson.decodeFromString<TaskResultSummary>(content.removePrefix(TASK_RESULT_CARD_PREFIX))
    }.getOrNull()
}
