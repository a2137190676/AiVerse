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

// 从 GitViewModel 拆出的扩展函数：提交、分支、标签、stash 与 diff

    /**
     * 打开某条提交的详情弹层。若文件清单尚未加载则懒加载（不置 [GitViewModel.GitUiState.busy]，
     * 因为这是只读查看，不应阻塞 status/branches 的写操作）。
     */
    internal fun GitViewModel.openCommitDetail(hash: String) {
        val current = _state.value
        if (current.commitDetailHash == hash) return
        _state.update { it.copy(commitDetailHash = hash) }
        if (hash in current.commitFiles) return
        _state.update { it.copy(loadingCommit = hash) }
        viewModelScope.launch {
            val files = try {
                repository.commitFiles(hash)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载提交文件失败: $hash", e)
                emptyList()
            }
            _state.update {
                it.copy(commitFiles = it.commitFiles + (hash to files), loadingCommit = null)
            }
        }
    }

    internal fun GitViewModel.closeCommitDetail() = _state.update { it.copy(commitDetailHash = null) }

    /**
     * 分页加载更旧的提交。UI 滚到底时调用：取已加载提交作为锚点，[repository.graphAppend] 用
     * `--skip` 取下一页并整体重算泳道布局，返回完整图直接替换 state.graph。不置 busy，避免阻塞写操作。
     * 守卫：正在加载或无更多时直接返回。失败 toast 提示且保留 hasMore 允许重试。
     */
    internal fun GitViewModel.loadMoreCommits() {
        val current = _state.value
        if (current.graphLoadingMore || !current.graph.hasMore) return
        _state.update { it.copy(graphLoadingMore = true) }
        viewModelScope.launch {
            try {
                val graph = repository.graphAppend(current.graph.commits, current.graph.refs)
                val commits = graph.toGitCommits()
                _state.update { it.copy(graph = graph, commits = commits, graphLoadingMore = false) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载更多提交失败", e)
                _state.update { it.copy(graphLoadingMore = false, toast = context.getString(R.string.git_toast_load_more_failed, e.message)) }
            }
        }
    }

    /**
     * 切换到指定分支或标签。成功后刷新全量状态。
     */
    internal fun GitViewModel.checkoutBranch(ref: String, isRemote: Boolean = false) {
        if (_state.value.busy || _state.value.checkoutLoading != null) return
        _state.update { it.copy(checkoutLoading = ref, toast = null) }
        viewModelScope.launch {
            val msg = try {
                repository.checkout(ref, isRemote)
                context.getString(R.string.git_toast_checkout_success, ref)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "切换分支失败", e)
                val reason = (e as? GitCommandFailureException)?.output ?: e.message
                context.getString(R.string.git_toast_checkout_failed, GitErrorMessage.friendly(context, reason ?: "", onExternalStorage = onExternalStorage()))
            }
            try {
                if (repository.isRepo()) {
                    val snap = loadSnapshot(includeIdentity = false)
                    val commits = snap.graph.toGitCommits()
                    _state.update { it.copy(checkoutLoading = null, status = snap.status, commits = commits, graph = snap.graph, hasRemote = snap.hasRemote, notARepo = false, toast = msg) }
                    // 切换分支后分支列表可能变化，若已加载过则刷新。
                    refreshBranchesIfLoaded()
                } else {
                    _state.update { it.copy(checkoutLoading = null, notARepo = true, toast = msg) }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _state.update { it.copy(checkoutLoading = null, toast = context.getString(R.string.git_toast_action_refresh_failed, msg)) }
            }
        }
    }

    /**
     * 创建新分支。name 为新分支名；startPoint 为基准分支（null/空 → 从当前 HEAD）；
     * checkout=true 则创建并切换。复用 runAction：置 busy → 跑命令 → 刷新 → toast。
     */
    internal fun GitViewModel.createBranch(name: String, startPoint: String?, checkout: Boolean) {
        if (name.isBlank()) return
        runAction(R.string.git_action_create_branch, { repository.createBranch(name, startPoint, checkout) })
    }

    /**
     * 安全删除本地分支（git branch -d）。未合并或为当前分支时 git 报错，经 runAction toast 透出。
     */
    internal fun GitViewModel.deleteBranch(name: String) {
        if (name.isBlank()) return
        runAction(R.string.git_action_delete_branch, { repository.deleteBranch(name) })
    }

    /**
     * 删除远程分支（git push --delete）。会改远端，失败经 runAction toast 透出。
     */
    internal fun GitViewModel.deleteRemoteBranch(ref: String) {
        if (ref.isBlank()) return
        runAction(R.string.git_action_delete_remote_branch, { repository.deleteRemoteBranch(ref) })
    }

    /**
     * 重命名本地分支（git branch -m）。当前分支也可重命名。失败经 runAction toast 透出。
     */
    internal fun GitViewModel.renameBranch(oldName: String, newName: String) {
        if (oldName.isBlank() || newName.isBlank()) return
        runAction(R.string.git_action_rename_branch, { repository.renameBranch(oldName, newName) })
    }

    /**
     * 创建轻量标签（git tag <name>），指向当前 HEAD 或指定提交。失败经 runAction toast 透出。
     */
    internal fun GitViewModel.createTag(name: String, commitHash: String? = null) {
        if (name.isBlank()) return
        runAction(R.string.git_action_create_tag, { repository.createTag(name, commitHash) })
    }

    /**
     * 重置当前分支到指定提交。
     */
    internal fun GitViewModel.resetToCommit(commitHash: String, mode: String = "mixed") {
        if (commitHash.isBlank()) return
        runAction(R.string.git_reset_to_commit, { repository.resetToCommit(commitHash, mode) })
    }

    /**
     * 删除本地标签（git tag -d）。失败经 runAction toast 透出。
     */
    internal fun GitViewModel.deleteTag(name: String) {
        if (name.isBlank()) return
        runAction(R.string.git_action_delete_tag, { repository.deleteTag(name) })
    }

    /**
     * 合并分支到当前分支。
     */
    internal fun GitViewModel.mergeBranch(branch: String, noFf: Boolean = false) {
        if (branch.isBlank()) return
        runAction(R.string.git_action_merge, { repository.mergeBranch(branch, noFf) })
    }

    /**
     * 中止当前进行中的合并。
     */
    internal fun GitViewModel.abortMerge() {
        runAction(R.string.git_action_abort_merge, { repository.abortMerge() })
    }

    /**
     * 加载储藏列表。
     */
    internal fun GitViewModel.loadStashes() {
        viewModelScope.launch {
            _state.update { it.copy(stashesLoading = true) }
            val list = runCatching { repository.stashList() }.getOrDefault(emptyList())
            _state.update { it.copy(stashes = list, stashesLoading = false) }
        }
    }

    /**
     * 储藏工作区改动。
     */
    internal fun GitViewModel.stashSave(message: String? = null, includeUntracked: Boolean = false) {
        runAction(R.string.git_action_stash, { repository.stashSave(message, includeUntracked) }) {
            loadStashes()
        }
    }

    /**
     * 弹出指定储藏（应用并删除）。
     */
    internal fun GitViewModel.stashPop(index: String = "stash@{0}") {
        runAction(R.string.git_stash_pop, { repository.stashPop(index) }) {
            loadStashes()
        }
    }

    /**
     * 应用指定储藏（保留记录）。
     */
    internal fun GitViewModel.stashApply(index: String = "stash@{0}") {
        runAction(R.string.git_stash_apply, { repository.stashApply(index) }) {
            loadStashes()
        }
    }

    /**
     * 丢弃指定储藏。
     */
    internal fun GitViewModel.stashDrop(index: String) {
        runAction(R.string.git_stash_drop, { repository.stashDrop(index) }) {
            loadStashes()
        }
    }

    /**
     * 清空全部储藏记录。
     */
    internal fun GitViewModel.stashClear() {
        runAction(R.string.git_stash_clear, { repository.stashClear() }) {
            loadStashes()
        }
    }

    /**
     * 退出 diff 视图，清空 diff 状态。
     */
    internal fun GitViewModel.clearDiff() = _state.update { it.copy(diffVisible = false, diffPath = null, diffData = null) }

    /**
     * 加载某次提交中某文件的差异（改动前 vs 改动后）。
 * hash 为提交 hash，path 为文件路径。后台线程算 diff + 高亮，完成后填 diffData。
 */
    internal fun GitViewModel.loadCommitFileDiff(hash: String, path: String) {
        openDiff(path)
        viewModelScope.launch {
            val data = runCatching { computeDiff(path, "${hash}^", hash, repository::showFileContent) }
                .getOrElse { e ->
                    FileLogger.e(GitViewModel.TAG, "加载提交文件 diff 失败: $path", e)
                    null
                }
            finishDiff(data)
        }
    }

    /**
     * 加载 PR 中某文件的差异（base 为旧、head 为新）。
 * baseSha/headSha 取自 PR 的 base.sha / head.sha，path 为文件路径。
 * 用 GitHub contents API 按 SHA 取两侧文本（404 返空串按全增/全删，超大抛 GitOutputTooLargeException 走降级），
 * 走与工作区/提交 diff 相同的 loadDiff 状态机（成功填 diffData，失败关页 toast）。
 */
    internal fun GitViewModel.loadPullRequestFileDiff(headSha: String, baseSha: String, path: String) {
        loadDiff(path, baseSha, headSha) { sha, p ->
            pullRequestsRepository.fetchFileContentAt(sha, p).getOrThrow()
        }
    }

    /**
     * 加载工作区某文件的未暂存差异（HEAD vs 工作区当前内容）。
 * path 为文件路径。用 showFileContent("HEAD", path) 取版本库快照，用 worktreeFileContent(path) 取工作区当前内容。
 */
    internal fun GitViewModel.loadWorktreeDiff(path: String) {
        loadDiff(path, "HEAD", GitViewModel.REF_WORKTREE) { ref, p ->
            if (ref == GitViewModel.REF_WORKTREE) repository.worktreeFileContent(p)
            else repository.showFileContent(ref, p)
        }
    }

    /** 加载某文件的暂存区差异（HEAD vs index）。 */
    internal fun GitViewModel.loadStagedDiff(path: String) {
        loadDiff(path, "HEAD", GitViewModel.REF_INDEX) { ref, p ->
            if (ref == GitViewModel.REF_INDEX) repository.indexFileContent(p)
            else repository.showFileContent(ref, p)
        }
    }

    /**
     * 加载未跟踪文件的差异：版本库里没有任何版本，旧侧恒为空，整个文件按全新增呈现。
     */
    internal fun GitViewModel.loadUntrackedDiff(path: String) {
        loadDiff(path, GitViewModel.REF_EMPTY, GitViewModel.REF_WORKTREE) { ref, p ->
            if (ref == GitViewModel.REF_WORKTREE) repository.worktreeFileContent(p) else ""
        }
    }

    internal fun GitViewModel.loadDiff(
        path: String,
        oldRef: String,
        newRef: String,
        contentProvider: suspend (String, String) -> String
    ) {
        openDiff(path)
        viewModelScope.launch {
            val data = runCatching {
                computeDiff(path, oldRef, newRef, contentProvider)
            }.getOrElse { e ->
                FileLogger.e(GitViewModel.TAG, "加载 diff 失败: $path", e)
                null
            }
            finishDiff(data)
        }
    }

    /** 进入 diff 全屏页（页内加载中），已有 diff 页打开时忽略。 */
    internal fun GitViewModel.openDiff(path: String) {
        if (_state.value.diffVisible) return
        _state.update { it.copy(diffVisible = true, diffPath = path, diffData = null) }
    }

    /** diff 计算完成：成功填数据，失败关闭 diff 页并 toast。 */
    internal fun GitViewModel.finishDiff(data: DiffData?) {
        if (data == null) {
            _state.update { it.copy(diffVisible = false, diffData = null, toast = context.getString(R.string.git_toast_diff_failed)) }
        } else {
            _state.update { it.copy(diffData = data) }
        }
    }

    /**
     * 取旧/新两份文件内容，用 [LineDiff] 算行级差异，对每行做语法高亮，组装成 [DiffData]。
 * 二进制文件（含 NUL 字节）或超大文件（任一侧超 [GitViewModel.MAX_DIFF_LINES]）降级处理。
 * [contentProvider] 负责按 ref 取文件内容，供提交 diff 和工作区 diff 复用。
 */
    internal suspend fun GitViewModel.computeDiff(
        path: String,
        oldRef: String,
        newRef: String,
        contentProvider: suspend (String, String) -> String
    ): DiffData = withContext(Dispatchers.Default) {
        val oldContent: String
        val newContent: String
        try {
            oldContent = contentProvider(oldRef, path)
            newContent = contentProvider(newRef, path)
        } catch (e: GitOutputTooLargeException) {
            FileLogger.i(GitViewModel.TAG, "文件过大，跳过 diff 内容: $path")
            return@withContext DiffData(path, oldRef, newRef, emptyList(), 0, 0, isLarge = true)
        }

        // 二进制检测：git show 对二进制文件返回乱码，直接看是否含 NUL。
        if (oldContent.contains('\u0000') || newContent.contains('\u0000')) {
            return@withContext DiffData(path, oldRef, newRef, emptyList(), 0, 0, isBinary = true)
        }

        val oldLines = oldContent.split('\n')
        val newLines = newContent.split('\n')
        if (maxOf(oldLines.size, newLines.size) > GitViewModel.MAX_DIFF_LINES ||
            oldLines.any { it.length > GitViewModel.MAX_DIFF_LINE_LENGTH } ||
            newLines.any { it.length > GitViewModel.MAX_DIFF_LINE_LENGTH }
        ) {
            return@withContext DiffData(path, oldRef, newRef, emptyList(), 0, 0, isLarge = true)
        }

        val diffLines = LineDiff.diff(oldContent, newContent)
        val language = inferSyntaxLanguage(path)

        // 对旧/新文件整体各跑一次高亮，拿到全文的 token 区间；渲染时按行偏移截取对应 SpanStyle。
        // 语法主题跟随当前 UI 主题，避免深色模式下 light 主题的 token 色（如 = 和 {}）看不清。
        // 两侧并行算（高亮是 diff 耗时主体），整体已在 Default 线程池，不碰主线程。
        val darkMode = currentDarkMode()
        val (oldHighlighted, newHighlighted) = coroutineScope {
            val old = async { highlightCode(oldContent, language, darkMode) }
            val new = async { highlightCode(newContent, language, darkMode) }
            old.await() to new.await()
        }

        // 构建行号 + 高亮截取。oldLineOffsets/newLineOffsets 为每行在全文中的起始偏移。
        val oldOffsets = lineOffsets(oldContent)
        val newOffsets = lineOffsets(newContent)

        var oldNum = 0
        var newNum = 0
        val rows = diffLines.map { line ->
            val (oldN, newN) = when (line.type) {
                LineDiff.LineType.CONTEXT -> { oldNum++; newNum++; oldNum to newNum }
                LineDiff.LineType.REMOVE -> { oldNum++; oldNum to null }
                LineDiff.LineType.ADD -> { newNum++; null to newNum }
            }
            // 截取该行在高亮全文中的 SpanStyle。行索引 = 行号 - 1（0-based）。
            val highlighted = when (line.type) {
                LineDiff.LineType.REMOVE -> sliceLineHighlight(oldHighlighted, oldOffsets, oldN?.let { it - 1 })
                LineDiff.LineType.ADD -> sliceLineHighlight(newHighlighted, newOffsets, newN?.let { it - 1 })
                LineDiff.LineType.CONTEXT -> sliceLineHighlight(oldHighlighted, oldOffsets, oldN?.let { it - 1 })
            }
            DiffRow(line.type, line.text, highlighted, oldN, newN)
        }

        val added = rows.count { it.type == LineDiff.LineType.ADD }
        val removed = rows.count { it.type == LineDiff.LineType.REMOVE }
        return@withContext DiffData(path, oldRef, newRef, rows, added, removed)
    }

    /**
     * 纯函数：把 GitHub patch 正文直接组装成 [DiffData]，供 PR 提交弹层点文件看逐行 diff。
     * 与 [computeDiff] 的区别：不需要取两侧文件内容跑 LCS，patch 里已含行级差异与行号。
     * patch 为 null/blank（二进制或 diff 过大 GitHub 不返回）时降级为「文件过大」提示页。
     * 不做语法高亮（[DiffRow.highlighted] 置 null，DiffViewer 降级纯文本渲染）。
     * 只做数据转换、不碰 openDiff/finishDiff 状态机，返回值交由 UI 覆盖层渲染。
     */
    internal fun GitViewModel.computeDiffFromPatch(filePath: String, patch: String?): DiffData {
        if (patch.isNullOrBlank()) {
            return DiffData(filePath, "", "", emptyList(), 0, 0, isLarge = true)
        }
        val rows = PatchDiffParser.parsePatch(patch).map {
            DiffRow(it.type, it.text, null, it.oldLineNum, it.newLineNum)
        }
        val added = rows.count { it.type == LineDiff.LineType.ADD }
        val removed = rows.count { it.type == LineDiff.LineType.REMOVE }
        return DiffData(filePath, "", "", rows, added, removed)
    }

    /**
     * 当前实际深色模式：AUTO 跟随系统，与 MainActivity 里 AIEditorTheme 的 darkTheme 判定保持一致。
     */
    internal suspend fun GitViewModel.currentDarkMode(): Boolean {
        val themeMode = themeSettings.themeModeFlow.first()
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        return when (themeMode) {
            AppThemeMode.AUTO -> systemDark
            AppThemeMode.DARK -> true
            AppThemeMode.LIGHT -> false
        }
    }

    /**
     * 从全文高亮 AnnotatedString 中截取某行的 SpanStyle，返回只含该行文本+样式的新 AnnotatedString。
 * lineIndex 超出范围或高亮为 null 时返回 null（降级纯文本）。
 */
    internal fun GitViewModel.sliceLineHighlight(
        highlighted: androidx.compose.ui.text.AnnotatedString?,
        offsets: IntArray,
        lineIndex: Int?
    ): androidx.compose.ui.text.AnnotatedString? {
        if (highlighted == null || lineIndex == null || lineIndex < 0 || lineIndex >= offsets.size) return null
        val start = offsets[lineIndex]
        val end = if (lineIndex + 1 < offsets.size) offsets[lineIndex + 1] - 1 else highlighted.length
        if (start >= highlighted.length || end <= start) return null
        return highlighted.subSequence(start, end)
    }

    /** 计算每行在全文中的起始偏移（含末行后的虚拟偏移 = 全文长度）。 */
    internal fun GitViewModel.lineOffsets(text: String): IntArray {
        val lines = text.split('\n')
        val offsets = IntArray(lines.size + 1)
        var pos = 0
        for (i in lines.indices) {
            offsets[i] = pos
            pos += lines[i].length + 1 // +1 为换行符
        }
        offsets[lines.size] = pos
        return offsets
    }
