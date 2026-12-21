package com.aiverse.feature.git.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubModelsContractTest {
    @Test fun issueDerivedFields() {
        val issue = GitHubIssue(
            number = "1", title = "T", state = "open", user = GitHubIssueUser("alice"),
            assignees = listOf(GitHubIssueUser("bob"), GitHubIssueUser("carol"))
        )
        assertEquals("alice", issue.userLogin)
        assertEquals(listOf("bob", "carol"), issue.assigneeLogins)
        assertTrue(issue.isOpen)
        assertFalse(issue.isPullRequest)
        assertFalse(issue.copy(state = "closed").isOpen)
        assertTrue(issue.copy(pullRequest = mapOf("url" to "x")).isPullRequest)
        assertEquals("", GitHubIssue("1", "T").userLogin)
    }

    @Test fun issueDefaultsAndCommentLogin() {
        val i = GitHubIssue("1", "T")
        assertEquals("open", i.state)
        assertEquals(0, i.comments)
        assertTrue(i.labels.isEmpty())
        assertTrue(i.assignees.isEmpty())
        assertEquals(null, i.closedAt)
        assertFalse(i.locked)
        assertEquals("", GitHubComment(1).userLogin)
        assertEquals("alice", GitHubComment(1, GitHubIssueUser("alice")).userLogin)
        assertEquals("open", GitHubMilestone(1, "v1").state)
    }

    @Test fun pullRequestStatePrecedence() {
        val open = GitHubPullRequest(1, "T")
        assertTrue(open.isOpen)
        assertFalse(open.isMerged)
        assertEquals("open", open.displayState)
        val closed = open.copy(state = "closed")
        assertFalse(closed.isOpen)
        assertEquals("closed", closed.displayState)
        val merged = closed.copy(merged = true)
        assertTrue(merged.isMerged)
        assertEquals("merged", merged.displayState)
        val viaMergedAt = closed.copy(mergedAt = "2026-01-01")
        assertTrue(viaMergedAt.isMerged)
        assertEquals("merged", viaMergedAt.displayState)
    }

    @Test fun pullRequestDefaultsAndRefs() {
        val pr = GitHubPullRequest(2, "T", user = GitHubIssueUser("alice"))
        assertEquals("alice", pr.userLogin)
        assertEquals("", GitHubPullRequest(2, "T").userLogin)
        assertEquals(GitHubPullRequestRef(), pr.head)
        assertEquals("", pr.head.ref)
        assertEquals(0, pr.comments)
        assertEquals(0, pr.changesOrZero())
    }

    private fun GitHubPullRequest.changesOrZero(): Int = changedFiles

    @Test fun checkOutcomeMapsStatusesAndConclusions() {
        assertEquals("pending", GitHubCheckSummary.checkOutcome("queued", null))
        assertEquals("pending", GitHubCheckSummary.checkOutcome("in_progress", "success"))
        assertEquals("pending", GitHubCheckSummary.checkOutcome("completed", null))
        assertEquals("success", GitHubCheckSummary.checkOutcome("completed", "success"))
        assertEquals("success", GitHubCheckSummary.checkOutcome("completed", "neutral"))
        assertEquals("success", GitHubCheckSummary.checkOutcome("completed", "skipped"))
        listOf("failure", "timed_out", "cancelled", "action_required", "stale", "weird").forEach {
            assertEquals(it, "failure", GitHubCheckSummary.checkOutcome("completed", it))
        }
    }

    @Test fun checkSummaryStatePrecedence() {
        assertEquals("none", GitHubCheckSummary.EMPTY.state)
        assertEquals("success", GitHubCheckSummary(total = 1, success = 1).state)
        assertEquals("pending", GitHubCheckSummary(total = 1, pending = 1).state)
        assertEquals("failure", GitHubCheckSummary(total = 2, failure = 1, pending = 1).state)
        assertEquals("failure", GitHubCheckSummary(combinedState = "failure").state)
        assertEquals("pending", GitHubCheckSummary(combinedState = "pending").state)
        assertEquals("success", GitHubCheckSummary(combinedState = "success").state)
    }

    @Test fun pullRequestCommitUsesFirstLineAndAuthorFallback() {
        val info = GitHubCommitInfo(message = "first line\nbody", author = GitHubCommitAuthor(name = "Git Author", date = "d"))
        val commit = GitHubPullRequestCommit(commit = info)
        assertEquals("first line", commit.message)
        assertEquals("Git Author", commit.authorName)
        assertEquals("d", commit.date)
        val withLogin = commit.copy(author = GitHubIssueUser("login"))
        assertEquals("login", withLogin.authorName)
        assertEquals("", GitHubPullRequestCommit().message)
    }
}
