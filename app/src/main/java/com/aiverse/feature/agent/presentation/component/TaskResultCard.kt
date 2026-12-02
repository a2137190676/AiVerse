package com.aiverse.feature.agent.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiverse.core.ui.ExpandableChevronIcon
import com.aiverse.R
import com.aiverse.core.theme.Brand
import com.aiverse.core.theme.LocalUIDensityTokens
import com.aiverse.core.theme.semanticColors
import com.aiverse.feature.agent.domain.command.TaskResultFile
import com.aiverse.feature.agent.domain.command.TaskResultScope
import com.aiverse.feature.agent.domain.command.TaskResultSummary

private const val MAX_VISIBLE_FILES = 100

/**
 * `/result` 任务结果卡片：本轮 / 本会话的文件改动、失败工具调用与可展开文件清单。
 * 无失败时只显示「未验证」，不把「没有失败」推断成「结果正确」。
 */
@Composable
internal fun TaskResultCard(result: TaskResultSummary, cardId: String) {
    var expanded by rememberSaveable(cardId) { mutableStateOf(false) }
    val t = LocalUIDensityTokens.current
    val semantic = MaterialTheme.semanticColors
    val scopeTitle = stringResource(
        if (result.scope == TaskResultScope.ALL) {
            R.string.chat_task_result_all_title
        } else {
            R.string.chat_task_result_latest_title
        }
    )
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = t.xs)) {
        ChatHairline()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(t.chipCorner))
                .background(chatMutedSurfaceColor())
                .padding(horizontal = t.sm, vertical = t.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(Modifier.width(t.sm))
                Text(
                    text = scopeTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(t.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.fileCount.toString(),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.chat_task_result_files_changed),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(t.xs)) {
                    ResultBadge(
                        label = stringResource(R.string.chat_task_result_new),
                        count = result.createdCount,
                        color = semantic.diffAdd
                    )
                    ResultBadge(
                        label = stringResource(R.string.chat_task_result_modified),
                        count = result.modifiedCount,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(t.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val failed = result.failedToolCalls
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (failed > 0) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                )
                Spacer(Modifier.width(t.xs))
                Text(
                    text = if (failed > 0) {
                        stringResource(R.string.chat_task_result_failed, failed)
                    } else {
                        stringResource(R.string.chat_task_result_unverified)
                    },
                    color = if (failed > 0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
            if (result.failedToolCalls == 0) {
                Text(
                    text = stringResource(R.string.chat_task_result_unverified_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = t.xs + 5.dp, top = 2.dp)
                )
            }

            Spacer(Modifier.height(t.sm))
            if (result.fileCount == 0) {
                Text(
                    text = stringResource(
                        if (result.scope == TaskResultScope.ALL) {
                            R.string.chat_task_result_no_files_all
                        } else {
                            R.string.chat_task_result_no_files_latest
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(t.xs))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { expanded = !expanded }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.chat_task_result_file_list, result.fileCount),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    ExpandableChevronIcon(
                        expanded = expanded,
                        contentDescription = if (expanded) {
                            stringResource(R.string.common_collapse_action)
                        } else {
                            stringResource(R.string.common_expand)
                        },
                        tint = Brand.IconGray,
                        size = 16.dp
                    )
                }
                if (expanded) {
                    val visible = result.files.take(MAX_VISIBLE_FILES)
                    Column(modifier = Modifier.padding(top = t.xs)) {
                        visible.forEach { file -> ResultFileRow(file) }
                    }
                    val hidden = result.omittedFileCount + (result.files.size - visible.size)
                    if (hidden > 0) {
                        Text(
                            text = stringResource(R.string.chat_task_result_more_files, hidden),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = t.xs)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultBadge(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(color.copy(alpha = 0.10f))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = count.toString(),
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ResultFileRow(file: TaskResultFile) {
    val semantic = MaterialTheme.semanticColors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = file.path,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val badgeColor = if (file.isNew) semantic.diffAdd else MaterialTheme.colorScheme.onSurfaceVariant
                Text(
                    text = stringResource(
                        if (file.isNew) R.string.chat_task_result_new else R.string.chat_task_result_modified
                    ),
                    color = badgeColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(badgeColor.copy(alpha = 0.10f))
                        .padding(horizontal = 4.dp, vertical = 0.5.dp)
                )
                if (file.addedLines > 0) {
                    Text(
                        text = stringResource(R.string.chat_task_result_added_lines, file.addedLines),
                        color = semantic.diffAdd,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp
                    )
                }
                if (file.removedLines > 0) {
                    Text(
                        text = stringResource(R.string.chat_task_result_removed_lines, file.removedLines),
                        color = semantic.diffRemove,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
