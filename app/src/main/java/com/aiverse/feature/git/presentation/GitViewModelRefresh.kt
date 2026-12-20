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

// 从 GitViewModel 拆出的扩展函数：刷新、分支与远程状态加载

    /** 并发拉取轻量快照：status + graph(本地 refs) + remote + 可选 identity。 */
    internal suspend fun GitViewModel.loadSnapshot(includeIdentity: Boolean): GitViewModel.RepoSnapshot = coroutineScope {
        val s = async { repository.status() }
        val localRefs = async { repository.localRefsOnly() }
        val r = async { repository.hasRemote() }
        val id = async { if (includeIdentity) repository.getUserName().isNotBlank() else false }
        val g = async { repository.graph(refs = localRefs.await()) }
        val remoteUrl = async { repository.getRepoUrl() }
        val hasToken = async { issuesRepository.hasGitHubToken() }
        val status = s.await()
        val remote = remoteUrl.await()
        GitViewModel.RepoSnapshot(
            status, g.await(), r.await(), id.await(), reloadExpandedUntrackedDirs(status),
            remote, hasToken.await(), parseIssueRepo(remote)?.first
        )
    }

    /**
     * 刷新后重查已展开的未跟踪目录，保住展开态。只保留仍出现在 [GitStatus.untracked] 里的目录——
     * 目录被暂存或删除后就不该再留着陈旧的文件列表。
     */
    internal suspend fun GitViewModel.reloadExpandedUntrackedDirs(status: GitStatus): Map<String, List<String>> {
        val dirs = _state.value.untrackedDirFiles.keys.filter { it in status.untracked }
        if (dirs.isEmpty()) return emptyMap()
        return coroutineScope {
            dirs.map { dir -> dir to async { repository.untrackedFilesIn(dir) } }
                .associate { (dir, deferred) -> dir to deferred.await() }
        }
    }

    internal fun GitViewModel.setTab(tab: GitTab) {
        _state.update { it.copy(tab = tab) }
        // 兜底：进入页面即已异步加载；若尚未开始/完成（如加载失败后重进），切 tab 时再补一次。
        if (tab == GitTab.BRANCHES && !_state.value.branchesLoaded && !_state.value.branchesLoading) {
            loadBranches()
        }
    }

    /**
     * 加载全量分支/标签（进入页面 [refresh] 成功后即触发，无需等切 BRANCHES tab）。
     * 一次 [repository.loadAllRefs] 拉取，填充 branches/tags 并用全量 refs 更新 graph 的标注。
     * 不置 busy，只读不阻塞写操作。已加载过则跳过；写操作后需手动调 [refreshBranchesIfLoaded] 同步。
     */
    internal fun GitViewModel.loadBranches() {
        if (_state.value.branchesLoading || _state.value.branchesLoaded) return
        _state.update { it.copy(branchesLoading = true) }
        viewModelScope.launch {
            try {
                val allRefs = repository.loadAllRefs()
                // 用全量 refs 更新 graph 标注（远程分支+标签补全）。
                val graph = repository.graphAppend(_state.value.graph.commits, allRefs.refsByCommit)
                val commits = graph.toGitCommits()
                _state.update {
                    it.copy(branches = allRefs.branches, tags = allRefs.tags, graph = graph, commits = commits, branchesLoading = false, branchesLoaded = true)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载分支列表失败", e)
                _state.update { it.copy(branchesLoading = false, toast = context.getString(R.string.git_toast_load_branches_failed, e.message)) }
            }
        }
    }

    /**
     * 写操作后同步刷新已加载的分支/标签（若已加载过）。未加载过则不主动拉，保持延迟加载语义。
     */
    internal fun GitViewModel.refreshBranchesIfLoaded() {
        if (!_state.value.branchesLoaded) return
        viewModelScope.launch {
            try {
                val allRefs = repository.loadAllRefs()
                _state.update { it.copy(branches = allRefs.branches, tags = allRefs.tags) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "刷新分支列表失败", e)
            }
        }
    }

    internal fun GitViewModel.refresh() {
        if (_state.value.busy) return
        // 容器未就绪时不执行 git 命令，直接提示用户去终端页完成初始化，避免误显示"非 Git 仓库"。
        repository.notReadyHint()?.let { hint ->
            _state.update { it.copy(loading = false, toast = hint) }
            return
        }
        _state.update { it.copy(loading = true, toast = null) }
        viewModelScope.launch {
            try {
                // 发现工作区里的 git 仓库（根 + 一层子目录），选中当前或默认仓库。
                val repos = repository.discoverRepos()
                val subdirs = repository.listSubdirectories()
                val workspaceRoot = repository.workspaceRoot()
                val current = repository.currentRepoPath
                // 当前选中仓库已不在发现列表（如切换了工作区）时回退默认：工作区根优先，否则第一个子目录仓库。
                val effectiveRepo = current?.takeIf { it in repos } ?: repos.firstOrNull()
                repository.setRepoPath(effectiveRepo)
                if (effectiveRepo == null) {
                    _state.update { it.copy(loading = false, notARepo = true, repos = repos, subdirs = subdirs, workspaceRoot = workspaceRoot, currentRepo = null) }
                    return@launch
                }
                val snap = loadSnapshot(includeIdentity = true)
                val commits = snap.graph.toGitCommits()
                _state.update {
                    it.copy(loading = false, notARepo = false, status = snap.status, commits = commits, graph = snap.graph, hasRemote = snap.hasRemote, hasIdentity = snap.hasIdentity, untrackedDirFiles = snap.untrackedDirFiles, branchesLoaded = false, branchesLoading = false, branches = emptyList(), tags = emptyList(), repos = repos, subdirs = subdirs, workspaceRoot = workspaceRoot, currentRepo = effectiveRepo, issues = emptyList(), issuesLoading = false, issuesLoaded = false, issuesError = null, issueDetailNumber = null, issueDetail = null, issueDetailLoading = false, issueComments = emptyList(), issueCommentsLoading = false, contributors = emptyList(), issueActionBusy = false, issueActionError = null, issueSelectionMode = false, selectedIssueNumbers = emptySet(), issueBulkBusy = false, pulls = emptyList(), pullsLoading = false, pullsLoaded = false, pullsError = null, pullChecks = emptyMap(), pullDetailNumber = null, pullDetail = null, pullDetailLoading = false, pullDetailChecks = null, pullDetailChecksLoading = false, pullComments = emptyList(), pullCommentsLoading = false, pullActionBusy = false, pullCommits = emptyList(), pullCommitsLoading = false, pullFiles = emptyList(), pullFilesLoading = false, createPullVisible = false, createPullBusy = false, createPullError = null, remoteUrl = snap.remoteUrl, isGitHub = snap.isGitHub, isPullPlatform = snap.issuePlatform != null, isIssuePlatform = snap.issuePlatform != null, hasGitHubToken = snap.hasGitHubToken)
                }
                // 页面已打开：后台拉取全量分支/标签，用户切到 BRANCHES tab 时无需再等。
                loadBranches()
                // GitHub 仓库且有 token 时后台拉取 issue / PR 列表；切仓库/手动刷新都会重置已加载标记重新拉取。
                loadIssues()
                loadPulls()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "刷新失败", e)
                _state.update { it.copy(loading = false, toast = context.getString(R.string.git_toast_refresh_failed, e.message)) }
            }
        }
    }

    /**
     * 轻量重查 GitHub token 状态：配完密钥从凭证页返回时立即反映，避免 issue tab 仍误报「需要 token」。
     * [hasGitHubToken] 此前只在 [refresh] 里计算一次，而 refresh 仅在 init/手动刷新触发；
     * 用户切去凭证页配完 token 用返回键回到 Git 页时，ViewModel 实例被保留、init 不重跑，
     * state.hasGitHubToken 仍是进入时的 false。这里只重查 token 并更新状态（不重跑 git 快照），
     * 侵入最小；若 token 从无到有（刚配好密钥）且当前为 GitHub 仓库，顺带补拉 issue 列表。
     */
    internal fun GitViewModel.refreshGitHubTokenState() {
        viewModelScope.launch {
            val hasToken = issuesRepository.hasGitHubToken()
            val wasWithoutToken = !_state.value.hasGitHubToken
            _state.update { it.copy(hasGitHubToken = hasToken) }
            if (hasToken && wasWithoutToken) {
                loadIssues()
                loadPulls()
            }
        }
    }

    /** 详情页重试/刷新入口：重新拉取当前 PR 的详情、CI 与评论。 */
    internal fun GitViewModel.refreshPullRequestDetail() {
        val number = _state.value.pullDetailNumber ?: return
        openPullRequestDetail(number)
    }

    /** 懒加载仓库贡献者（受理人候选）。 */
    internal fun GitViewModel.loadContributors() {
        if (_state.value.contributors.isNotEmpty()) return
        viewModelScope.launch {
            val list = runCatching { issuesRepository.getContributors().getOrThrow() }.getOrDefault(emptyList())
            _state.update { it.copy(contributors = list) }
        }
    }
