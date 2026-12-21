package com.aiverse.feature.git.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PullRequestJsonContractTest {
    private val target = IssueTarget(IssuePlatform.GITHUB, "owner", "repo", "t")

    private fun parse(json: String) = parsePullRequest(Json.parseToJsonElement(json).jsonObject, target)

    @Test fun webBaseDiffersByPlatform() {
        assertEquals("https://github.com/o/r/pull", pullWebBase(IssueTarget(IssuePlatform.GITHUB, "o", "r", "t")))
        assertEquals("https://gitee.com/o/r/pulls", pullWebBase(IssueTarget(IssuePlatform.GITEE, "o", "r", "t")))
        assertEquals("https://gitcode.com/o/r/pulls", pullWebBase(IssueTarget(IssuePlatform.GITCODE, "o", "r", "t")))
    }

    @Test fun fullPullRequestParsesAllFields() {
        val pr = parse("""
            {"number":42,"title":"Fix bug","body":"details","state":"open","draft":true,
             "user":{"login":"alice","avatar_url":"https://a"},"created_at":"2026-01-01T00:00:00Z",
             "updated_at":"2026-01-02T00:00:00Z","closed_at":null,"comments":3,"review_comments":4,
             "commits":5,"additions":10,"deletions":2,"changed_files":3,
             "labels":[{"name":"bug"},{"name":"android"}],
             "assignees":[{"login":"bob"},{"login":"carol"}],
             "head":{"ref":"fix","sha":"abc","label":"alice:fix"},
             "base":{"ref":"main","sha":"def"},
             "html_url":"https://github.com/owner/repo/pull/42"}
        """.trimIndent())
        assertEquals(42L, pr.number)
        assertEquals("Fix bug", pr.title)
        assertEquals("details", pr.body)
        assertEquals("open", pr.state)
        assertTrue(pr.draft)
        assertFalse(pr.merged)
        assertEquals("alice", pr.user?.login)
        assertEquals(3, pr.comments)
        assertEquals(4, pr.reviewComments)
        assertEquals(5, pr.commits)
        assertEquals(10, pr.additions)
        assertEquals(2, pr.deletions)
        assertEquals(3, pr.changedFiles)
        assertEquals(listOf("bug", "android"), pr.labels.map { it.name })
        assertEquals(listOf("bob", "carol"), pr.assignees.map { it.login })
        assertEquals("fix", pr.head.ref)
        assertEquals("abc", pr.head.sha)
        assertEquals("alice:fix", pr.head.label)
        assertEquals("main", pr.base.ref)
        assertEquals("https://github.com/owner/repo/pull/42", pr.htmlUrl)
    }

    @Test fun stateNormalizationAndMergedFlag() {
        listOf("merged", "closed", "rejected", "finished", "CLOSED").forEach {
            val pr = parse("""{"number":1,"state":"$it"}""")
            assertEquals("closed", pr.state)
            assertEquals(it.equals("merged", ignoreCase = true), pr.merged)
        }
        assertEquals("open", parse("""{"number":1}""").state)
        assertEquals("open", parse("""{"number":1,"state":"OPEN"}""").state)
        assertTrue(parse("""{"number":1,"state":"open","merged":true,"merged_at":"2026-02-01T00:00:00Z"}""").merged)
        assertEquals("2026-02-01T00:00:00Z", parse("""{"number":1,"merged_at":"2026-02-01T00:00:00Z"}""").mergedAt)
    }

    @Test fun defaultsFillMissingFieldsAndFallbackHtmlUrl() {
        val pr = parse("""{"id":7}""")
        assertEquals(7L, pr.number)
        assertEquals("", pr.title)
        assertNull(pr.body)
        assertEquals("open", pr.state)
        assertFalse(pr.draft)
        assertEquals(0, pr.comments)
        assertEquals(0, pr.changedFiles)
        assertTrue(pr.labels.isEmpty())
        assertTrue(pr.assignees.isEmpty())
        assertEquals("", pr.head.ref)
        assertEquals("", pr.base.ref)
        assertEquals("https://github.com/owner/repo/pull/7", pr.htmlUrl)
        assertEquals("", pr.createdAt)
    }

    @Test fun giteeFallbacksForRefsAssigneesAndDescription() {
        val pr = parse("""
            {"number":"9","description":"desc","state":"merged","assignee":{"login":"solo"},
             "head":{"branch":"feat","commit_id":"c1"},"base":{"branch":"master"},"changed_files_count":6}
        """.trimIndent())
        assertEquals(9L, pr.number)
        assertEquals("desc", pr.body)
        assertEquals("closed", pr.state)
        assertTrue(pr.merged)
        assertEquals(listOf("solo"), pr.assignees.map { it.login })
        assertEquals("feat", pr.head.ref)
        assertEquals("c1", pr.head.sha)
        assertEquals("feat", pr.head.label)
        assertEquals("master", pr.base.ref)
        assertEquals(6, pr.changedFiles)
    }

    @Test fun listParsingSkipsMalformedElements() {
        val arr = Json.parseToJsonElement("""[{"number":1},{"number":2,"title":"ok"},"not-an-object",{"number":3,"title":"x"}]""").jsonArray
        val list = parsePullRequests(arr, target)
        assertEquals(listOf(1L, 2L, 3L), list.map { it.number })
    }

    @Test fun commitListParsesShaAuthorAndNestedCommit() {
        val arr = Json.parseToJsonElement("""
            [{"sha":"s1","commit":{"message":"feat: x","author":{"name":"Alice","date":"2026-01-01"}},"author":{"login":"alice"}},
             {"id":"s2","commit":{"message":"fix"},"author":null},
             "bad"]
        """.trimIndent()).jsonArray
        val commits = parsePullRequestCommits(arr)
        assertEquals(2, commits.size)
        assertEquals("s1", commits[0].sha)
        assertEquals("feat: x", commits[0].commit?.message)
        assertEquals("Alice", commits[0].commit?.author?.name)
        assertEquals("alice", commits[0].author?.login)
        assertEquals("s2", commits[1].sha)
        assertNull(commits[1].author)
    }

    @Test fun filesParsingReadsStatusCountsAndPreviousName() {
        val arr = Json.parseToJsonElement("""
            [{"filename":"a.kt","status":"modified","additions":3,"deletions":1,"changes":4},
             {"filename":"b.kt","status":"renamed","previous_filename":"old.kt","additions":0,"deletions":0,"changes":0}]
        """.trimIndent()).jsonArray
        val files = parsePullRequestFiles(arr)
        assertEquals(2, files.size)
        assertEquals("a.kt", files[0].filename)
        assertEquals(3, files[0].additions)
        assertNull(files[0].previousFilename)
        assertEquals("old.kt", files[1].previousFilename)
        assertEquals("renamed", files[1].status)
    }

    @Test fun commitDetailParsesParentsAndPatches() {
        val el = Json.parseToJsonElement("""
            {"sha":"abc","commit":{"message":"title\n\nbody","author":{"name":"Bob","date":"d"}},
             "author":{"login":"bob"},"parents":[{"sha":"p1"},{"sha":"p2"}],
             "files":[{"filename":"a.kt","status":"modified","additions":1,"deletions":2,"changes":3,"patch":"@@ -1 +1 @@"}]}
        """.trimIndent())
        val detail = parseCommitDetail(el)
        assertEquals("abc", detail.sha)
        assertEquals("title\n\nbody", detail.message)
        assertEquals("title", detail.title)
        assertEquals("bob", detail.authorName)
        assertEquals("d", detail.date)
        assertEquals(listOf("p1", "p2"), detail.parents.map { it.sha })
        assertEquals("@@ -1 +1 @@", detail.files[0].patch)
        assertEquals(3, detail.files[0].changes)
    }

    @Test fun commitDetailAuthorNameFallsBackToCommitAuthor() {
        val el = Json.parseToJsonElement("""{"sha":"s","commit":{"author":{"name":"Commit Name","date":"d"}}}""")
        val d = parseCommitDetail(el)
        assertEquals("Commit Name", d.authorName)
        assertEquals("", d.title)
        assertNotNull(d.files)
        assertTrue(d.files.isEmpty())
    }
}
