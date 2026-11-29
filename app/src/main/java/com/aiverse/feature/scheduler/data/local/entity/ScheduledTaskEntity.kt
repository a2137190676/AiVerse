package com.aiverse.feature.scheduler.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.aiverse.feature.scheduler.domain.model.ExecutionConstraint
import com.aiverse.feature.scheduler.domain.model.OneTimeTrigger
import com.aiverse.feature.scheduler.domain.model.RetryPolicy
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.model.TriggerType

/** 定时任务持久化实体（#318 P1）。列表字段以逗号分隔存储，避免引入额外序列化层。 */
@Entity(tableName = "scheduled_tasks")
data class ScheduledTaskEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val cronExpression: String?,
    val oneTimeType: String?,
    val oneTimeDelayMs: Long?,
    val oneTimeAtMillis: Long?,
    val oneTimeNaturalLanguage: String?,
    val timezone: String,
    val sessionId: String?,
    val skillIds: String,
    val mcpServerIds: String,
    val instruction: String,
    val enabled: Boolean,
    val tags: String,
    val retryMaxRetries: Int,
    val retryBaseDelayMs: Long,
    val retryMaxDelayMs: Long,
    val retryExponentialBase: Double,
    val executionConstraint: String,
    val createdAt: Long,
    val updatedAt: Long,
    val nextRunAt: Long?,
    val lastRunAt: Long?,
    val runCount: Long,
    val successCount: Long,
    val failureCount: Long
) {
    fun toDomain(): ScheduledTask = ScheduledTask(
        id = id,
        name = name,
        description = description,
        cronExpression = cronExpression,
        oneTimeTrigger = oneTimeType?.let { typeName ->
            OneTimeTrigger(
                type = runCatching { TriggerType.valueOf(typeName) }.getOrDefault(TriggerType.NATURAL_LANGUAGE),
                delayMs = oneTimeDelayMs,
                atMillis = oneTimeAtMillis,
                naturalLanguage = oneTimeNaturalLanguage
            )
        },
        timezone = timezone,
        sessionId = sessionId,
        skillIds = skillIds.csvToList(),
        mcpServerIds = mcpServerIds.csvToList(),
        instruction = instruction,
        enabled = enabled,
        tags = tags.csvToList(),
        retryPolicy = RetryPolicy(
            maxRetries = retryMaxRetries,
            baseDelayMs = retryBaseDelayMs,
            maxDelayMs = retryMaxDelayMs,
            exponentialBase = retryExponentialBase
        ),
        executionConstraints = runCatching { ExecutionConstraint.valueOf(executionConstraint) }
            .getOrDefault(ExecutionConstraint.NONE),
        createdAt = createdAt,
        updatedAt = updatedAt,
        nextRunAt = nextRunAt,
        lastRunAt = lastRunAt,
        runCount = runCount,
        successCount = successCount,
        failureCount = failureCount
    )

    companion object {
        fun fromDomain(task: ScheduledTask): ScheduledTaskEntity = ScheduledTaskEntity(
            id = task.id,
            name = task.name,
            description = task.description,
            cronExpression = task.cronExpression,
            oneTimeType = task.oneTimeTrigger?.type?.name,
            oneTimeDelayMs = task.oneTimeTrigger?.delayMs,
            oneTimeAtMillis = task.oneTimeTrigger?.atMillis,
            oneTimeNaturalLanguage = task.oneTimeTrigger?.naturalLanguage,
            timezone = task.timezone,
            sessionId = task.sessionId,
            skillIds = task.skillIds.csvJoin(),
            mcpServerIds = task.mcpServerIds.csvJoin(),
            instruction = task.instruction,
            enabled = task.enabled,
            tags = task.tags.csvJoin(),
            retryMaxRetries = task.retryPolicy.maxRetries,
            retryBaseDelayMs = task.retryPolicy.baseDelayMs,
            retryMaxDelayMs = task.retryPolicy.maxDelayMs,
            retryExponentialBase = task.retryPolicy.exponentialBase,
            executionConstraint = task.executionConstraints.name,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt,
            nextRunAt = task.nextRunAt,
            lastRunAt = task.lastRunAt,
            runCount = task.runCount,
            successCount = task.successCount,
            failureCount = task.failureCount
        )

        private fun List<String>.csvJoin(): String = joinToString(",")

        private fun String.csvToList(): List<String> =
            if (isBlank()) emptyList() else split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
