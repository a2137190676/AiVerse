package com.aiverse.feature.git.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitModelsContractTest {
    @Test fun gitCommitAllAuthorsIncludesPrimaryFirst() {
        val c = GitCommit("h", "s", "Alice", "today", "msg", listOf("Bob", "Cara"))
        assertEquals(listOf("Alice", "Bob", "Cara"), c.allAuthors)
        assertEquals(listOf("Alice"), c.copy(coAuthors = emptyList()).allAuthors)
    }

    @Test fun graphCommitMergeAndAuthors() {
        val root = GraphCommit("h", "s", "A", "d", "m", parents = emptyList())
        val normal = root.copy(parents = listOf("p"))
        val merge = root.copy(parents = listOf("p1", "p2"))
        assertFalse(root.isMerge)
        assertFalse(normal.isMerge)
        assertTrue(merge.isMerge)
        assertEquals(listOf("A", "B"), root.copy(coAuthors = listOf("B")).allAuthors)
    }

    @Test fun gitStatusHasChangesCoversAllBuckets() {
        val change = GitFileChange("a", "M", true)
        val base = GitStatus("main", 0, 0, emptyList(), emptyList(), emptyList())
        assertFalse(base.hasChanges)
        assertTrue(base.copy(staged = listOf(change)).hasChanges)
        assertTrue(base.copy(unstaged = listOf(change)).hasChanges)
        assertTrue(base.copy(untracked = listOf("x")).hasChanges)
        assertTrue(base.copy(conflicted = listOf(change)).hasChanges)
    }

    @Test fun gitStatusDefaultsForMergeAndDetached() {
        val s = GitStatus("main", 1, 2, emptyList(), emptyList(), emptyList())
        assertFalse(s.isMerging)
        assertEquals(null, s.upstream)
        assertFalse(s.isDetached)
        assertEquals(1, s.ahead)
        assertEquals(2, s.behind)
    }

    @Test fun branchAndTagFieldsCopy() {
        val b = GitBranch("main", true, false, "origin/main", 2, 3)
        assertEquals("origin/main", b.upstream)
        assertEquals(b, b.copy())
        assertEquals(GitTag("v1", "abc").name, "v1")
        assertEquals(GitStash("0", "wip", "today").index, "0")
        assertEquals(listOf("STATUS", "BRANCHES", "LOG", "ISSUES", "PULLS"), GitTab.entries.map { it.name })
    }

    @Test fun graphEmptyAndRefsData() {
        assertTrue(GitGraph.EMPTY.commits.isEmpty())
        assertEquals(0, GitGraph.EMPTY.maxLane)
        assertFalse(GitGraph.EMPTY.hasMore)
        val ref = GitGraphRef("main", true, true, false)
        assertTrue(ref.isBranch)
        assertTrue(ref.isCurrent)
        val edge = GraphEdge(0, 1, 0, true)
        assertTrue(edge.isMergeIn)
        assertEquals(ref, ref.copy())
        assertEquals(edge, edge.copy())
    }

    @Test fun fileChangeAndCommitEquality() {
        val a = GitFileChange("p", "A", true)
        assertEquals(a, a.copy())
        assertTrue(a != a.copy(staged = false))
        val c = GitCommit("h", "s", "A", "d", "m")
        assertEquals(c, c.copy())
        assertEquals(c.hashCode(), c.copy().hashCode())
    }
}
