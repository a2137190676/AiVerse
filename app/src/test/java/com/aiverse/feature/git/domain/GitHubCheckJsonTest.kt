package com.aiverse.feature.git.domain

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CI 检查接口（check-runs / combined status）的 JSON 解析。
 * 样例按 GitHub 返回的字段名构造；映射逻辑若丢掉字段名，这里会表现为名称为空或状态恒为 pending。
 */
class GitHubCheckJsonTest {

    private val gson = Gson()

    @Test
    fun checkRuns_parsesNamesStatusAndOutput() {
        val body = """
            {
              "total_count": 3,
              "check_runs": [
                {"id": 1, "name": "Android CI / build", "status": "completed", "conclusion": "success",
                 "html_url": "https://github.com/o/r/runs/1",
                 "output": {"title": "build passed", "summary": "apk uploaded"}},
                {"id": 2, "name": "Android CI / test", "status": "completed", "conclusion": "failure",
                 "html_url": "https://github.com/o/r/runs/2",
                 "output": {"title": "", "summary": ""}},
                {"id": 3, "name": "", "status": "completed", "conclusion": "success",
                 "output": {"title": "lint", "summary": ""}}
              ]
            }
        """.trimIndent()

        val summary = parseCheckRunsResponse(gson, body)
        assertNotNull(summary)
        summary!!
        assertEquals(3, summary.total)
        assertEquals(2, summary.success)
        assertEquals(1, summary.failure)
        assertEquals(0, summary.pending)
        assertEquals("failure", summary.state)
        assertEquals(
            listOf("Android CI / build", "Android CI / test", "lint"),
            summary.runs.map { it.name }
        )
        assertEquals("build passed\napk uploaded", summary.runs[0].summary)
        assertEquals("https://github.com/o/r/runs/1", summary.runs[0].htmlUrl)
    }

    @Test
    fun checkRuns_allCompleted_isSuccessNotPending() {
        val body = """
            {"check_runs": [
              {"name": "Android CI", "status": "completed", "conclusion": "success"},
              {"name": "CodeQL", "status": "completed", "conclusion": "skipped"}
            ]}
        """.trimIndent()

        val summary = parseCheckRunsResponse(gson, body)!!
        assertEquals(0, summary.pending)
        assertEquals("success", summary.state)
    }

    @Test
    fun checkRuns_empty_returnsNullForStatusFallback() {
        assertNull(parseCheckRunsResponse(gson, """{"total_count":0,"check_runs":[]}"""))
    }

    @Test
    fun combinedStatus_convertsStates() {
        val body = """
            {
              "state": "failure",
              "statuses": [
                {"context": "ci/build", "state": "success", "description": "ok", "target_url": "https://github.com/o/r/1"},
                {"context": "ci/lint", "state": "pending", "description": "running", "target_url": ""},
                {"context": "ci/deploy", "state": "error", "description": "boom", "target_url": ""}
              ]
            }
        """.trimIndent()

        val summary = parseCombinedStatusResponse(gson, body)!!
        assertEquals(listOf("ci/build", "ci/lint", "ci/deploy"), summary.runs.map { it.name })
        assertEquals(listOf("success", "pending", "failure"), summary.runs.map { it.outcome })
        assertEquals("failure", summary.state)
        assertEquals("https://github.com/o/r/1", summary.runs[0].htmlUrl)
    }

    @Test
    fun combinedStatus_emptyStatuses_returnsNull() {
        assertNull(parseCombinedStatusResponse(gson, """{"state":"pending","statuses":[]}"""))
    }

    @Test
    fun ciDtoFields_allCarryJsonNameAnnotations() {
        val dtoClasses = listOf(
            "com.aiverse.feature.git.domain.CheckRunsResponse",
            "com.aiverse.feature.git.domain.CheckRunDto",
            "com.aiverse.feature.git.domain.CheckOutputDto",
            "com.aiverse.feature.git.domain.CombinedStatusResponse",
            "com.aiverse.feature.git.domain.StatusDto",
            "com.aiverse.feature.git.domain.GitHubActionsLogsRepository${'$'}RunsResponse",
            "com.aiverse.feature.git.domain.GitHubActionsLogsRepository${'$'}RunDto",
            "com.aiverse.feature.git.domain.GitHubActionsLogsRepository${'$'}JobsResponse",
            "com.aiverse.feature.git.domain.GitHubActionsLogsRepository${'$'}JobDto",
            "com.aiverse.feature.git.domain.GitHubActionsLogsRepository${'$'}StepDto"
        )
        for (name in dtoClasses) {
            val clazz = runCatching { Class.forName(name) }.getOrNull()
            assertNotNull("找不到 DTO 类 $name", clazz)
            val unannotated = clazz!!.declaredFields.filterNot {
                it.isSynthetic || java.lang.reflect.Modifier.isStatic(it.modifiers) ||
                    it.isAnnotationPresent(SerializedName::class.java)
            }
            assertTrue("$name 有字段缺少 @SerializedName：${unannotated.map { it.name }}", unannotated.isEmpty())
        }
    }
}