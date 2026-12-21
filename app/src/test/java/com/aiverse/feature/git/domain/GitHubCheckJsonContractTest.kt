package com.aiverse.feature.git.domain

import com.aiverse.feature.git.domain.model.GitHubCheckRun
import com.aiverse.feature.git.domain.model.GitHubCheckSummary
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubCheckJsonContractTest {
    private val gson = Gson()

    @Test fun checkOutcomeCoversAllConclusions() {
        listOf("success", "neutral", "skipped").forEach { assertEquals("success", GitHubCheckSummary.checkOutcome("completed", it)) }
        listOf("failure", "cancelled", "timed_out", "action_required", "startup_failure", "stale", "weird").forEach { assertEquals("failure", GitHubCheckSummary.checkOutcome("completed", it)) }
        assertEquals("failure", GitHubCheckSummary.checkOutcome("completed", null))
        assertEquals("pending", GitHubCheckSummary.checkOutcome("queued", "success"))
        assertEquals("pending", GitHubCheckSummary.checkOutcome("in_progress", null))
        assertEquals("pending", GitHubCheckSummary.checkOutcome("", ""))
        assertEquals("failure", GitHubCheckRun("n", "completed", "failure").outcome)
        assertEquals("pending", GitHubCheckRun("n", "queued").outcome)
    }

    @Test fun summaryCountsAndStatePriority() {
        val s = summarizeChecks(listOf(
            GitHubCheckRun(name = "a", status = "completed", conclusion = "success"),
            GitHubCheckRun(name = "b", status = "completed", conclusion = "failure"),
            GitHubCheckRun(name = "c", status = "in_progress"),
            GitHubCheckRun(name = "d", status = "completed", conclusion = "skipped")
        ))
        assertEquals(4, s.total)
        assertEquals(2, s.success)
        assertEquals(1, s.failure)
        assertEquals(1, s.pending)
        assertEquals("failure", s.state)
        assertEquals("failure", s.state)
        assertTrue(s.failure > 0)
    }

    @Test fun summaryStateFallsBackToCombinedThenNone() {
        assertEquals("pending", summarizeChecks(listOf(GitHubCheckRun(status = "queued"))).state)
        assertEquals("success", summarizeChecks(listOf(GitHubCheckRun(status = "completed", conclusion = "success"))).state)
        assertEquals("failure", summarizeChecks(emptyList(), combinedState = "failure").state)
        assertEquals("pending", summarizeChecks(emptyList(), combinedState = "pending").state)
        assertEquals("success", summarizeChecks(emptyList(), combinedState = "success").state)
        assertEquals("none", summarizeChecks(emptyList()).state)
        assertEquals("none", summarizeChecks(emptyList(), combinedState = "weird").state)
        assertEquals("success", summarizeChecks(listOf(GitHubCheckRun(status = "completed", conclusion = "success"))).state)
        assertEquals("pending", summarizeChecks(listOf(GitHubCheckRun(status = "queued"))).state)
        assertEquals(0, summarizeChecks(emptyList()).failure)
    }

    @Test fun parseCheckRunsMapsNamesFallbackOutputAndSummary() {
        val body = """
            {"check_runs":[
              {"name":"CI","status":"completed","conclusion":"success","html_url":"https://x/1","output":{"title":"ok","summary":"all good"}},
              {"name":"","status":"in_progress","conclusion":null,"html_url":"https://x/2","output":{"title":"Generated title"}},
              {"name":"NoOutput","status":"queued"}
            ]}
        """.trimIndent()
        val s = parseCheckRunsResponse(gson, body)
        assertNotNull(s)
        assertEquals(3, s!!.total)
        assertEquals("CI", s.runs[0].name)
        assertEquals("ok\nall good", s.runs[0].summary)
        assertEquals("Generated title", s.runs[1].name)
        assertEquals("Generated title", s.runs[1].summary)
        assertEquals("NoOutput", s.runs[2].name)
        assertNull(s.runs[2].summary)
        assertEquals("pending", s.state)
    }

    @Test fun parseCheckRunsReturnsNullForEmptyOrMissingRuns() {
        assertNull(parseCheckRunsResponse(gson, "{}"))
        assertNull(parseCheckRunsResponse(gson, """{"check_runs":[]}"""))
        assertNull(parseCheckRunsResponse(gson, "null"))
    }

    @Test fun checkRunSummaryIsCappedAt300CharsAndSkipsBlankParts() {
        val long = "x".repeat(500)
        val body = """{"check_runs":[{"name":"A","status":"completed","conclusion":"success","output":{"title":"   ","summary":"$long"}}]}"""
        val run = parseCheckRunsResponse(gson, body)!!.runs.single()
        assertEquals(300, run.summary!!.length)
        assertEquals("x".repeat(300), run.summary)
        val onlyTitle = parseCheckRunsResponse(gson, """{"check_runs":[{"name":"B","status":"queued","output":{"title":"T","summary":" "}}]}""")!!.runs.single()
        assertEquals("T", onlyTitle.summary)
    }

    @Test fun parseCombinedStatusMapsStates() {
        val body = """
            {"state":"failure","statuses":[
              {"context":"c1","state":"success","description":"d1","target_url":"u1"},
              {"context":"c2","state":"failure","description":"d2","target_url":"u2"},
              {"context":"c3","state":"error","description":"d3","target_url":"u3"},
              {"context":"c4","state":"neutral","description":"d4","target_url":"u4"},
              {"context":"c5","state":"pending","description":"d5","target_url":"u5"},
              {"context":"c6","state":"weird","description":"d6","target_url":"u6"}
            ]}
        """.trimIndent()
        val s = parseCombinedStatusResponse(gson, body)!!
        assertEquals(6, s.total)
        assertEquals(2, s.success)
        assertEquals(3, s.failure)
        assertEquals(1, s.pending)
        assertEquals("failure", s.combinedState)
        assertEquals("completed", s.runs[0].status)
        assertEquals("success", s.runs[0].conclusion)
        assertEquals("u1", s.runs[0].htmlUrl)
        assertEquals("d1", s.runs[0].summary)
        assertEquals("failure", s.runs[1].conclusion)
        assertEquals("failure", s.runs[2].conclusion)
        assertEquals("success", s.runs[3].conclusion)
        assertEquals("pending", s.runs[4].status)
        assertNull(s.runs[4].conclusion)
        assertEquals("pending", s.runs[5].status)
    }

    @Test fun parseCombinedStatusReturnsNullWhenNoStatuses() {
        assertNull(parseCombinedStatusResponse(gson, "{}"))
        assertNull(parseCombinedStatusResponse(gson, """{"state":"success","statuses":[]}"""))
        val success = parseCombinedStatusResponse(gson, """{"state":"success","statuses":[{"context":"x","state":"success"}]}""")!!
        assertEquals("success", success.combinedState)
        assertNull(success.runs.single().summary)
        assertEquals("", success.runs.single().htmlUrl)
    }
}
