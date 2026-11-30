package com.aiverse.feature.scheduler.domain.parser

import com.aiverse.feature.scheduler.domain.model.TriggerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class ScheduleParserTest {

    @Test
    fun validCron_isAccepted() {
        assertTrue(ScheduleParser.isValidCron("0 9 * * *"))
        assertTrue(ScheduleParser.isValidCron("*/15 * * * 1-5"))
    }

    @Test
    fun invalidCron_isRejected() {
        assertFalse(ScheduleParser.isValidCron("0 9 * *"))
        assertFalse(ScheduleParser.isValidCron("60 9 * * *"))
        assertFalse(ScheduleParser.isValidCron("0 25 * * *"))
    }

    @Test
    fun nextCronRun_hitsNextMatchingMinute() {
        // 构造一个 08:30 的时间点，下一次 09:00 的 cron 应落到当天 09:00。
        val now = LocalDateTime.of(2025, 1, 15, 8, 30)
        val epochNow = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val next = ScheduleParser.nextCronRun("0 9 * * *", epochNow)
        assertNotNull(next)
        val expected = LocalDateTime.of(2025, 1, 15, 9, 0)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun oneTime_delayParsedFromIn() {
        val now = 1_700_000_000_000L
        val trigger = ScheduleParser.parseOneTime("in 30m", now)
        assertNotNull(trigger)
        assertEquals(TriggerType.DELAY, trigger!!.type)
        assertEquals(30 * 60_000L, trigger.delayMs)
        assertEquals(now + 30 * 60_000L, trigger.atMillis)
    }

    @Test
    fun oneTime_delayParsedFromSeconds() {
        val now = 1_700_000_000_000L
        val trigger = ScheduleParser.parseOneTime("in 1s", now)
        assertNotNull(trigger)
        assertEquals(TriggerType.DELAY, trigger!!.type)
        assertEquals(1_000L, trigger.delayMs)
        assertEquals(now + 1_000L, trigger.atMillis)
    }

    @Test
    fun oneTime_atParsedFromAt() {
        val trigger = ScheduleParser.parseOneTime("at 2025-01-15 09:00", 1_700_000_000_000L)
        assertNotNull(trigger)
        assertEquals(TriggerType.AT, trigger!!.type)
        val expected = LocalDateTime.of(2025, 1, 15, 9, 0)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        assertEquals(expected, trigger.atMillis)
    }

    @Test
    fun oneTime_tomorrowParsed() {
        val now = LocalDateTime.of(2025, 1, 15, 22, 0)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val trigger = ScheduleParser.parseOneTime("tomorrow 08:00", now)
        assertNotNull(trigger)
        assertEquals(TriggerType.AT, trigger!!.type)
        val expected = LocalDateTime.of(2025, 1, 16, 8, 0)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        assertEquals(expected, trigger.atMillis)
    }

    @Test
    fun oneTime_unknownKeptAsNaturalLanguage() {
        val trigger = ScheduleParser.parseOneTime("每天早上提醒我", 1_700_000_000_000L)
        assertNotNull(trigger)
        assertEquals(TriggerType.NATURAL_LANGUAGE, trigger!!.type)
        assertEquals("每天早上提醒我", trigger.naturalLanguage)
    }
}
