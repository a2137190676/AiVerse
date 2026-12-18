package com.aiverse.feature.git.domain

import com.aiverse.feature.agent.domain.container.CommandEngine
import com.aiverse.feature.agent.domain.container.CommandResult
import com.aiverse.feature.settings.data.repository.ExecutionMode
import com.aiverse.feature.settings.data.repository.ExecutionModeHolder
import com.aiverse.feature.workspace.data.repository.WorkspaceRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 仓库目录解析：工作区根不是仓库、代码放在工作区下的子文件夹里时，
 * 未选中仓库（冷启动）或指针停在旧工作区，git 命令（进而 PR / Issue 工具）要能自动落到子目录仓库。
 */
class GitRepositoryRepoResolutionTest {

    @get:Rule
    val temp = TemporaryFolder()

    /** 按 cwd 回答 git 探测：只有 [repos] 里的目录是仓库，remote 按 [remotes] 返回。 */
    private fun engine(repos: Set<String>, remotes: Map<String, String> = emptyMap()): CommandEngine {
        val mock = mockk<CommandEngine>()
        coEvery { mock.runCommandSyncUnbounded(any(), any(), any()) } answers {
            val cmd = invocation.args[0].toString()
            val cwd = invocation.args[1].toString()
            when {
                cmd.startsWith("git rev-parse --is-inside-work-tree") ->
                    if (cwd in repos) CommandResult("true\n", 0)
                    else CommandResult("fatal: not a git repository (or any of the parent directories): .git\n", 128)
                cmd.contains("config --get remote.origin.url") -> {
                    val url = remotes[cwd]
                    if (url != null) CommandResult("$url\n", 0) else CommandResult("", 1)
                }
                else -> CommandResult("", 0)
            }
        }
        return mock
    }

    private fun workspaceAt(root: File): WorkspaceRepository = mockk<WorkspaceRepository>().also {
        every { it.currentPath() } returns root.absolutePath
    }

    @Test
    fun getRepoUrl_rootNotRepo_autoResolvesRepoInSubdirectory() = runTest {
        val root = temp.root
        val repoDir = File(root, "AiVerse").apply { mkdirs() }
        val repo = GitRepository(
            engine(repos = setOf(repoDir.absolutePath), remotes = mapOf(repoDir.absolutePath to "https://github.com/yhdmgf/AiVerse.git")),
            workspaceAt(root),
            ExecutionModeHolder()
        )

        assertEquals("https://github.com/yhdmgf/AiVerse.git", repo.getRepoUrl())
        assertEquals(repoDir.absolutePath, repo.currentRepoPath)
        assertEquals(repoDir.absolutePath, repo.resolveWorkDir())
    }

    @Test
    fun resolveWorkDir_workspaceRootIsRepo_usesRoot() = runTest {
        val root = temp.root
        File(root, "notes").mkdirs()
        val repo = GitRepository(
            engine(repos = setOf(root.absolutePath), remotes = mapOf(root.absolutePath to "https://github.com/yhdmgf/AiVerse.git")),
            workspaceAt(root),
            ExecutionModeHolder()
        )

        assertEquals(root.absolutePath, repo.resolveWorkDir())
        assertEquals(root.absolutePath, repo.currentRepoPath)
        assertEquals("https://github.com/yhdmgf/AiVerse.git", repo.getRepoUrl())
    }

    @Test
    fun resolveWorkDir_staleSelectionFromOtherWorkspace_reResolvesCurrentWorkspace() = runTest {
        val root = temp.root
        val repoDir = File(root, "AiVerse").apply { mkdirs() }
        val repo = GitRepository(
            engine(repos = setOf(repoDir.absolutePath)),
            workspaceAt(root),
            ExecutionModeHolder()
        )
        repo.setRepoPath("/other/workspace/OldRepo")

        assertEquals(repoDir.absolutePath, repo.resolveWorkDir())
        assertEquals(repoDir.absolutePath, repo.currentRepoPath)
    }

    @Test
    fun resolveWorkDir_multipleSubdirectoryRepos_prefersExplicitSelection() = runTest {
        val root = temp.root
        val alpha = File(root, "Alpha").apply { mkdirs() }
        val beta = File(root, "Beta").apply { mkdirs() }
        val repo = GitRepository(
            engine(repos = setOf(alpha.absolutePath, beta.absolutePath)),
            workspaceAt(root),
            ExecutionModeHolder()
        )

        // 未选中时按名称取第一个；显式切到另一个后保持选中
        assertEquals(alpha.absolutePath, repo.resolveWorkDir())
        repo.setRepoPath(beta.absolutePath)
        assertEquals(beta.absolutePath, repo.resolveWorkDir())
    }

    @Test
    fun getRepoUrl_noRepoAnywhere_returnsEmptyInsteadOfGitFatalText() = runTest {
        val root = temp.root
        val repo = GitRepository(
            engine(repos = emptySet()),
            workspaceAt(root),
            ExecutionModeHolder()
        )

        assertEquals("", repo.getRepoUrl())
        assertEquals(root.absolutePath, repo.resolveWorkDir())
        assertNull(repo.currentRepoPath)
    }

    @Test
    fun discoverRepos_local_includesSubdirectoryRepo() = runTest {
        val root = temp.root
        val repoDir = File(root, "AiVerse").apply { mkdirs() }
        File(root, "docs").mkdirs()
        val repo = GitRepository(
            engine(repos = setOf(repoDir.absolutePath)),
            workspaceAt(root),
            ExecutionModeHolder()
        )

        assertEquals(listOf(repoDir.absolutePath), repo.discoverRepos())
        assertEquals(
            listOf(repoDir.absolutePath, File(root, "docs").absolutePath),
            repo.listSubdirectories()
        )
    }

    @Test
    fun discoverRepos_remote_listsSubdirectoriesThroughEngine() = runTest {
        val mock = mockk<CommandEngine>()
        coEvery { mock.runCommandSyncUnbounded(any(), any(), any()) } answers {
            val cmd = invocation.args[0].toString()
            val cwd = invocation.args[1].toString()
            when {
                cmd.startsWith("for d in */") -> CommandResult("AiVerse\n", 0)
                cmd.startsWith("git rev-parse --is-inside-work-tree") ->
                    if (cwd == "/home/dev/workspace/AiVerse") CommandResult("true\n", 0)
                    else CommandResult("fatal: not a git repository\n", 128)
                else -> CommandResult("", 0)
            }
        }
        val workspace = mockk<WorkspaceRepository>().also { every { it.currentPath() } returns "/home/dev/workspace" }
        val mode = ExecutionModeHolder().also { it.setMode(ExecutionMode.REMOTE_SSH) }
        val repo = GitRepository(mock, workspace, mode)

        assertEquals(listOf("/home/dev/workspace/AiVerse"), repo.listSubdirectories())
        assertEquals(listOf("/home/dev/workspace/AiVerse"), repo.discoverRepos())
        assertEquals("/home/dev/workspace/AiVerse", repo.resolveWorkDir())
    }
}