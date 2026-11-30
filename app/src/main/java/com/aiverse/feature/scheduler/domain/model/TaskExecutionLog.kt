package com.aiverse.feature.scheduler.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

/** 单次定时任务执行的状态。 */
@Serializable
enum class LogStatus { RUNNING, SUCCESS, FAILED, MISSED }

/**
 * 定时任务执行历史记录（#318 P2）。
 *
 * 每条对应一次触发：[startedAt] 起算，[finishedAt] 完成时间；[summary] 为输出摘要，
 * [error] 为失败堆栈/原因；[attempt] 表示第几次重试。
 */
@Serializable
data class TaskExecutionLog(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val status: LogStatus,
    val summary: String = "",
    val error: String? = null,
    val attempt: Int = 1
)
