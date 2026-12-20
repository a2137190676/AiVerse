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

/**
 * Git 页的 UI 状态与操作。
 *
 * 进入页面即 [refresh] 并发拉取 status/graph/remote，随后异步拉取全量分支/标签；每个写操作
 * （暂存/提交/拉取/推送）执行后自动刷新并通过 [GitUiState.toast] 反馈。[GitUiState.busy]
 * 守卫防止并发写操作相互踩踏。
 */
internal fun GitGraph.toGitCommits() =
    commits.map { GitCommit(it.hash, it.shortHash, it.author, it.date, it.message, coAuthors = it.coAuthors) }

@HiltViewModel
class GitViewModel @Inject constructor(
    internal val repository: GitRepository,
    internal val issuesRepository: GitHubIssuesRepository,
    internal val pullRequestsRepository: GitHubPullRequestsRepository,
    @param:ApplicationContext internal val context: Context,
    internal val themeSettings: ThemeSettingsRepository,
    internal val agentWorkflow: AgentWorkflow
) : ViewModel() {

    internal companion object {
        const val TAG = "GitViewModel"
        /** diff 行数上限：超过则跳过 LCS，避免移动端 O(n·m) 内存压力。与 FileTools 对齐。 */
        const val MAX_DIFF_LINES = 2000
        /** 单行长度上限：超长单行（如压缩的 JSON）渲染会撑爆 Compose Constraints，直接降级提示。 */
        const val MAX_DIFF_LINE_LENGTH = 2000
        /** diff 两侧内容的来源标记，只进 [DiffData.oldRef]/[DiffData.newRef] 供排查，不展示给用户。 */
        const val REF_WORKTREE = "worktree"
        const val REF_INDEX = "index"
        const val REF_EMPTY = "empty"
        /** 列表页只为前 N 条 PR 拉 CI 状态，避免一次刷新打满 GitHub API 配额。 */
        const val PR_CHECKS_ON_LIST = 20
        const val PR_CHECKS_CONCURRENCY = 4
        /** 详情页 CI 轮询间隔：有检查仍进行中时按此周期复查，避免 job 结束后界面停在「进行中」。 */
        const val PR_CHECKS_POLL_INTERVAL_MS = 12_000L
        /** 详情页 CI 轮询最大次数：超过即停，防止长期 pending 的 job 无限轮询打满配额。 */
        const val PR_CHECKS_POLL_MAX_ATTEMPTS = 6
    }


    data class GitUiState(
        val loading: Boolean = true,
        val notARepo: Boolean = false,
        val status: GitStatus? = null,
        val branches: List<GitBranch> = emptyList(),
        val commits: List<GitCommit> = emptyList(),
        /** 拓扑图视图：提交（含父哈希）+ 引用 + 泳道布局，供 LogTab 绘制彩色分支连线。 */
        val graph: GitGraph = GitGraph.EMPTY,
        val tags: List<GitTag> = emptyList(),
        val tab: GitTab = GitTab.STATUS,
        val busy: Boolean = false,
        val toast: String? = null,
        /** 是否已配置远程仓库，控制拉取/推送按钮可用性。 */
        val hasRemote: Boolean = false,
        /** 是否已配置全局署名 user.name（git config --global），控制提交按钮可用性；无署名提交会成为失败提交。 */
        val hasIdentity: Boolean = false,
        /** 工作区里发现的 git 仓库路径列表（根 + 一层子目录）。 */
        val repos: List<String> = emptyList(),
        /** 当前选中的 git 仓库路径；null 表示未选中（工作区根 + 子目录都非仓库）。 */
        val currentRepo: String? = null,
        /** 工作区根的一层直接子目录（仓库选择弹窗展示扫描范围）。 */
        val subdirs: List<String> = emptyList(),
        /** 当前工作区根路径（仓库选择弹窗的基准目录）。 */
        val workspaceRoot: String = "",
        /** 是否显示仓库选择弹窗。 */
        val repoPickerVisible: Boolean = false,
        /** 当前在详情弹层中查看的提交 hash；null 表示未打开。 */
        val commitDetailHash: String? = null,
        /** 已懒加载的提交文件清单，按 hash 缓存。 */
        val commitFiles: Map<String, List<GitFileChange>> = emptyMap(),
        /** 正在加载文件清单的提交 hash。 */
        val loadingCommit: String? = null,
        /** 正在分页加载更旧的提交（滚动到底触发）。不置 busy，避免阻塞写操作。 */
        val graphLoadingMore: Boolean = false,
        /** 全量分支/标签是否已加载（进入页面即后台拉取，不阻塞首屏；切 BRANCHES tab 时未完成则继续等）。 */
        val branchesLoaded: Boolean = false,
        /** 正在加载全量分支/标签。 */
        val branchesLoading: Boolean = false,
        /** 储藏列表。 */
        val stashes: List<GitStash> = emptyList(),
        /** 正在加载储藏列表。 */
        val stashesLoading: Boolean = false,
        /** 正在切换分支。 */
        val checkoutLoading: String? = null,
        /** 已展开的未跟踪目录 → 其下未跟踪文件清单。git status 把新目录折叠成一行，展开时按需查询。 */
        val untrackedDirFiles: Map<String, List<String>> = emptyMap(),
        /** 正在展开的未跟踪目录路径。 */
        val untrackedDirLoading: String? = null,
        /** 正在生成提交信息。 */
        val generatingCommitMessage: Boolean = false,
        /** 是否显示 diff 全屏页；进入即置 true，diffData 为 null 时页内显示加载中。 */
        val diffVisible: Boolean = false,
        /** 正在查看 diff 的文件路径；加载中（diffData 为 null）时供顶栏显示文件名。 */
        val diffPath: String? = null,
        /** diff 视图数据；非 null 时 diff 页渲染内容。 */
        val diffData: DiffData? = null,
        /** GitHub issue 列表。 */
        val issues: List<GitHubIssue> = emptyList(),
        /** 是否正在加载 issue 列表。 */
        val issuesLoading: Boolean = false,
        /** issue 列表是否已加载（成功或失败都置 true，控制懒加载只触发一次）。 */
        val issuesLoaded: Boolean = false,
        /** 当前 issue 过滤："open"/"closed"。 */
        val issuesFilter: String = "open",
        /** issue 列表加载失败的错误信息。 */
        val issuesError: String? = null,
        /** 当前仓库 remote URL（用于识别 GitHub 与懒加载触发）。 */
        val remoteUrl: String = "",
        /** 当前 remote 是否为 GitHub（PR 的 CI 检查只有 GitHub 有，Gitee / GitCode 隐藏）。 */
        val isGitHub: Boolean = false,
        /** 当前 remote 是否属于受支持的 PR 平台（GitHub / Gitee / GitCode）。 */
        val isPullPlatform: Boolean = false,
        /** 当前 remote 是否属于受支持的 issue 平台（GitHub / Gitee / GitCode）。 */
        val isIssuePlatform: Boolean = false,
        /** 是否已配置当前平台（GitHub / Gitee / GitCode）的访问令牌。 */
        val hasGitHubToken: Boolean = false,
        /** 正在查看详情的 issue 编号；null 表示未打开详情。 */
        val issueDetailNumber: String? = null,
        /** 正在查看的 issue 详情。 */
        val issueDetail: GitHubIssue? = null,
        /** 是否正在加载 issue 详情。 */
        val issueDetailLoading: Boolean = false,
        /** 详情页的评论列表。 */
        val issueComments: List<GitHubComment> = emptyList(),
        /** 是否正在加载评论列表。 */
        val issueCommentsLoading: Boolean = false,
        /** 仓库贡献者 login 列表（受理人候选）。 */
        val contributors: List<String> = emptyList(),
        /** 详情页是否正在执行写操作（关闭/重开/评论/标签/受理人/锁定）。 */
        val issueActionBusy: Boolean = false,
        /** 详情页写操作失败提示。 */
        val issueActionError: String? = null,
        /** issue 列表排序方式。 */
        val issuesSort: String = "newest",
        /** 是否处于多选模式。 */
        val issueSelectionMode: Boolean = false,
        /** 已选中的 issue 编号集合。 */
        val selectedIssueNumbers: Set<String> = emptySet(),
        /** 是否正在执行批量操作。 */
        val issueBulkBusy: Boolean = false,
        /** GitHub Pull Request 列表。 */
        val pulls: List<GitHubPullRequest> = emptyList(),
        /** 是否正在加载 PR 列表。 */
        val pullsLoading: Boolean = false,
        /** PR 列表是否已加载（成功或失败都置 true，控制懒加载只触发一次）。 */
        val pullsLoaded: Boolean = false,
        /** 当前 PR 过滤：open/closed/all。 */
        val pullsFilter: String = "open",
        /** PR 列表排序方式。 */
        val pullsSort: String = "newest",
        /** PR 列表加载失败的错误信息。 */
        val pullsError: String? = null,
        /** PR 列表的 CI 摘要，key = PR number；只为前若干条拉取。 */
        val pullChecks: Map<Long, GitHubCheckSummary> = emptyMap(),
        /** 正在查看详情的 PR 编号；null 表示未打开。 */
        val pullDetailNumber: Long? = null,
        /** 正在查看的 PR 详情。 */
        val pullDetail: GitHubPullRequest? = null,
        /** 是否正在加载 PR 详情。 */
        val pullDetailLoading: Boolean = false,
        /** 详情页的 CI 汇总。 */
        val pullDetailChecks: GitHubCheckSummary? = null,
        /** 是否正在加载详情页 CI。 */
        val pullDetailChecksLoading: Boolean = false,
        /** 详情页的评论列表。 */
        val pullComments: List<GitHubComment> = emptyList(),
        /** 是否正在加载详情页评论。 */
        val pullCommentsLoading: Boolean = false,
        /** 详情页是否正在执行写操作（评论/关闭/合并）。 */
        val pullActionBusy: Boolean = false,
        /** 详情页的提交记录。 */
        val pullCommits: List<GitHubPullRequestCommit> = emptyList(),
        /** 是否正在加载详情页提交记录。 */
        val pullCommitsLoading: Boolean = false,
        /** 详情页的文件变更列表。 */
        val pullFiles: List<GitHubPullRequestFile> = emptyList(),
        /** 是否正在加载详情页文件列表。 */
        val pullFilesLoading: Boolean = false,
        /** 详情页里点开查看的提交 sha；null 表示未打开提交弹层。 */
        val prCommitDetailSha: String? = null,
        /** 已懒加载的 PR 提交文件清单（含 patch 正文），按 sha 缓存。 */
        val prCommitFiles: Map<String, List<GitHubCommitFile>> = emptyMap(),
        /** 正在加载文件清单的提交 sha。 */
        val prCommitFilesLoading: String? = null,
        /** 新建 PR 弹层是否可见。 */
        val createPullVisible: Boolean = false,
        /** 新建 PR 是否正在提交。 */
        val createPullBusy: Boolean = false,
        /** 新建 PR 的失败原因（保留在弹层内展示）。 */
        val createPullError: String? = null
    )

    internal val _state = MutableStateFlow(GitUiState())
    val state: StateFlow<GitUiState> = _state.asStateFlow()

    init { refresh() }

    /** 仓库快照：并发拉取 status/graph/remote（+可选 identity）的结果。不含全量分支/标签——
     * 那些在 [refresh] 成功后异步拉取（[loadBranches]），避免阻塞首屏。
     * graph 的 refs 标注只用本地分支（[repository.localRefsOnly]，亚秒级），远程/标签标注由 [loadBranches] 补全。 */
    internal data class RepoSnapshot(
        val status: GitStatus,
        val graph: GitGraph,
        val hasRemote: Boolean,
        val hasIdentity: Boolean = false,
        val untrackedDirFiles: Map<String, List<String>> = emptyMap(),
        val remoteUrl: String = "",
        val hasGitHubToken: Boolean = false,
        val issuePlatform: IssuePlatform? = null
    ) {
        val isGitHub: Boolean get() = parseGithubRepoUrl(remoteUrl) != null
    }
























    /** 正在进行的 issue 列表加载任务；切换过滤/刷新时取消旧的，避免过期结果覆盖。 */
    internal var issuesLoadJob: Job? = null






    // ── Pull Requests ──

    /** 正在进行的 PR 列表加载任务；切换过滤/刷新时取消旧的，避免过期结果覆盖。 */
    internal var pullsLoadJob: Job? = null
    /** PR 列表 CI 批量加载任务。 */
    internal var pullChecksJob: Job? = null
    /** PR 详情加载任务（详情、CI、评论都由它的子协程执行）。 */
    internal var pullDetailJob: Job? = null
    /** 详情页 CI 轮询任务；页面关闭/切换 PR 时取消，防止泄漏与过期回写。 */
    internal var pullDetailChecksPollJob: Job? = null





































































}
