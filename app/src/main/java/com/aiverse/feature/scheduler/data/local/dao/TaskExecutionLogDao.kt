package com.aiverse.feature.scheduler.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aiverse.feature.scheduler.data.local.entity.TaskExecutionLogEntity

@Dao
interface TaskExecutionLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: TaskExecutionLogEntity)

    @Query("SELECT * FROM task_execution_logs WHERE taskId = :taskId ORDER BY startedAt DESC LIMIT :limit")
    suspend fun recentForTask(taskId: String, limit: Int): List<TaskExecutionLogEntity>

    @Query("SELECT * FROM task_execution_logs ORDER BY startedAt DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<TaskExecutionLogEntity>

    @Query("DELETE FROM task_execution_logs WHERE taskId = :taskId")
    suspend fun deleteForTask(taskId: String)

    /** 清理超出保留条数的旧记录：按时间倒序保留前 [keep] 条，其余删除。 */
    @Query("DELETE FROM task_execution_logs WHERE id NOT IN (SELECT id FROM task_execution_logs ORDER BY startedAt DESC LIMIT :keep)")
    suspend fun prune(keep: Int)
}
