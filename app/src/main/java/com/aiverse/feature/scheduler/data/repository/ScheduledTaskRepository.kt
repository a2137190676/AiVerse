package com.aiverse.feature.scheduler.data.repository

import com.aiverse.feature.scheduler.data.local.dao.ScheduledTaskDao
import com.aiverse.feature.scheduler.data.local.dao.TaskExecutionLogDao
import com.aiverse.feature.scheduler.data.local.entity.ScheduledTaskEntity
import com.aiverse.feature.scheduler.data.local.entity.TaskExecutionLogEntity
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.model.TaskExecutionLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/** 执行历史每条任务保留的最近条数。 */
const val EXECUTION_LOG_RETENTION = 50

/**
 * 定时任务仓储：聚合任务表与执行历史表，向引擎、命令与设置页提供统一读写口。
 *
 * 持久化字段以 CSV / 实体存储；领域模型在此层完成映射。
 */
@Singleton
class ScheduledTaskRepository @Inject constructor(
    private val taskDao: ScheduledTaskDao,
    private val logDao: TaskExecutionLogDao
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun observeAll(): Flow<List<ScheduledTask>> =
        taskDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun getAll(): List<ScheduledTask> =
        taskDao.getAllOnce().map { it.toDomain() }

    suspend fun getById(id: String): ScheduledTask? =
        taskDao.getById(id)?.toDomain()

    suspend fun upsert(task: ScheduledTask) {
        taskDao.upsert(ScheduledTaskEntity.fromDomain(task))
    }

    suspend fun setEnabled(id: String, enabled: Boolean) {
        taskDao.setEnabled(id, enabled, System.currentTimeMillis())
    }

    suspend fun delete(id: String) {
        taskDao.delete(id)
        logDao.deleteForTask(id)
    }

    suspend fun setEnabledByTag(tag: String, enabled: Boolean): Int {
        val ids = getAll().filter { tag in it.tags }.map { it.id }
        ids.forEach { taskDao.setEnabled(it, enabled, System.currentTimeMillis()) }
        return ids.size
    }

    suspend fun deleteByTag(tag: String): Int {
        val tasks = getAll().filter { tag in it.tags }
        tasks.forEach { delete(it.id) }
        return tasks.size
    }

    /** 取到期且启用的任务：下次运行时间不晚于 [now]。 */
    suspend fun dueTasks(now: Long): List<ScheduledTask> =
        getAll().filter { it.enabled && it.nextRunAt != null && it.nextRunAt <= now }

    suspend fun appendLog(log: TaskExecutionLog) {
        logDao.upsert(TaskExecutionLogEntity.fromDomain(log))
        logDao.prune(EXECUTION_LOG_RETENTION)
    }

    suspend fun recentLogs(taskId: String, limit: Int = EXECUTION_LOG_RETENTION): List<TaskExecutionLog> =
        logDao.recentForTask(taskId, limit).map { it.toDomain() }

    suspend fun recentLogsAll(limit: Int = EXECUTION_LOG_RETENTION): List<TaskExecutionLog> =
        logDao.recent(limit).map { it.toDomain() }

    /** 导出全部任务为 JSON（不含执行历史，历史随任务运行重建）。 */
    suspend fun exportJson(): String =
        json.encodeToString(
            kotlinx.serialization.builtins.ListSerializer(ScheduledTask.serializer()),
            getAll()
        )

    /** 从 JSON 导入任务；已存在的同 ID 任务覆盖，返回导入条数。 */
    suspend fun importJson(content: String): List<ScheduledTask> {
        val tasks = json.decodeFromString(
            kotlinx.serialization.builtins.ListSerializer(ScheduledTask.serializer()),
            content
        )
        tasks.forEach { upsert(it) }
        return tasks
    }
}
