package com.aiverse.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiverse.feature.scheduler.data.repository.ScheduledTaskRepository
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.model.TaskExecutionLog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** 定时任务管理页状态（#318 P3）。 */
data class ScheduledTasksUiState(
    val tasks: List<ScheduledTask> = emptyList(),
    val logs: List<TaskExecutionLog> = emptyList(),
    val selectedTaskId: String? = null,
    /** 最近一次导出的 JSON，供页面复制；null 表示尚未导出。 */
    val exportPayload: String? = null
)

/**
 * 设置页定时任务管理：观察任务表，提供启停、删除、标签批量操作、导出导入与执行历史查看。
 * 读写都走仓储层，Room 线程池统一放 IO。
 */
@HiltViewModel
class ScheduledTasksViewModel @Inject constructor(
    private val repository: ScheduledTaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ScheduledTasksUiState())
    val state: StateFlow<ScheduledTasksUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll().collect { tasks ->
                _state.value = _state.value.copy(tasks = tasks)
                _state.value.selectedTaskId?.let { refreshLogs(it) }
            }
        }
    }

    fun setEnabled(id: String, enabled: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.setEnabled(id, enabled) }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.delete(id) }
            if (_state.value.selectedTaskId == id) {
                _state.value = _state.value.copy(selectedTaskId = null, logs = emptyList())
            }
        }
    }

    fun openDetail(id: String) {
        _state.value = _state.value.copy(selectedTaskId = id)
        viewModelScope.launch { refreshLogs(id) }
    }

    fun closeDetail() {
        _state.value = _state.value.copy(selectedTaskId = null, logs = emptyList())
    }

    fun enableByTag(tag: String) = batchTag(tag, enabled = true, delete = false)

    fun disableByTag(tag: String) = batchTag(tag, enabled = false, delete = false)

    fun deleteByTag(tag: String) = batchTag(tag, enabled = false, delete = true)

    private fun batchTag(tag: String, enabled: Boolean, delete: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                if (delete) repository.deleteByTag(tag) else repository.setEnabledByTag(tag, enabled)
            }
        }
    }

    /** 导出全部任务为 JSON，写入 [ScheduledTasksUiState.exportPayload]。 */
    fun export() {
        viewModelScope.launch {
            val payload = withContext(Dispatchers.IO) { repository.exportJson() }
            _state.value = _state.value.copy(exportPayload = payload)
        }
    }

    /** 从 JSON 导入，返回导入条数；失败抛异常由调用方提示。 */
    suspend fun importJson(content: String): Int = withContext(Dispatchers.IO) {
        repository.importJson(content).size
    }

    private suspend fun refreshLogs(id: String) {
        val logs = withContext(Dispatchers.IO) { repository.recentLogs(id) }
        _state.value = _state.value.copy(logs = logs)
    }
}
