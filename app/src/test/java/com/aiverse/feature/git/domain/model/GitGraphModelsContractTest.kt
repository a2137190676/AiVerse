package com.aiverse.feature.git.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitGraphModelsContractTest {
    private fun commit(parents: List<String>) = GraphCommit("h", "h", "Alice", "d", "m", parents = parents)

    @Test fun mergeDetectionAndAuthors() {
        assertFalse(commit(emptyList()).isMerge)
        assertFalse(commit(listOf("p1")).isMerge)
        assertTrue(commit(listOf("p1", "p2")).isMerge)
        assertTrue(commit(listOf("p1", "p2", "p3")).isMerge)
        assertEquals(listOf("Alice"), commit(emptyList()).allAuthors)
        assertEquals(listOf("Alice", "Bob"), commit(emptyList()).copy(coAuthors = listOf("Bob")).allAuthors)
    }

    @Test fun commitBodyDefaultsToEmptyAndPreserved() {
        val c = commit(listOf("p"))
        assertEquals("", c.body)
        assertEquals("body", c.copy(body = "body").body)
        assertEquals(c, c.copy())
    }

    @Test fun graphRefCarriesBranchTagAndHeadFlags() {
        val r = GitGraphRef("main", isBranch = true, isCurrent = true, isRemote = false)
        assertTrue(r.isBranch)
        assertTrue(r.isCurrent)
        assertFalse(r.isRemote)
        val tag = GitGraphRef("v1", isBranch = false, isCurrent = false, isRemote = false)
        assertFalse(tag.isBranch)
        val remote = GitGraphRef("origin/main", true, false, true)
        assertTrue(remote.isRemote)
        assertFalse(remote.isCurrent)
    }

    @Test fun graphEdgeStoresLaneAndDirection() {
        val out = GraphEdge(fromLane = 0, toLane = 1, lane = 0, isMergeIn = false)
        assertEquals(0, out.fromLane)
        assertEquals(1, out.toLane)
        assertEquals(0, out.lane)
        assertFalse(out.isMergeIn)
        val mergeIn = out.copy(fromLane = 1, toLane = 0, lane = 0, isMergeIn = true)
        assertTrue(mergeIn.isMergeIn)
        assertEquals(0, mergeIn.lane)
        assertEquals(out, out.copy())
    }

    @Test fun emptyGraphSingletonIsEmpty() {
        assertEquals(emptyList<GraphCommit>(), GitGraph.EMPTY.commits)
        assertTrue(GitGraph.EMPTY.refs.isEmpty())
        assertTrue(GitGraph.EMPTY.lanes.isEmpty())
        assertTrue(GitGraph.EMPTY.edges.isEmpty())
        assertTrue(GitGraph.EMPTY.activeTopLanes.isEmpty())
        assertTrue(GitGraph.EMPTY.activeBottomLanes.isEmpty())
        assertTrue(GitGraph.EMPTY.activeLanes.isEmpty())
        assertEquals(0, GitGraph.EMPTY.maxLane)
        assertFalse(GitGraph.EMPTY.hasMore)
    }

    @Test fun graphStoresCommitMappingsAndHasMore() {
        val c = commit(listOf("p"))
        val g = GitGraph(
            commits = listOf(c), refs = mapOf("h" to listOf(GitGraphRef("main", true, true, false))),
            lanes = mapOf("h" to 0), edges = listOf(GraphEdge(0, 0, 0, false)),
            activeTopLanes = mapOf("h" to listOf(0)), activeBottomLanes = mapOf("h" to listOf(0)),
            activeLanes = mapOf("h" to listOf(0)), maxLane = 0, hasMore = true
        )
        assertEquals(1, g.commits.size)
        assertEquals("main", g.refs.getValue("h").single().name)
        assertEquals(0, g.lanes.getValue("h"))
        assertEquals(1, g.edges.size)
        assertEquals(listOf(0), g.activeTopLanes.getValue("h"))
        assertEquals(listOf(0), g.activeBottomLanes.getValue("h"))
        assertEquals(listOf(0), g.activeLanes.getValue("h"))
        assertTrue(g.hasMore)
        assertEquals(g, g.copy())
    }
}
