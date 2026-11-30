package com.aiverse.feature.scheduler.domain.engine

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * 定时任务轮询 Worker：周期扫描到期任务并交给 [ScheduledTaskEngine] 执行。
 *
 * Android 8+ 后台限制下，周期任务由 WorkManager 兜底调度；精确单次触发后续可叠加
 * `setExactAndAllowWhileIdle`。进程启动时也会主动跑一次（见 AIEditorApp 初始化）。
 */
@HiltWorker
class ScheduledTaskWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val engine: ScheduledTaskEngine
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        return runCatching {
            engine.processDueTasks()
            Result.success()
        }.getOrElse { Result.retry() }
    }

    companion object {
        private const val UNIQUE_NAME = "scheduled-task-poll"
        /** WorkManager 允许的最小周期。 */
        private const val PERIOD_MINUTES = 15L

        /** 调度周期兜底任务（幂等）。 */
        fun schedule(context: Context) {
            val request =
                PeriodicWorkRequestBuilder<ScheduledTaskWorker>(PERIOD_MINUTES, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
        }
    }
}
