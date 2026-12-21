package com.aiverse.feature.scheduler.data.local.entity

import com.aiverse.feature.scheduler.domain.model.ExecutionConstraint
import com.aiverse.feature.scheduler.domain.model.LogStatus
import com.aiverse.feature.scheduler.domain.model.OneTimeTrigger
import com.aiverse.feature.scheduler.domain.model.RetryPolicy
import com.aiverse.feature.scheduler.domain.model.ScheduledTask
import com.aiverse.feature.scheduler.domain.model.TriggerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduledTaskEntityContractTest {
    private fun task() = ScheduledTask(
        id = "id", name = "n", description = "d", cronExpression = "0 0 * * *",
        timezone = "Asia/Shanghai", skillIds = listOf("s1", "s2"), mcpServerIds = listOf("m1"),
        instruction = "do", tags = listOf("a", "b"), retryPolicy = RetryPolicy(2, 100, 1000, 2.0),
        executionConstraints = ExecutionConstraint.NONE, createdAt = 1, updatedAt = 2,
        runCount = 3, successCount = 2, failureCount = 1
    )

    @Test fun domainEntityRoundTripPreservesCsvListsAndFields() {
        val e = ScheduledTaskEntity.fromDomain(task())
        assertEquals("s1,s2", e.skillIds)
        assertEquals("m1", e.mcpServerIds)
        assertEquals("a,b", e.tags)
        val d = e.toDomain()
        assertEquals(listOf("s1", "s2"), d.skillIds)
        assertEquals(listOf("m1"), d.mcpServerIds)
        assertEquals(listOf("a", "b"), d.tags)
        assertEquals("0 0 * * *", d.cronExpression)
        assertEquals(2, d.retryPolicy.maxRetries)
        assertEquals(ExecutionConstraint.NONE, d.executionConstraints)
        assertEquals(3, d.runCount)
    }

    @Test fun csvBlankProducesEmptyList() {
        val e = ScheduledTaskEntity.fromDomain(task()).copy(skillIds = "", mcpServerIds = "  ", tags = " , , ")
        val d = e.toDomain()
        assertTrue(d.skillIds.isEmpty())
        assertTrue(d.mcpServerIds.isEmpty())
        assertTrue(d.tags.isEmpty())
    }

    @Test fun oneTimeTriggerRoundTripsAndInvalidTypeFallsBack() {
        val t = task().copy(oneTimeTrigger = OneTimeTrigger(TriggerType.DELAY, delayMs = 500, atMillis = 1000, naturalLanguage = "soon"))
        val d = ScheduledTaskEntity.fromDomain(t).toDomain()
        assertEquals(TriggerType.DELAY, d.oneTimeTrigger?.type)
        assertEquals(500L, d.oneTimeTrigger?.delayMs)
        assertEquals(1000L, d.oneTimeTrigger?.atMillis)
        assertEquals("soon", d.oneTimeTrigger?.naturalLanguage)
        val bad = ScheduledTaskEntity.fromDomain(t).copy(oneTimeType = "BOGUS").toDomain()
        assertEquals(TriggerType.NATURAL_LANGUAGE, bad.oneTimeTrigger?.type)
        val noTrigger = ScheduledTaskEntity.fromDomain(task()).toDomain()
        assertNull(noTrigger.oneTimeTrigger)
    }

    @Test fun logEntityRoundTripAndFallbackStatus() {
        val log = com.aiverse.feature.scheduler.domain.model.TaskExecutionLog(
            id = "l", taskId = "t", startedAt = 1, finishedAt = 2, status = LogStatus.SUCCESS,
            summary = "ok", error = null, attempt = 1
        )
        val e = TaskExecutionLogEntity.fromDomain(log)
        assertEquals("SUCCESS", e.status)
        assertEquals(log, e.toDomain())
        assertEquals(LogStatus.FAILED, e.copy(status = "BOGUS").toDomain().status)
        assertEquals(LogStatus.FAILED, e.copy(status = "FAILED").toDomain().status)
    }
}
