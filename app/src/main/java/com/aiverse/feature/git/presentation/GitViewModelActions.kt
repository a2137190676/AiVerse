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

// 从 GitViewModel 拆出的扩展函数：Git 操作执行

    /** 当前工作区是否位于宿主外部存储；该文件系统与 git 写对象不兼容，错误提示需引导迁移。 */
    internal fun GitViewModel.onExternalStorage(): Boolean =
        repository.workspaceRoot().startsWith("/storage/emulated/")

    /** 执行一个写操作：置 busy → 跑命令 → 刷新 → 反馈。操作间互斥。 */
    internal fun GitViewModel.runAction(
        @StringRes nameRes: Int,
        action: suspend () -> String,
        onComplete: (suspend () -> Unit)? = null
    ) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, toast = null) }
        viewModelScope.launch {
            val name = context.getString(nameRes)
            val msg = try {
                action()
                context.getString(R.string.git_toast_action_success, name)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "${name}失败", e)
                val reason = (e as? GitCommandFailureException)?.output ?: e.message
                context.getString(R.string.git_toast_action_failed, name, GitErrorMessage.friendly(context, reason ?: "", onExternalStorage = onExternalStorage()))
            }
            // 刷新以反映新状态；失败也刷新，让 UI 与仓库一致。
            try {
                if (repository.isRepo()) {
                    val snap = loadSnapshot(includeIdentity = false)
                    val commits = snap.graph.toGitCommits()
                    _state.update { it.copy(busy = false, status = snap.status, commits = commits, graph = snap.graph, hasRemote = snap.hasRemote, untrackedDirFiles = snap.untrackedDirFiles, notARepo = false, toast = msg) }
                    refreshBranchesIfLoaded()
                    onComplete?.invoke()
                } else {
                    _state.update { it.copy(busy = false, notARepo = true, toast = msg) }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _state.update { it.copy(busy = false, toast = context.getString(R.string.git_toast_action_refresh_failed, msg)) }
            }
        }
    }

    internal fun GitViewModel.stage(path: String) = runAction(R.string.git_stage, { repository.stage(path) })

    internal fun GitViewModel.unstage(path: String) = runAction(R.string.git_unstage, { repository.unstage(path) })

    internal fun GitViewModel.stageAll() = runAction(R.string.git_action_stage_all, { repository.stageAll() })

    internal fun GitViewModel.unstageAll() = runAction(R.string.git_action_unstage_all, { repository.unstageAll() })

    /**
     * 回退单个文件的改动。[staged] 为 true 时连已暂存内容一起还原到上次提交，否则只回退未暂存改动
     * （被删除的文件由此取回）。改动未提交过，回退后无法再找回，故 UI 侧须先二次确认。
     */
    internal fun GitViewModel.revertFile(path: String, staged: Boolean) =
        runAction(R.string.git_action_revert, {
            if (staged) repository.revertToHead(path) else repository.revertWorktree(path)
        })

    /** 回退全部未暂存改动，已暂存内容保持不动。 */
    internal fun GitViewModel.revertAllUnstaged() = runAction(R.string.git_action_revert_all, { repository.revertAllWorktree() })

    /** 删除未跟踪的文件或目录。这些文件从未提交过，删除后 git 无法恢复。 */
    internal fun GitViewModel.deleteUntracked(path: String) =
        runAction(R.string.git_action_delete_file, { repository.deleteUntracked(path) })

    /**
     * 展开/收起一个折叠的未跟踪目录（`git status` 把新目录显示成 `dir/` 一行）。展开时按需查询目录下
     * 未跟踪文件，使其可单独查看差异或删除。不置 busy——只读查询不该阻塞写操作。
     */
    internal fun GitViewModel.toggleUntrackedDir(dir: String) {
        if (dir in _state.value.untrackedDirFiles) {
            _state.update { it.copy(untrackedDirFiles = it.untrackedDirFiles - dir) }
            return
        }
        if (_state.value.untrackedDirLoading != null) return
        _state.update { it.copy(untrackedDirLoading = dir) }
        viewModelScope.launch {
            val files = try {
                repository.untrackedFilesIn(dir)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "加载未跟踪目录失败: $dir", e)
                emptyList()
            }
            _state.update {
                it.copy(untrackedDirFiles = it.untrackedDirFiles + (dir to files), untrackedDirLoading = null)
            }
        }
    }

    internal fun GitViewModel.commit(message: String, amend: Boolean = false) =
        runAction(R.string.git_action_commit, { repository.commit(message, amend) })

    /**
     * 调用 AI 根据暂存差异生成提交信息。
     */
    internal fun GitViewModel.generateCommitMessage(onResult: (String) -> Unit) {
        if (_state.value.generatingCommitMessage) return
        _state.update { it.copy(generatingCommitMessage = true) }
        viewModelScope.launch {
            try {
                val diff = repository.diffForCommitMessage()
                if (diff.isBlank()) {
                    _state.update { it.copy(generatingCommitMessage = false, toast = context.getString(R.string.git_toast_no_diff_for_commit)) }
                    return@launch
                }
                val message = agentWorkflow.generateCommitMessage(diff)
                _state.update { it.copy(generatingCommitMessage = false) }
                if (!message.isNullOrBlank()) {
                    onResult(message)
                } else {
                    _state.update { it.copy(toast = context.getString(R.string.git_toast_generate_commit_failed)) }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "生成提交信息异常", e)
                _state.update { it.copy(generatingCommitMessage = false, toast = context.getString(R.string.git_toast_generate_commit_failed)) }
            }
        }
    }

    /** 在当前工作区执行 `git init` 初始化仓库；成功后 runAction 末尾自动刷新（notARepo 翻 false）。 */
    internal fun GitViewModel.initRepo() = runAction(R.string.git_action_init, { repository.initRepo() })

    /** 显示仓库选择弹窗（列出工作区发现的 git 仓库）。 */
    internal fun GitViewModel.showRepoPicker() = _state.update { it.copy(repoPickerVisible = true) }

    /** 关闭仓库选择弹窗。 */
    internal fun GitViewModel.hideRepoPicker() = _state.update { it.copy(repoPickerVisible = false) }

    /**
     * 切换到指定路径的 git 仓库（手动指定或从发现列表选择）。
     * 先校验目标路径是 git 仓库，通过后设置当前仓库路径并刷新。
     */
    internal fun GitViewModel.switchRepo(path: String) {
        if (_state.value.busy) return
        _state.update { it.copy(repoPickerVisible = false) }
        viewModelScope.launch {
            try {
                if (!repository.isGitRepo(path)) {
                    _state.update { it.copy(toast = context.getString(R.string.git_toast_not_repo)) }
                    return@launch
                }
                repository.setRepoPath(path)
                refresh()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                FileLogger.e(GitViewModel.TAG, "切换仓库失败", e)
                _state.update { it.copy(toast = context.getString(R.string.git_toast_switch_repo_failed, e.message)) }
            }
        }
    }

    /** 在当前工作区克隆远程仓库；成功后 runAction 末尾自动刷新进仓库态。 */
    internal fun GitViewModel.cloneRepo(url: String) = runAction(R.string.git_action_clone, { repository.cloneRepo(url) })

    internal fun GitViewModel.pull() {
        if (!_state.value.hasRemote) {
            _state.update { it.copy(toast = context.getString(R.string.git_toast_no_remote_pull)) }
            return
        }
        runAction(R.string.git_pull, { repository.pull() })
    }

    /** 仅抓取远端刷新 ahead/behind 与分支列表，不合并、不改工作区（#479）。 */
    internal fun GitViewModel.fetch() {
        if (!_state.value.hasRemote) {
            _state.update { it.copy(toast = context.getString(R.string.git_toast_no_remote_pull)) }
            return
        }
        runAction(R.string.git_fetch, { repository.fetch() })
    }

    internal fun GitViewModel.push(onPromptRenameMaster: () -> Unit = {}) {
        if (!_state.value.hasRemote) {
            _state.update { it.copy(toast = context.getString(R.string.git_toast_no_remote_push)) }
            return
        }
        viewModelScope.launch {
            if (repository.isFirstPushOfMaster()) {
                onPromptRenameMaster()
            } else {
                runAction(R.string.git_push, { repository.push() })
            }
        }
    }

    /** 用户在首次推送 master 时选择重命名为 main 并推送。 */
    internal fun GitViewModel.pushRenameMasterToMain() =
        runAction(R.string.git_push, { repository.renameMasterToMainAndPush() })

    /** 用户在首次推送 master 时选择保留 master 直接推送。 */
    internal fun GitViewModel.pushDirectly() =
        runAction(R.string.git_push, { repository.push() })

    internal fun GitViewModel.consumeToast() = _state.update { it.copy(toast = null) }

    /**
     * 添加规则到 .gitignore。
     */
    internal fun GitViewModel.addToGitignore(pattern: String) {
        if (pattern.isBlank()) return
        runAction(R.string.git_add_to_gitignore, { repository.addToGitignore(pattern) })
    }
