package com.aiverse.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiverse.feature.scheduler.data.repository.ScheduledTaskRepository
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.model.TaskExecutionLog
import com.aiverse.feature.scheduler.domain.parser.ScheduleParser
import com.aiverse.feature.settings.data.repository.SchedulerToggleRepository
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

/** 新建任务的校验结果：成功 / 名称或指令为空 / 触发表达式无法解析。文案由页面层按结果映射。 */
sealed interface CreateTaskResult {
    data object Success : CreateTaskResult
    data object EmptyFields : CreateTaskResult
    data object InvalidTrigger : CreateTaskResult
}

/** 设置页定时任务管理：观察任务表，提供启停、删除、标签批量操作、导出导入与执行历史查看。
 * 读写都走仓储层，Room 线程池统一放 IO。
 */
@HiltViewModel
class ScheduledTasksViewModel @Inject constructor(
    private val repository: ScheduledTaskRepository,
    private val schedulerToggleRepository: SchedulerToggleRepository
) : ViewModel() {

    /** 定时任务能力总开关；null 表示配置尚未读到，此时入口不渲染，避免先画后改的一闪而过。 */
    private val _schedulerEnabled = MutableStateFlow<Boolean?>(null)
    val schedulerEnabled: StateFlow<Boolean?> = _schedulerEnabled.asStateFlow()

    private val _state = MutableStateFlow(ScheduledTasksUiState())
    val state: StateFlow<ScheduledTasksUiState> = _state.asStateFlow()

    init {
        // 配置读到前保持 null：未就绪时入口不渲染，就绪后再按真实开关显隐，两种状态都不闪。
        viewModelScope.launch { _schedulerEnabled.value = schedulerToggleRepository.isEnabled() }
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

    /** 页面内新建任务：校验名称 / 指令与触发表达式，解析成功后落盘并计算下次执行时间。 */
    suspend fun createTask(
        name: String,
        trigger: String,
        instruction: String,
        tags: List<String>
    ): CreateTaskResult {
        val trimmedName = name.trim()
        val trimmedInstruction = instruction.trim()
        if (trimmedName.isBlank() || trimmedInstruction.isBlank()) return CreateTaskResult.EmptyFields
        val now = System.currentTimeMillis()
        val oneTime = ScheduleParser.parseOneTime(trigger.trim(), now)
        val cron = if (ScheduleParser.isValidCron(trigger.trim())) trigger.trim() else null
        if (oneTime == null && cron == null) return CreateTaskResult.InvalidTrigger
        val task = ScheduledTask(
            name = trimmedName,
            cronExpression = cron,
            oneTimeTrigger = oneTime,
            instruction = trimmedInstruction,
            tags = tags,
            createdAt = now,
            updatedAt = now,
            nextRunAt = cron?.let { ScheduleParser.nextCronRun(it, now) } ?: oneTime?.atMillis
        )
        withContext(Dispatchers.IO) { repository.upsert(task) }
        return CreateTaskResult.Success
    }

    /** 批量删除：多选后一键清理，删除后由观察流自动刷新列表。 */
    fun deleteByIds(ids: List<String>) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { ids.forEach { repository.delete(it) } }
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
