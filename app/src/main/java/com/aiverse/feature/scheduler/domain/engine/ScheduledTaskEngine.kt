package com.aiverse.feature.scheduler.domain.engine

import com.aiverse.feature.agent.presentation.run.AgentRunManager
import com.aiverse.feature.scheduler.domain.model.LogStatus
import com.aiverse.feature.scheduler.domain.model.RetryPolicy
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.model.TaskExecutionLog
import com.aiverse.feature.scheduler.domain.parser.ScheduleParser
import com.aiverse.feature.scheduler.data.repository.ScheduledTaskRepository
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

/**
 * 定时任务执行引擎（#318 P2）。
 *
 * 由 [com.aiverse.feature.scheduler.domain.engine.ScheduledTaskWorker] 周期触发，
 * 拉取到期且启用的任务，复用 [AgentRunManager] 在绑定会话内执行指令，写执行历史并更新统计。
 * 周期任务算下一次 cron；单次任务执行完即结束；失败按指数退避重试，超过最大次数不再重试。
 *
 * 注意：本层记录「触发是否成功」，单轮回复的最终成败由会话完成事件后续校正（P3 接入完成回调）。
 */
@Singleton
class ScheduledTaskEngine @Inject constructor(
    private val repository: ScheduledTaskRepository,
    private val agentRunManager: AgentRunManager
) {
    /** 扫描并执行所有到期任务。 */
    suspend fun processDueTasks() {
        val now = System.currentTimeMillis()
        repository.dueTasks(now).forEach { runTask(it, now) }
    }

    private suspend fun runTask(task: ScheduledTask, now: Long) {
        val startedAt = System.currentTimeMillis()
        var success = false
        var error: String? = null
        var summary: String

        try {
            val sessionId = task.sessionId
            if (sessionId.isNullOrBlank()) {
                error = "任务未绑定会话，跳过执行"
                summary = "未绑定会话"
            } else {
                agentRunManager.enqueueAgentRequest(
                    request = task.instruction,
                    targetSessionId = sessionId
                )
                success = true
                summary = "已触发执行"
            }
        } catch (t: Throwable) {
            error = t.message ?: t::class.java.simpleName
            summary = "触发失败"
        }

        val finishedAt = System.currentTimeMillis()
        repository.appendLog(
            TaskExecutionLog(
                taskId = task.id,
                startedAt = startedAt,
                finishedAt = finishedAt,
                status = if (success) LogStatus.SUCCESS else LogStatus.FAILED,
                summary = summary,
                error = error,
                attempt = task.failureCount.toInt() + 1
            )
        )

        // 下次运行时间：优先失败重试退避；否则周期任务算下次 cron，单次任务置空。
        val retryNextRun = if (!success && task.failureCount < task.retryPolicy.maxRetries) {
            now + backoff(task.retryPolicy, task.failureCount.toInt() + 1)
        } else {
            null
        }
        val cronNextRun = task.cronExpression?.let {
            ScheduleParser.nextCronRun(it, now, resolveZone(task.timezone))
        }

        val updated = task.copy(
            lastRunAt = now,
            nextRunAt = retryNextRun ?: cronNextRun,
            runCount = task.runCount + 1,
            successCount = task.successCount + if (success) 1 else 0,
            failureCount = task.failureCount + if (success) 0 else 1,
            updatedAt = now
        )
        repository.upsert(updated)
    }

    private fun resolveZone(timezone: String): ZoneId =
        runCatching {
            if (timezone.isBlank() || timezone == "system") ZoneId.systemDefault()
            else ZoneId.of(timezone)
        }.getOrDefault(ZoneId.systemDefault())

    /** 指数退避：baseDelay * 2^(attempt-1)，封顶到 maxDelay。 */
    private fun backoff(policy: RetryPolicy, attempt: Int): Long {
        val raw = policy.baseDelayMs * policy.exponentialBase.pow((attempt - 1).toDouble())
        return raw.toLong().coerceAtMost(policy.maxDelayMs)
    }
}
