package com.aiverse.feature.scheduler.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

/** 一次性触发类型：延时相对触发 / 定点触发 / 自然语言描述。 */
@Serializable
enum class TriggerType { DELAY, AT, NATURAL_LANGUAGE }

/** 定时任务的一次性触发描述。 */
@Serializable
data class OneTimeTrigger(
    val type: TriggerType,
    val delayMs: Long? = null,
    val atMillis: Long? = null,
    val naturalLanguage: String? = null
)

/** 失败重试策略：指数退避，封顶到最大间隔。 */
@Serializable
data class RetryPolicy(
    val maxRetries: Int = 3,
    val baseDelayMs: Long = 60_000L,
    val maxDelayMs: Long = 3_600_000L,
    val exponentialBase: Double = 2.0
)

/** 执行约束（P3 落地电池/网络/闲置感知，先固化枚举）。 */
@Serializable
enum class ExecutionConstraint { NONE, CHARGING, WIFI_ONLY, IDLE_ONLY }

/**
 * 定时任务领域模型（#318 P1）。
 *
 * 周期性任务填 [cronExpression]；一次性任务填 [oneTimeTrigger]。
 * 任务执行时按 [sessionId] 恢复会话上下文，按 [skillIds] / [mcpServerIds] 限定可用技能与 MCP。
 */
@Serializable
data class ScheduledTask(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val cronExpression: String? = null,
    val oneTimeTrigger: OneTimeTrigger? = null,
    val timezone: String = "system",
    val sessionId: String? = null,
    val skillIds: List<String> = emptyList(),
    val mcpServerIds: List<String> = emptyList(),
    val instruction: String,
    val enabled: Boolean = true,
    val tags: List<String> = emptyList(),
    val retryPolicy: RetryPolicy = RetryPolicy(),
    val executionConstraints: ExecutionConstraint = ExecutionConstraint.NONE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val nextRunAt: Long? = null,
    val lastRunAt: Long? = null,
    val runCount: Long = 0,
    val successCount: Long = 0,
    val failureCount: Long = 0
)
