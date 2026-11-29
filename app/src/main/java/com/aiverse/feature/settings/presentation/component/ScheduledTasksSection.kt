package com.aiverse.feature.settings.presentation.component

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aiverse.R
import com.aiverse.core.theme.Spacing
import com.aiverse.core.ui.AppSwitch
import com.aiverse.core.ui.AppTextField
import com.aiverse.core.ui.BatchDeleteConfirmDialog
import com.aiverse.feature.scheduler.domain.model.LogStatus
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.model.TaskExecutionLog
import com.aiverse.feature.settings.presentation.ScheduledTasksViewModel
import compose.icons.FeatherIcons
import compose.icons.feathericons.Clock
import compose.icons.feathericons.Download
import compose.icons.feathericons.Upload
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * 设置页定时任务管理（#318 P3）：任务列表 + 启停 + 删除 + 详情执行记录 + JSON 导出导入。
 * 标签批量启停 / 删除走 `/schedule tag` 命令，仓储层已提供对应批量口。
 */
@Composable
internal fun ScheduledTasksSection(viewModel: ScheduledTasksViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    var showImport by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }
    var taskToDelete by remember { mutableStateOf<ScheduledTask?>(null) }

    // 导出完成后把 JSON 复制到剪贴板并提示。
    LaunchedEffect(state.exportPayload) {
        val payload = state.exportPayload ?: return@LaunchedEffect
        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("scheduler_tasks", payload)))
        Toast.makeText(context, context.getString(R.string.common_copy_success), Toast.LENGTH_SHORT).show()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Spacing.md,
                end = Spacing.md,
                top = Spacing.md,
                bottom = Spacing.md
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item {
                SettingsGroup {
                    SettingsRow(
                        icon = FeatherIcons.Download,
                        title = stringResource(R.string.scheduler_action_export),
                        onClick = { viewModel.export() }
                    )
                    SettingsDivider()
                    SettingsRow(
                        icon = FeatherIcons.Upload,
                        title = stringResource(R.string.scheduler_action_import),
                        onClick = {
                            importText = ""
                            importError = null
                            showImport = true
                        }
                    )
                }
            }

            if (state.tasks.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.scheduler_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.md)
                    )
                }
            } else {
                itemsIndexed(
                    items = state.tasks,
                    key = { _, task -> task.id },
                    contentType = { _, _ -> "scheduler-task-row" }
                ) { index, task ->
                    LazyGroupItem(index = index, lastIndex = state.tasks.lastIndex) {
                        SchedulerTaskRow(
                            task = task,
                            onClick = { viewModel.openDetail(task.id) },
                            onToggleEnabled = { enabled -> viewModel.setEnabled(task.id, enabled) }
                        )
                    }
                }
            }
        }
    }

    state.selectedTaskId?.let { id ->
        val task = state.tasks.firstOrNull { it.id == id } ?: return@let
        SchedulerTaskDetailDialog(
            task = task,
            logs = state.logs,
            onClose = viewModel::closeDetail,
            onDelete = { taskToDelete = task }
        )
    }

    taskToDelete?.let { target ->
        BatchDeleteConfirmDialog(
            title = stringResource(R.string.scheduler_delete_confirm),
            message = target.name,
            onConfirm = {
                viewModel.delete(target.id)
                taskToDelete = null
                viewModel.closeDetail()
            },
            onDismiss = { taskToDelete = null }
        )
    }

    if (showImport) {
        AlertDialog(
            onDismissRequest = { showImport = false },
            title = { Text(stringResource(R.string.scheduler_import_title)) },
            text = {
                Column {
                    AppTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        placeholder = stringResource(R.string.scheduler_import_hint),
                        singleLine = false,
                        maxLines = 8
                    )
                    importError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = Spacing.sm)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        runCatching { viewModel.importJson(importText) }
                            .onSuccess {
                                showImport = false
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.scheduler_import_confirm) + " · $it",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .onFailure {
                                importError = context.getString(
                                    R.string.scheduler_import_failed,
                                    it.message ?: "JSON"
                                )
                            }
                    }
                }) {
                    Text(stringResource(R.string.scheduler_import_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImport = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

/** 单条任务行：图标 + 名称·触发摘要 + 启停开关。 */
@Composable
private fun SchedulerTaskRow(
    task: ScheduledTask,
    onClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = FeatherIcons.Clock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = taskTriggerSummary(task),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        AppSwitch(checked = task.enabled, onCheckedChange = onToggleEnabled)
    }
}

/** 任务详情弹窗：基本信息 + 最近执行记录。 */
@Composable
private fun SchedulerTaskDetailDialog(
    task: ScheduledTask,
    logs: List<TaskExecutionLog>,
    onClose: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.scheduler_detail_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                DetailLine(stringResource(R.string.scheduler_trigger_cron), task.cronExpression)
                DetailLine(stringResource(R.string.scheduler_next_run), formatTime(task.nextRunAt))
                if (task.tags.isNotEmpty()) {
                    DetailLine(stringResource(R.string.scheduler_tags), task.tags.joinToString(", "))
                }
                Text(
                    text = stringResource(R.string.scheduler_logs_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.sm)
                )
                if (logs.isEmpty()) {
                    Text(
                        text = stringResource(R.string.scheduler_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    logs.forEach { log -> LogRow(log) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(stringResource(R.string.common_close))
            }
        },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error)
            }
        }
    )
}

@Composable
private fun DetailLine(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(Spacing.xl)
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun LogRow(log: TaskExecutionLog) {
    val statusText = when (log.status) {
        LogStatus.SUCCESS -> stringResource(R.string.scheduler_status_success)
        LogStatus.FAILED -> stringResource(R.string.scheduler_status_failed)
        LogStatus.RUNNING -> stringResource(R.string.scheduler_status_running)
        LogStatus.MISSED -> stringResource(R.string.scheduler_status_missed)
    }
    Column(modifier = Modifier.padding(vertical = Spacing.xs)) {
        Text(
            text = "${formatTime(log.startedAt)} · $statusText",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (!log.summary.isBlank()) {
            Text(
                text = log.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        log.error?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun taskTriggerSummary(task: ScheduledTask): String {
    val expr = task.cronExpression ?: task.oneTimeTrigger?.naturalLanguage
    return if (expr != null) {
        "${stringResource(R.string.scheduler_trigger_cron)} · $expr"
    } else {
        stringResource(R.string.scheduler_trigger_one_time)
    }
}

private fun formatTime(millis: Long?): String {
    if (millis == null) return "—"
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(millis)
}
