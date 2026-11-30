package com.aiverse.feature.settings.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.aiverse.core.datastore.preferencesCorruptionHandler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.schedulerToggleDataStore by preferencesDataStore(
    name = "scheduler_toggle",
    corruptionHandler = preferencesCorruptionHandler
)

/**
 * 定时任务「内置能力」开关：控制定时任务入口、`/schedule` 命令、AI 自建任务工具与后台扫描触发。
 *
 * 只控制调用与展示，不删除已保存的任务和执行历史（关闭后重新开启即可恢复）。默认开启（true）。
 */
@Singleton
class SchedulerToggleRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    /** 定时任务开关流；未设置时回退到 true（默认开启）。 */
    val enabledFlow: Flow<Boolean> =
        context.schedulerToggleDataStore.data.map { it[ENABLED_KEY] ?: true }

    /** 冷读一次当前定时任务开关状态。 */
    suspend fun isEnabled(): Boolean = enabledFlow.first()

    /** 设置定时任务开关。 */
    suspend fun setEnabled(enabled: Boolean) {
        context.schedulerToggleDataStore.edit { it[ENABLED_KEY] = enabled }
    }

    private companion object {
        val ENABLED_KEY = booleanPreferencesKey("enabled")
    }
}
