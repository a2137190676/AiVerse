package com.aiverse.feature.agent.domain.command

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * `/result` 汇总口径：最近一轮边界、文件新增/修改判定、按路径合并、失败计数与卡片编解码。
 */
class TaskResultCollectorTest {

    private fun user(text: String = "改一下首页") = ResultRecord(role = "USER", content = text)

    private fun assistant(text: String = "完成") = ResultRecord(role = "ASSISTANT", content = text)

    private fun write(
        path: String,
        created: Boolean = false,
        added: Int = 0,
        removed: Int = 0,
        failed: Boolean = false
    ) = ResultRecord(
        role = "TOOL",
        content = if (failed) {
            """{"status":"error","message":"disk full"}"""
        } else {
            """{"status":"success","data":{"path":"$path","created":$created,"added_lines":$added,"removed_lines":$removed}}"""
        },
        toolName = "writeFile",
        isError = failed
    )

    private fun edit(path: String, added: Int, removed: Int, failed: Boolean = false) = ResultRecord(
        role = "TOOL",
        content = if (failed) {
            """{"status":"error","message":"not found"}"""
        } else {
            """{"status":"success","data":{"path":"$path","added_lines":$added,"removed_lines":$removed}}"""
        },
        toolName = "editFile",
        isError = failed
    )

    @Test
    fun latest_onlyCountsAfterLastRealUserMessage() {
        val records = listOf(
            user("旧任务"),
            write("old/A.kt", added = 9),
            assistant(),
            user("新任务"),
            write("src/B.kt", created = true, added = 5),
            edit("src/B.kt", added = 2, removed = 1),
            assistant()
        )

        val result = collectTaskResults(records, TaskResultScope.LATEST)

        assertEquals(1, result.fileCount)
        assertEquals(1, result.createdCount)
        assertEquals(0, result.modifiedCount)
        val file = result.files.single()
        assertEquals("src/B.kt", file.path)
        assertTrue(file.isNew)
        assertEquals(7, file.addedLines)
        assertEquals(1, file.removedLines)
    }

    @Test
    fun all_mergesSamePathAndKeepsNewIfEverCreated() {
        val records = listOf(
            user(),
            write("src/A.kt", created = false, added = 3),
            edit("src/A.kt", added = 2, removed = 4),
            write("src/A.kt", created = true, added = 10),
            write("src/B.kt", created = true, added = 1)
        )

        val result = collectTaskResults(records, TaskResultScope.ALL)

        assertEquals(2, result.fileCount)
        assertEquals(2, result.createdCount)
        assertEquals(0, result.modifiedCount)
        val merged = result.files.first { it.path == "src/A.kt" }
        assertTrue(merged.isNew)
        assertEquals(15, merged.addedLines)
        assertEquals(4, merged.removedLines)
    }

    @Test
    fun failures_countAllFailedToolsButNotCompactionFailure() {
        val records = listOf(
            user(),
            edit("src/A.kt", added = 1, removed = 0, failed = true),
            ResultRecord(
                role = "TOOL",
                content = "压缩失败",
                toolName = "上下文压缩",
                isError = true,
                isCompactionFailure = true
            ),
            write("src/B.kt", created = true, added = 1)
        )

        val result = collectTaskResults(records, TaskResultScope.LATEST)

        assertEquals(1, result.failedToolCalls)
        assertEquals(1, result.fileCount)
        assertEquals(1, result.createdCount)
    }

    @Test
    fun syntheticUserMessagesDoNotOpenANewRound() {
        val records = listOf(
            user("真实任务"),
            write("src/A.kt", created = true, added = 4),
            ResultRecord(
                role = "USER",
                content = "后台任务完成",
                isSyntheticUser = true
            ),
            assistant()
        )

        val result = collectTaskResults(records, TaskResultScope.LATEST)

        assertEquals(1, result.fileCount)
        assertTrue(result.files.single().isNew)
    }

    @Test
    fun resultCommandMessage_doesNotResetTheLatestRound() {
        val records = listOf(
            user("真实任务"),
            write("src/A.kt", created = true, added = 4),
            assistant(),
            // 命令文本本身也会作为 USER 消息落库。
            user("/result")
        )

        val result = collectTaskResults(records, TaskResultScope.LATEST)

        assertEquals(1, result.fileCount)
        assertTrue(result.files.single().isNew)
    }

    @Test
    fun emptySession_hasNoTaskAndDoesNotInventFiles() {
        val result = collectTaskResults(emptyList(), TaskResultScope.ALL)

        assertFalse(result.hasTask)
        assertEquals(0, result.fileCount)
        assertEquals(0, result.failedToolCalls)
    }

    @Test
    fun cardEncoding_roundTrips() {
        val summary = TaskResultSummary(
            scope = TaskResultScope.LATEST,
            fileCount = 1,
            createdCount = 1,
            modifiedCount = 0,
            failedToolCalls = 0,
            files = listOf(TaskResultFile("src/A.kt", isNew = true, addedLines = 3))
        )

        val decoded = decodeTaskResultCard(encodeTaskResultCard(summary))

        assertEquals(summary, decoded)
        assertEquals(null, decodeTaskResultCard("普通回复"))
    }
}
