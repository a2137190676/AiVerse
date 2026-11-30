package com.aiverse.feature.agent.domain.tool.scheduler

import com.aiverse.feature.agent.domain.model.AgentContext
import com.aiverse.feature.agent.domain.tool.AbstractContextualTool
import com.aiverse.feature.agent.domain.tool.ParameterType
import com.aiverse.feature.agent.domain.tool.ToolCapability
import com.aiverse.feature.agent.domain.tool.ToolParameter
import com.aiverse.feature.agent.domain.tool.ToolPermissionPolicy
import com.aiverse.feature.agent.domain.tool.ToolResult
import com.aiverse.feature.scheduler.data.local.dao.ScheduledTaskDao
import com.aiverse.feature.scheduler.data.local.entity.ScheduledTaskEntity
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.parser.ScheduleParser
import com.aiverse.feature.settings.data.repository.SchedulerToggleRepository
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

/**
 * 供 Agent 回合内自行创建定时任务的内置工具（#318）。
 *
 * 模型在对话中识别到「定时 / 周期 / 到点执行」意图时调用本工具落库，无需用户手动发送
 * `/schedule` 命令。触发规则与命令入口共用同一套 [ScheduleParser]：
 * - 周期：标准 5 字段 cron（分 时 日 月 周）；
 * - 一次性：`in 30m` / `in 2h` / `in 1d` 延时，`at yyyy-MM-dd HH:mm` 定点，`tomorrow HH:mm` 次日定点。
 */
class SchedulerCreateTaskTool @Inject constructor(
    private val scheduledTaskDao: ScheduledTaskDao,
    private val schedulerToggleRepository: SchedulerToggleRepository
) : AbstractContextualTool() {

    override val name = "createScheduledTask"
    override val description = "创建一个定时任务。用户要求按周期或到点自动执行某操作时调用：把节奏转换为 cron 表达式（分 时 日 月 周，如每天 9:28 写 28 9 * * *），或一次性表达式（in 30m / at 2026-12-01 09:30 / tomorrow 09:30）。instruction 为到点后交给 Agent 执行的指令。"

    override val permissionPolicy = ToolPermissionPolicy.AUTO_APPROVE
    override val capabilities = setOf(ToolCapability.MODIFY_SESSION_STATE)

    override val parameters: Map<String, ToolParameter> = mapOf(
        "name" to ToolParameter(
            name = "name",
            type = ParameterType.STRING,
            description = "任务名称，简短概括要做什么",
            required = true
        ),
        "trigger" to ToolParameter(
            name = "trigger",
            type = ParameterType.STRING,
            description = "触发规则：标准 5 字段 cron（分 时 日 月 周），或一次性表达式 in 30m / at yyyy-MM-dd HH:mm / tomorrow HH:mm",
            required = true
        ),
        "instruction" to ToolParameter(
            name = "instruction",
            type = ParameterType.STRING,
            description = "到点执行时交给 Agent 运行的指令内容",
            required = true
        ),
        "tags" to ToolParameter(
            name = "tags",
            type = ParameterType.ARRAY,
            description = "可选标签列表，用于分组管理",
            required = false,
            itemsSchema = mapOf("type" to "string")
        )
    )

    override suspend fun executeWithContext(
        args: Map<String, JsonElement>,
        context: AgentContext
    ): ToolResult {
        if (!schedulerToggleRepository.isEnabled()) {
            return ToolResult.Error("定时任务已关闭，无法创建新任务", "SCHEDULER_DISABLED")
        }
        val sessionId = context.sessionId
            ?: return ToolResult.Error("未关联会话，无法创建定时任务", "NO_SESSION")

        val name = args["name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val trigger = args["trigger"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val instruction = args["instruction"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val tags = parseTags(args["tags"])

        if (name.isBlank() || instruction.isBlank()) {
            return ToolResult.Error("任务名称与执行指令不能为空", "MISSING_FIELDS")
        }
        if (trigger.isBlank()) {
            return ToolResult.Error("缺少触发规则 trigger", "MISSING_TRIGGER")
        }

        val now = System.currentTimeMillis()
        val oneTime = ScheduleParser.parseOneTime(trigger, now)
        val cron = if (ScheduleParser.isValidCron(trigger)) trigger else null
        if (oneTime == null && cron == null) {
            return ToolResult.Error("无法解析触发规则：$trigger", "INVALID_TRIGGER")
        }

        val task = ScheduledTask(
            name = name,
            cronExpression = cron,
            oneTimeTrigger = oneTime,
            instruction = instruction,
            sessionId = sessionId,
            tags = tags,
            nextRunAt = cron?.let { ScheduleParser.nextCronRun(it, now) } ?: oneTime?.atMillis
        )
        scheduledTaskDao.upsert(ScheduledTaskEntity.fromDomain(task))

        return ToolResult.Success(JsonObject(mapOf(
            "id" to JsonPrimitive(task.id),
            "name" to JsonPrimitive(task.name),
            "nextRunAt" to (task.nextRunAt?.let { JsonPrimitive(it) } ?: JsonNull),
            "trigger" to JsonPrimitive(trigger)
        )))
    }

    private fun parseTags(element: JsonElement?): List<String> {
        if (element == null) return emptyList()
        val array = runCatching { element.jsonArray }.getOrNull() ?: return emptyList()
        return array.mapNotNull { it.jsonPrimitive.contentOrNull?.trim() }
            .filter { it.isNotEmpty() }
    }
}
