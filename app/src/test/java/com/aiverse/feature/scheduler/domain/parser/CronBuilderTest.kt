package com.aiverse.feature.scheduler.domain.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CronBuilderTest {

    @Test
    fun everyMinutes_buildsStepCron() {
        assertEquals("*/15 * * * *", CronBuilder.everyMinutes(15))
        assertNull(CronBuilder.everyMinutes(0))
        assertNull(CronBuilder.everyMinutes(60))
    }

    @Test
    fun everyHours_buildsHourlyStepCron() {
        assertEquals("0 */6 * * *", CronBuilder.everyHours(6))
        assertNull(CronBuilder.everyHours(0))
        assertNull(CronBuilder.everyHours(24))
    }

    @Test
    fun daily_padsTime() {
        assertEquals("05 09 * * *", CronBuilder.daily(9, 5))
        assertNull(CronBuilder.daily(24, 0))
        assertNull(CronBuilder.daily(9, 60))
    }

    @Test
    fun weekly_usesCronDow() {
        // 周一 = 1，周日 = 0。
        assertEquals("30 09 * * 1", CronBuilder.weekly(1, 9, 30))
        assertEquals("00 08 * * 0", CronBuilder.weekly(0, 8, 0))
        assertNull(CronBuilder.weekly(7, 9, 30))
    }

    @Test
    fun monthly_usesDayOfMonth() {
        assertEquals("05 08 15 * *", CronBuilder.monthly(15, 8, 5))
        assertNull(CronBuilder.monthly(0, 8, 5))
        assertNull(CronBuilder.monthly(32, 8, 5))
    }

    @Test
    fun parseTime_readsHm() {
        assertEquals(9 to 30, CronBuilder.parseTime("09:30"))
        assertNull(CronBuilder.parseTime("25:00"))
        assertNull(CronBuilder.parseTime("9点半"))
    }

    @Test
    fun builtCrons_areAcceptedByParser() {
        assertTrue(ScheduleParser.isValidCron(CronBuilder.everyMinutes(30)!!))
        assertTrue(ScheduleParser.isValidCron(CronBuilder.daily(9, 0)!!))
        assertTrue(ScheduleParser.isValidCron(CronBuilder.weekly(3, 18, 45)!!))
        assertTrue(ScheduleParser.isValidCron(CronBuilder.monthly(1, 10, 10)!!))
    }
}
