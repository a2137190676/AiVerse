package com.aiverse.feature.git.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitModelContractTest {
    @Test fun commitAllAuthorsIncludesPrimaryAndCoAuthors() {
        val c = GitCommit("h", "s", "Alice", "d", "msg", listOf("Bob", "Carol"))
        assertEquals(listOf("Alice", "Bob", "Carol"), c.allAuthors)
        assertEquals(listOf("Alice"), GitCommit("h", "s", "Alice", "d", "msg").allAuthors)
        assertEquals(c, c.copy())
    }

    @Test fun statusHasChangesCoversEveryGroup() {
        val base = GitStatus("main", 0, 0, emptyList(), emptyList(), emptyList())
        assertFalse(base.hasChanges)
        val change = GitFileChange("a", "M", true)
        assertTrue(base.copy(staged = listOf(change)).hasChanges)
        assertTrue(base.copy(unstaged = listOf(change)).hasChanges)
        assertTrue(base.copy(untracked = listOf("u")).hasChanges)
        assertTrue(base.copy(conflicted = listOf(change)).hasChanges)
        assertFalse(base.copy(ahead = 3, behind = 2).hasChanges)
    }

    @Test fun statusDefaultsAreDetachedFalseNotNull() {
        val s = GitStatus("b", 0, 0, emptyList(), emptyList(), emptyList())
        assertTrue(s.conflicted.isEmpty())
        assertFalse(s.isMerging)
        assertNull(s.upstream)
        assertFalse(s.isDetached)
    }

    @Test fun branchAndFileChangeDefaults() {
        val b = GitBranch("main", true, false)
        assertNull(b.upstream)
        assertEquals(0, b.ahead)
        assertEquals(0, b.behind)
        val remote = b.copy(remote = true, upstream = "origin/main", ahead = 2, behind = 1)
        assertEquals("origin/main", remote.upstream)
        assertEquals(2, remote.ahead)
        assertEquals(GitFileChange("p", "??", false), GitFileChange("p", "??", false))
        assertEquals(GitTag("v1", "abc"), GitTag("v1", "abc"))
        assertEquals(GitStash("stash@{0}", "wip", "now"), GitStash("stash@{0}", "wip", "now"))
    }

    @Test fun gitTabsHaveStableOrder() {
        assertEquals(listOf("STATUS", "BRANCHES", "LOG", "ISSUES", "PULLS"), GitTab.entries.map { it.name })
    }

    @Test fun issueModelsDefaults() {
        val label = IssueLabel("bug")
        assertNull(label.color)
        val user = GitHubIssueUser()
        assertEquals("", user.login)
        val milestone = GitHubMilestone(1, "M1")
        assertEquals("open", milestone.state)
        assertNull(milestone.description)
        assertEquals("", milestone.htmlUrl)
        val comment = GitHubComment(5)
        assertEquals("", comment.userLogin)
        assertNull(comment.body)
        assertEquals("", comment.createdAt)
        assertEquals("", comment.updatedAt)
        assertEquals("", comment.htmlUrl)
        assertEquals("bob", comment.copy(user = GitHubIssueUser("bob")).userLogin)
    }
}
