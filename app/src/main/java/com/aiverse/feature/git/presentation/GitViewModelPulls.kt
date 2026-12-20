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

// 从 GitViewModel 拆出的扩展函数：PR 列表、详情、检查与创建

    /**
     * 加载当前过滤下的 PR 列表。GitHub / Gitee / GitCode 仓库且有对应 token 时请求；
     * 否则置已加载（展示提示态）。列表返回后异步给前 [GitViewModel.PR_CHECKS_ON_LIST] 条拉 CI 汇总，
     * 只有 GitHub 有 CI 接口，其余平台跳过，不阻塞列表展示。
     */
    internal fun GitViewModel.loadPulls() {
        val current = _state.value
        if (!current.isPullPlatform || !current.hasGitHubToken) {
            pullsLoadJob?.cancel()
            pullChecksJob?.cancel()
            _state.update { it.copy(pullsLoaded = true, pullsLoading = false) }
            return
        }
        val filter = current.pullsFilter
        pullsLoadJob?.cancel()
        pullChecksJob?.cancel()
        _state.update { it.copy(pullsLoading = true, pullsError = null, pullChecks = emptyMap()) }
        pullsLoadJob = viewModelScope.launch {
            try {
                val list = pullRequestsRepository.listPullRequests(filter).getOrThrow()
                if (_state.value.pullsFilter != filter) return@launch
                _state.update { it.copy(pulls = list, pullsLoading = false, pullsLoaded = true, pullsError = null) }
                loadPullChecks(list, filter)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载 PR 列表失败", e)
                if (_state.value.pullsFilter != filter) return@launch
                _state.update { it.copy(pullsLoading = false, pullsLoaded = true, pullsError = e.message) }
            }
        }
    }

    /** 切换 PR 过滤（open/closed/all）并重新拉取。 */
    internal fun GitViewModel.setPullsFilter(filter: String) {
        if (_state.value.pullsFilter == filter) return
        _state.update {
            it.copy(
                pullsFilter = filter,
                pulls = emptyList(),
                pullsLoaded = false,
                pullsError = null,
                pullChecks = emptyMap()
            )
        }
        loadPulls()
    }

    /** 切换 PR 排序方式（newest/oldest/updated）。 */
    internal fun GitViewModel.setPullsSort(sort: String) {
        if (_state.value.pullsSort == sort) return
        _state.update { it.copy(pullsSort = sort) }
    }

    /**
     * 给列表前若干条 PR 拉 CI 汇总。单条失败不影响其它项；结果回写前再次校验过滤条件，
     * 避免切换过滤后旧请求把徽章写到新列表上。
     */
    internal fun GitViewModel.loadPullChecks(pulls: List<GitHubPullRequest>, filter: String) {
        if (!_state.value.isGitHub) return
        val targets = pulls.take(GitViewModel.PR_CHECKS_ON_LIST).filter { it.head.sha.isNotBlank() }
        if (targets.isEmpty()) return
        pullChecksJob = viewModelScope.launch {
            val semaphore = Semaphore(GitViewModel.PR_CHECKS_CONCURRENCY)
            val results = coroutineScope {
                targets.map { pr ->
                    async {
                        semaphore.withPermit {
                            pr.number to pullRequestsRepository.getChecks(pr.head.sha).getOrNull()
                        }
                    }
                }.awaitAll()
            }
            if (_state.value.pullsFilter != filter) return@launch
            val summaries = results.mapNotNull { (number, summary) -> summary?.let { number to it } }.toMap()
            if (summaries.isEmpty()) return@launch
            _state.update { it.copy(pullChecks = it.pullChecks + summaries) }
        }
    }

    /** 打开某条 PR 的详情页：并行拉详情、CI 与评论；失败时页内显示错误+重试。 */
    internal fun GitViewModel.openPullRequestDetail(number: Long) {
        pullDetailJob?.cancel()
        pullDetailChecksPollJob?.cancel()
        _state.update {
            it.copy(
                pullDetailNumber = number,
                pullDetail = null,
                pullDetailLoading = true,
                pullDetailChecks = null,
                pullDetailChecksLoading = true,
                pullComments = emptyList(),
                pullCommentsLoading = true,
                pullActionBusy = false,
                pullCommits = emptyList(),
                pullCommitsLoading = true,
                pullFiles = emptyList(),
                pullFilesLoading = true
            )
        }
        pullDetailJob = viewModelScope.launch {
            try {
                val pr = pullRequestsRepository.getPullRequest(number).getOrThrow()
                if (_state.value.pullDetailNumber != number) return@launch
                _state.update { it.copy(pullDetail = pr, pullDetailLoading = false) }
                launch { loadPullDetailChecks(number, pr.head.sha) }
                launch { loadPullCommentsFor(number) }
                launch { loadPullCommitsFor(number) }
                launch { loadPullFilesFor(number) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载 PR 详情失败: $number", e)
                if (_state.value.pullDetailNumber != number) return@launch
                _state.update {
                    it.copy(
                        pullDetail = null,
                        pullDetailLoading = false,
                        pullDetailChecksLoading = false,
                        pullCommentsLoading = false,
                        pullCommitsLoading = false,
                        pullFilesLoading = false
                    )
                }
            }
        }
    }

    /** 关闭 PR 详情页。 */
    internal fun GitViewModel.closePullRequestDetail() {
        pullDetailJob?.cancel()
        pullDetailChecksPollJob?.cancel()
        _state.update {
            it.copy(
                pullDetailNumber = null,
                pullDetail = null,
                pullDetailLoading = false,
                pullDetailChecks = null,
                pullDetailChecksLoading = false,
                pullComments = emptyList(),
                pullCommentsLoading = false,
                pullActionBusy = false,
                pullCommits = emptyList(),
                pullCommitsLoading = false,
                pullFiles = emptyList(),
                pullFilesLoading = false,
                prCommitDetailSha = null,
                prCommitFiles = emptyMap(),
                prCommitFilesLoading = null
            )
        }
    }

    internal suspend fun GitViewModel.loadPullDetailChecks(number: Long, sha: String) {
        if (!_state.value.isGitHub) {
            if (_state.value.pullDetailNumber == number) {
                _state.update { it.copy(pullDetailChecks = null, pullDetailChecksLoading = false) }
            }
            return
        }
        val summary = pullRequestsRepository.getChecks(sha).getOrNull()
        if (_state.value.pullDetailNumber != number) return
        _state.update { it.copy(pullDetailChecks = summary, pullDetailChecksLoading = false) }
        if (summary != null && summary.pending > 0) startPullDetailChecksPolling(number, sha)
    }

    /**
     * 详情页 CI 有限次轮询：仍处 pending 的检查按固定间隔复查，直到全部进入终态、达到次数上限
     * 或离开详情页。job 由 [closePullRequestDetail] / 切换 PR 取消，避免界面停在「进行中」或泄漏。
     */
    internal fun GitViewModel.startPullDetailChecksPolling(number: Long, sha: String) {
        if (sha.isBlank()) return
        pullDetailChecksPollJob?.cancel()
        pullDetailChecksPollJob = viewModelScope.launch {
            var attempt = 0
            while (attempt < GitViewModel.PR_CHECKS_POLL_MAX_ATTEMPTS) {
                delay(GitViewModel.PR_CHECKS_POLL_INTERVAL_MS)
                if (_state.value.pullDetailNumber != number) return@launch
                attempt++
                val summary = pullRequestsRepository.getChecks(sha).getOrNull() ?: continue
                if (_state.value.pullDetailNumber != number) return@launch
                _state.update { it.copy(pullDetailChecks = summary, pullDetailChecksLoading = false) }
                if (summary.pending <= 0) return@launch
            }
        }
    }

    internal suspend fun GitViewModel.loadPullCommentsFor(number: Long) {
        val comments = issuesRepository.getComments(number.toString()).getOrDefault(emptyList())
        if (_state.value.pullDetailNumber != number) return
        _state.update { it.copy(pullComments = comments, pullCommentsLoading = false) }
    }

    /** 在详情页发表评论（PR 评论与 issue 评论共用接口）。 */
    internal fun GitViewModel.addPullComment(body: String) {
        val number = _state.value.pullDetailNumber ?: return
        val text = body.trim()
        if (text.isEmpty() || _state.value.pullActionBusy) return
        _state.update { it.copy(pullActionBusy = true) }
        viewModelScope.launch {
            val result = issuesRepository.addComment(number.toString(), text)
            if (result.isSuccess) {
                _state.update { it.copy(pullActionBusy = false, toast = context.getString(R.string.git_pr_comment_success)) }
                loadPullCommentsFor(number)
            } else {
                _state.update { it.copy(pullActionBusy = false, toast = context.getString(R.string.git_pr_comment_failed)) }
            }
        }
    }

    /** 删除详情页评论。 */
    internal fun GitViewModel.deletePullComment(commentId: Long) {
        val number = _state.value.pullDetailNumber ?: return
        if (_state.value.pullActionBusy) return
        _state.update { it.copy(pullActionBusy = true) }
        viewModelScope.launch {
            val result = issuesRepository.deleteComment(commentId)
            if (result.isSuccess) {
                _state.update { it.copy(pullActionBusy = false, toast = context.getString(R.string.git_pr_comment_deleted)) }
                loadPullCommentsFor(number)
            } else {
                _state.update { it.copy(pullActionBusy = false, toast = context.getString(R.string.git_pr_comment_failed)) }
            }
        }
    }

    internal suspend fun GitViewModel.loadPullCommitsFor(number: Long) {
        val commits = pullRequestsRepository.listPullRequestCommits(number).getOrDefault(emptyList())
        if (_state.value.pullDetailNumber != number) return
        _state.update { it.copy(pullCommits = commits, pullCommitsLoading = false) }
    }

    internal suspend fun GitViewModel.loadPullFilesFor(number: Long) {
        val files = pullRequestsRepository.listPullRequestFiles(number).getOrDefault(emptyList())
        if (_state.value.pullDetailNumber != number) return
        _state.update { it.copy(pullFiles = files, pullFilesLoading = false) }
    }

    /**
     * 打开详情页某条提交的弹层。若文件清单（含 patch）尚未加载则懒加载（不置 busy，
     * 只读查看不应阻塞写操作）。与 [loadPullCommitsFor] 同款竞态守卫：离开详情页后丢弃过期结果。
     */
    internal fun GitViewModel.openPrCommitDetail(sha: String) {
        val current = _state.value
        if (current.prCommitDetailSha == sha) return
        _state.update { it.copy(prCommitDetailSha = sha) }
        if (sha in current.prCommitFiles) return
        val number = current.pullDetailNumber ?: return
        _state.update { it.copy(prCommitFilesLoading = sha) }
        viewModelScope.launch {
            val files = pullRequestsRepository.getCommit(sha).getOrNull()?.files.orEmpty()
            if (_state.value.pullDetailNumber != number) return@launch
            _state.update {
                it.copy(prCommitFiles = it.prCommitFiles + (sha to files), prCommitFilesLoading = null)
            }
        }
    }

    /** 关闭详情页提交弹层（保留已加载的文件清单缓存）。 */
    internal fun GitViewModel.closePrCommitDetail() = _state.update { it.copy(prCommitDetailSha = null) }

    /** 关闭/重开当前详情页 PR。 */
    internal fun GitViewModel.updatePullRequestState(state: String) {
        val number = _state.value.pullDetailNumber ?: return
        if (_state.value.pullActionBusy) return
        _state.update { it.copy(pullActionBusy = true) }
        viewModelScope.launch {
            try {
                val pull = pullRequestsRepository.setPullRequestState(number, state).getOrThrow()
                _state.update {
                    it.copy(
                        pullActionBusy = false,
                        pullDetail = pull,
                        toast = context.getString(
                            if (state == "closed") R.string.git_pr_close_success
                            else R.string.git_pr_reopen_success
                        )
                    )
                }
                loadPulls()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "更新 PR 状态失败: $number -> $state", e)
                _state.update {
                    it.copy(
                        pullActionBusy = false,
                        toast = context.getString(R.string.git_pr_action_failed)
                    )
                }
            }
        }
    }

    /** 关闭当前详情页 PR。 */
    internal fun GitViewModel.closePullRequest() = updatePullRequestState("closed")

    /** 重开当前详情页 PR。 */
    internal fun GitViewModel.reopenPullRequest() = updatePullRequestState("open")

    /** 合并当前详情页 PR。[method] 取 merge / squash / rebase。 */
    internal fun GitViewModel.mergePullRequest(method: String = "merge") {
        val number = _state.value.pullDetailNumber ?: return
        if (_state.value.pullActionBusy) return
        _state.update { it.copy(pullActionBusy = true) }
        viewModelScope.launch {
            try {
                val result = pullRequestsRepository.mergePullRequest(number, method).getOrThrow()
                if (!result.merged) {
                    _state.update {
                        it.copy(
                            pullActionBusy = false,
                            toast = result.message.ifBlank { context.getString(R.string.git_pr_merge_failed) }
                        )
                    }
                    return@launch
                }
                _state.update {
                    it.copy(
                        pullActionBusy = false,
                        toast = context.getString(R.string.git_pr_merge_success)
                    )
                }
                loadPulls()
                refreshPullRequestDetail()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "合并 PR 失败: $number", e)
                _state.update {
                    it.copy(
                        pullActionBusy = false,
                        toast = context.getString(R.string.git_pr_merge_failed)
                    )
                }
            }
        }
    }

    /** 打开新建 PR 弹层。 */
    internal fun GitViewModel.showCreatePull() = _state.update {
        it.copy(createPullVisible = true, createPullBusy = false, createPullError = null)
    }

    /** 关闭新建 PR 弹层。 */
    internal fun GitViewModel.hideCreatePull() = _state.update {
        it.copy(createPullVisible = false, createPullBusy = false, createPullError = null)
    }

    /** 基于已存在的远程分支创建 PR。 */
    internal fun GitViewModel.createPull(
        title: String,
        body: String?,
        head: String,
        base: String,
        draft: Boolean = false
    ) {
        if (_state.value.createPullBusy) return
        val cleanTitle = title.trim()
        val cleanHead = head.trim()
        val cleanBase = base.trim()
        if (cleanTitle.isBlank() || cleanHead.isBlank() || cleanBase.isBlank()) {
            _state.update { it.copy(createPullError = context.getString(R.string.git_pr_create_missing_fields)) }
            return
        }
        if (cleanHead == cleanBase) {
            _state.update { it.copy(createPullError = context.getString(R.string.git_pr_create_same_branch)) }
            return
        }
        _state.update { it.copy(createPullBusy = true, createPullError = null) }
        viewModelScope.launch {
            try {
                val pull = pullRequestsRepository
                    .createPullRequest(cleanTitle, cleanHead, cleanBase, body?.trim()?.ifBlank { null }, draft)
                    .getOrThrow()
                _state.update {
                    it.copy(
                        createPullBusy = false,
                        createPullVisible = false,
                        createPullError = null,
                        toast = context.getString(R.string.git_pr_create_success)
                    )
                }
                loadPulls()
                openPullRequestDetail(pull.number)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "创建 PR 失败", e)
                _state.update {
                    it.copy(
                        createPullBusy = false,
                        createPullError = context.getString(R.string.git_pr_create_failed, e.message.orEmpty())
                    )
                }
            }
        }
    }

    /**
     * 把当前工作区改动作为 PR 提交：新建分支 → 暂存全部 → 提交 → 推送 → 创建 PR。
     * 任一步失败都保留现场（已建分支/提交不会被回滚），错误显示在弹层里。
     */
    internal fun GitViewModel.createPullFromWorktree(
        title: String,
        body: String?,
        newBranch: String,
        base: String,
        commitMessage: String,
        draft: Boolean = false
    ) {
        if (_state.value.createPullBusy) return
        val cleanTitle = title.trim()
        val cleanBase = base.trim()
        val branch = newBranch.trim().ifBlank { "aiverse/pr-${System.currentTimeMillis() / 1000}" }
        val message = commitMessage.trim().ifBlank { cleanTitle }
        if (cleanTitle.isBlank() || cleanBase.isBlank() || message.isBlank()) {
            _state.update { it.copy(createPullError = context.getString(R.string.git_pr_create_missing_fields)) }
            return
        }
        if (!_state.value.hasRemote) {
            _state.update { it.copy(createPullError = context.getString(R.string.git_pr_create_no_remote)) }
            return
        }
        if (!_state.value.hasIdentity) {
            _state.update { it.copy(createPullError = context.getString(R.string.git_pr_create_no_identity)) }
            return
        }
        _state.update { it.copy(createPullBusy = true, createPullError = null) }
        viewModelScope.launch {
            try {
                val status = repository.status()
                if (!status.hasChanges) {
                    throw IllegalStateException(context.getString(R.string.git_pr_create_no_changes))
                }
                if (status.isDetached) {
                    throw IllegalStateException(context.getString(R.string.git_pr_create_detached))
                }
                repository.createBranch(branch, null, true)
                repository.stageAll()
                repository.commit(message)
                repository.push()
                val pull = pullRequestsRepository
                    .createPullRequest(cleanTitle, branch, cleanBase, body?.trim()?.ifBlank { null }, draft)
                    .getOrThrow()
                _state.update {
                    it.copy(
                        createPullBusy = false,
                        createPullVisible = false,
                        createPullError = null,
                        toast = context.getString(R.string.git_pr_create_success)
                    )
                }
                loadPulls()
                openPullRequestDetail(pull.number)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "从当前改动创建 PR 失败", e)
                _state.update {
                    it.copy(
                        createPullBusy = false,
                        createPullError = context.getString(R.string.git_pr_create_failed, e.message.orEmpty())
                    )
                }
            }
        }
    }
