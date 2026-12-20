package com.aiverse.feature.git.presentation

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiverse.R
import com.aiverse.core.util.FileLogger
import com.aiverse.core.util.LineDiff
import com.aiverse.feature.agent.domain.workflow.AgentWorkflow
import com.aiverse.feature.git.domain.GitCommandFailureException
import com.aiverse.feature.git.domain.GitOutputTooLargeException
import com.aiverse.feature.git.domain.GitErrorMessage
import com.aiverse.feature.git.domain.GitHubIssuesRepository
import com.aiverse.feature.git.domain.GitHubPullRequestsRepository
import com.aiverse.feature.git.domain.GitRepository
import com.aiverse.feature.git.domain.PatchDiffParser
import com.aiverse.feature.git.domain.IssuePlatform
import com.aiverse.feature.git.domain.parseGithubRepoUrl
import com.aiverse.feature.git.domain.parseIssueRepo
import com.aiverse.feature.git.domain.model.GitBranch
import com.aiverse.feature.git.domain.model.GitCommit
import com.aiverse.feature.git.domain.model.GitFileChange
import com.aiverse.feature.git.domain.model.GitGraph
import com.aiverse.feature.git.domain.model.GitHubCheckSummary
import com.aiverse.feature.git.domain.model.GitHubCommitFile
import com.aiverse.feature.git.domain.model.GitHubComment
import com.aiverse.feature.git.domain.model.GitHubIssue
import com.aiverse.feature.git.domain.model.GitHubPullRequest
import com.aiverse.feature.git.domain.model.GitHubPullRequestCommit
import com.aiverse.feature.git.domain.model.GitHubPullRequestFile
import com.aiverse.feature.git.domain.model.GitStash
import com.aiverse.feature.git.domain.model.GitStatus
import com.aiverse.feature.git.domain.model.GitTab
import com.aiverse.feature.git.domain.model.GitTag
import com.aiverse.feature.git.presentation.component.DiffData
import com.aiverse.feature.git.presentation.component.DiffRow
import com.aiverse.feature.git.presentation.component.highlightCode
import com.aiverse.feature.git.presentation.component.inferSyntaxLanguage
import com.aiverse.feature.settings.data.repository.AppThemeMode
import com.aiverse.feature.settings.data.repository.ThemeSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// 从 GitViewModel 拆出的扩展函数：Issue 列表、详情与批量操作

    /**
     * 加载当前过滤下的 GitHub issue 列表。仅 GitHub 仓库且有 token 时请求；否则置已加载（展示相应提示态）。
     * 不置 busy——只读查看不应阻塞 status/branches 的写操作。
     */
    internal fun GitViewModel.loadIssues() {
        val current = _state.value
        if (!current.isIssuePlatform || !current.hasGitHubToken) {
            issuesLoadJob?.cancel()
            _state.update { it.copy(issuesLoaded = true, issuesLoading = false) }
            return
        }
        val filter = current.issuesFilter
        issuesLoadJob?.cancel()
        _state.update { it.copy(issuesLoading = true, issuesError = null) }
        issuesLoadJob = viewModelScope.launch {
            try {
                val list = issuesRepository.listIssues(filter).getOrThrow()
                _state.update { it.copy(issues = list, issuesLoading = false, issuesLoaded = true, issuesError = null) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载 issue 列表失败", e)
                _state.update { it.copy(issuesLoading = false, issuesLoaded = true, issuesError = e.message) }
            }
        }
    }

    /** 切换 issue 过滤（"open"/"closed"）并重新拉取。 */
    internal fun GitViewModel.setIssuesFilter(filter: String) {
        if (_state.value.issuesFilter == filter) return
        _state.update { it.copy(issuesFilter = filter, issues = emptyList(), issuesLoaded = false, issuesError = null) }
        loadIssues()
    }

    /** 打开某条 issue 的详情页并拉取详情；加载失败时页内显示错误+重试（issueDetail 保持 null）。 */
    internal fun GitViewModel.openIssueDetail(number: String) {
        val current = _state.value
        if (current.issueDetailNumber == number && current.issueDetail != null) return
        _state.update { it.copy(issueDetailNumber = number, issueDetail = null, issueDetailLoading = true) }
        viewModelScope.launch {
            try {
                val issue = issuesRepository.getIssue(number).getOrThrow()
                // 只应用仍为当前查看编号的结果，避免快速切换时过期详情覆盖。
                if (_state.value.issueDetailNumber != number) return@launch
                _state.update { it.copy(issueDetail = issue, issueDetailLoading = false) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载 issue 详情失败: $number", e)
                if (_state.value.issueDetailNumber != number) return@launch
                _state.update { it.copy(issueDetail = null, issueDetailLoading = false) }
            }
        }
    }

    /** 关闭 issue 详情页。 */
    internal fun GitViewModel.closeIssueDetail() = _state.update { it.copy(issueDetailNumber = null, issueDetail = null, issueDetailLoading = false) }

    /** 切换 issue 排序方式（newest/oldest/updated/comments）。 */
    internal fun GitViewModel.setIssuesSort(sort: String) {
        if (_state.value.issuesSort == sort) return
        _state.update { it.copy(issuesSort = sort) }
    }

    /** 创建 issue；成功后刷新列表，失败只提示。 */
    internal fun GitViewModel.createIssue(
        title: String,
        body: String?,
        labels: List<String>? = null,
        assignees: List<String>? = null
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        viewModelScope.launch {
            val result = issuesRepository.createIssue(
                cleanTitle,
                body?.trim()?.ifBlank { null },
                labels?.filter { it.isNotBlank() }?.ifEmpty { null },
                assignees?.filter { it.isNotBlank() }?.ifEmpty { null }
            )
            if (result.isSuccess) {
                _state.update { it.copy(toast = context.getString(R.string.git_issue_create_success)) }
                loadIssues()
            } else {
                _state.update { it.copy(toast = context.getString(R.string.git_issue_create_failed)) }
            }
        }
    }

    /** 切换多选：进入/退出多选模式，进入时清空已选。 */
    internal fun GitViewModel.toggleIssueSelectionMode() {
        _state.update { it.copy(issueSelectionMode = !it.issueSelectionMode, selectedIssueNumbers = emptySet()) }
    }

    /** 勾选/取消勾选单条 issue。 */
    internal fun GitViewModel.toggleIssueSelection(number: String) {
        _state.update {
            val selected = it.selectedIssueNumbers
            it.copy(selectedIssueNumbers = if (number in selected) selected - number else selected + number)
        }
    }

    /** 清空多选（退出多选并清空选中）。 */
    internal fun GitViewModel.clearIssueSelection() = _state.update { it.copy(issueSelectionMode = false, selectedIssueNumbers = emptySet()) }

    /** 全选当前列表中的 issue。 */
    internal fun GitViewModel.selectAllVisibleIssues() {
        _state.update { it.copy(selectedIssueNumbers = it.issues.map { i -> i.number }.toSet()) }
    }

    /** 批量关闭选中的 issue；成功后刷新列表并清空选择。 */
    internal fun GitViewModel.bulkCloseSelected() {
        val selected = _state.value.selectedIssueNumbers
        if (selected.isEmpty() || _state.value.issueBulkBusy) return
        _state.update { it.copy(issueBulkBusy = true, issueActionError = null) }
        viewModelScope.launch {
            var failed = 0
            try {
                for (number in selected) {
                    val r = issuesRepository.closeIssue(number)
                    if (r.isFailure) failed++
                }
                _state.update {
                    it.copy(
                        issueBulkBusy = false,
                        issueSelectionMode = false,
                        selectedIssueNumbers = emptySet(),
                        toast = context.getString(
                            if (failed == 0) R.string.git_issue_bulk_close_success
                            else R.string.git_issue_bulk_close_partial, selected.size - failed, failed
                        )
                    )
                }
                loadIssues()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "批量关闭 issue 失败", e)
                _state.update { it.copy(issueBulkBusy = false, issueActionError = e.message) }
            }
        }
    }

    /** 批量给选中的 issue 添加标签；成功后刷新列表并清空选择。 */
    internal fun GitViewModel.bulkAddLabelsToSelected(labels: List<String>) {
        val selected = _state.value.selectedIssueNumbers
        if (selected.isEmpty() || labels.isEmpty() || _state.value.issueBulkBusy) return
        _state.update { it.copy(issueBulkBusy = true, issueActionError = null) }
        viewModelScope.launch {
            var failed = 0
            try {
                for (number in selected) {
                    val r = issuesRepository.addLabels(number, labels)
                    if (r.isFailure) failed++
                }
                _state.update {
                    it.copy(
                        issueBulkBusy = false,
                        issueSelectionMode = false,
                        selectedIssueNumbers = emptySet(),
                        toast = context.getString(
                            if (failed == 0) R.string.git_issue_bulk_label_success
                            else R.string.git_issue_bulk_label_partial, selected.size - failed, failed
                        )
                    )
                }
                loadIssues()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "批量加标签失败", e)
                _state.update { it.copy(issueBulkBusy = false, issueActionError = e.message) }
            }
        }
    }

    /** 批量给选中的 issue 分配受理人；成功后刷新列表并清空选择。 */
    internal fun GitViewModel.bulkSetAssigneesToSelected(assignees: List<String>) {
        val selected = _state.value.selectedIssueNumbers
        if (selected.isEmpty() || assignees.isEmpty() || _state.value.issueBulkBusy) return
        _state.update { it.copy(issueBulkBusy = true, issueActionError = null) }
        viewModelScope.launch {
            var failed = 0
            try {
                for (number in selected) {
                    val r = issuesRepository.setAssignees(number, assignees)
                    if (r.isFailure) failed++
                }
                _state.update {
                    it.copy(
                        issueBulkBusy = false,
                        issueSelectionMode = false,
                        selectedIssueNumbers = emptySet(),
                        toast = context.getString(
                            if (failed == 0) R.string.git_issue_bulk_assign_success
                            else R.string.git_issue_bulk_assign_partial, selected.size - failed, failed
                        )
                    )
                }
                loadIssues()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "批量分配受理人失败", e)
                _state.update { it.copy(issueBulkBusy = false, issueActionError = e.message) }
            }
        }
    }

    /** 懒加载当前 issue 的评论列表。 */
    internal fun GitViewModel.loadIssueComments(number: String) {
        if (_state.value.issueCommentsLoading) return
        _state.update { it.copy(issueCommentsLoading = true) }
        viewModelScope.launch {
            try {
                val comments = issuesRepository.getComments(number).getOrThrow()
                if (_state.value.issueDetailNumber != number) return@launch
                _state.update { it.copy(issueComments = comments, issueCommentsLoading = false) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载评论失败: $number", e)
                if (_state.value.issueDetailNumber != number) return@launch
                _state.update { it.copy(issueCommentsLoading = false) }
            }
        }
    }

    /**
     * 详情页通用写操作：置 busy → 执行 → 成功后重新拉取详情（+评论），失败置 [GitViewModel.GitUiState.issueActionError]。
     * [nameRes] 用于成功 toast；[refreshComments] 为 true 时操作后一并刷新评论。
     */
    internal fun GitViewModel.runIssueAction(
        @StringRes nameRes: Int,
        refreshComments: Boolean = false,
        successToast: (() -> String)? = null,
        action: suspend (String) -> Result<*>
    ) {
        if (_state.value.issueActionBusy) return
        val number = _state.value.issueDetailNumber ?: return
        _state.update { it.copy(issueActionBusy = true, issueActionError = null) }
        viewModelScope.launch {
            val name = context.getString(nameRes)
            try {
                action(number).getOrThrow()
                val issue = issuesRepository.getIssue(number).getOrNull()
                _state.update {
                    it.copy(
                        issueDetail = issue ?: it.issueDetail,
                        issueActionBusy = false,
                        toast = successToast?.invoke()
                            ?: context.getString(R.string.git_toast_action_success, name)
                    )
                }
                if (refreshComments) loadIssueComments(number)
                // 详情可能影响列表（关闭/重开/标签/受理人/里程碑），刷新列表保持同步。
                loadIssues()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "issue 详情写操作失败: $number", e)
                _state.update {
                    it.copy(
                        issueActionBusy = false,
                        issueActionError = e.message,
                        toast = context.getString(R.string.git_toast_action_failed, name, e.message ?: "")
                    )
                }
            }
        }
    }

    internal fun GitViewModel.closeIssueInDetail(stateReason: String) = runIssueAction(R.string.git_issue_action_close) { n ->
        issuesRepository.closeIssue(n, stateReason)
    }

    internal fun GitViewModel.reopenIssueInDetail() = runIssueAction(R.string.git_issue_action_reopen) { n -> issuesRepository.reopenIssue(n) }

    internal fun GitViewModel.addIssueComment(body: String) = runIssueAction(R.string.git_issue_action_comment, refreshComments = true) { n ->
        issuesRepository.addComment(n, body)
    }

    internal fun GitViewModel.deleteIssueComment(commentId: Long) = runIssueAction(R.string.git_issue_action_delete_comment, refreshComments = true) { n ->
        issuesRepository.deleteComment(commentId)
    }

    internal fun GitViewModel.addIssueLabels(labels: List<String>) = runIssueAction(R.string.git_issue_action_label) { n ->
        issuesRepository.addLabels(n, labels)
    }

    internal fun GitViewModel.removeIssueLabel(label: String) = runIssueAction(R.string.git_issue_action_label) { n ->
        issuesRepository.removeLabel(n, label)
    }

    internal fun GitViewModel.setIssueAssignees(assignees: List<String>) = runIssueAction(
        nameRes = R.string.git_issue_action_assignee,
        // 成功提示直接带上受理人，省得用户回列表才看到结果。
        successToast = {
            if (assignees.isEmpty()) {
                context.getString(R.string.git_toast_assignees_cleared)
            } else {
                context.getString(
                    R.string.git_toast_assignees_set,
                    assignees.joinToString(", ") { "@$it" }
                )
            }
        }
    ) { n -> issuesRepository.setAssignees(n, assignees) }

    internal fun GitViewModel.toggleIssueLock(locked: Boolean) = runIssueAction(R.string.git_issue_action_lock) { n ->
        issuesRepository.setIssueLock(n, locked)
    }
