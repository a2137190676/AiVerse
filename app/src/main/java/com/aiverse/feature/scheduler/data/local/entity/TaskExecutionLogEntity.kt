package com.aiverse.feature.scheduler.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.aiverse.feature.scheduler.domain.model.LogStatus
import com.aiverse.feature.scheduler.domain.model.TaskExecutionLog

/** 定时任务执行历史持久化实体（#318 P2）。 */
@Entity(
    tableName = "task_execution_logs",
    indices = [Index("taskId")]
)
data class TaskExecutionLogEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val status: String,
    val summary: String,
    val error: String?,
    val attempt: Int
) {
    fun toDomain(): TaskExecutionLog = TaskExecutionLog(
        id = id,
        taskId = taskId,
        startedAt = startedAt,
        finishedAt = finishedAt,
        status = runCatching { LogStatus.valueOf(status) }.getOrDefault(LogStatus.FAILED),
        summary = summary,
        error = error,
        attempt = attempt
    )

    companion object {
        fun fromDomain(log: TaskExecutionLog): TaskExecutionLogEntity = TaskExecutionLogEntity(
            id = log.id,
            taskId = log.taskId,
            startedAt = log.startedAt,
            finishedAt = log.finishedAt,
            status = log.status.name,
            summary = log.summary,
            error = log.error,
            attempt = log.attempt
        )
    }
}
