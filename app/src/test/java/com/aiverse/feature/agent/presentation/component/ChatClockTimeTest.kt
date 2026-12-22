package com.aiverse.feature.agent.presentation.component

import java.time.Instant
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

/** 气泡下方时钟格式：HH:mm:ss，只显示时刻、不跨天补日期。 */
class ChatClockTimeTest {

    @Test
    fun formats_hour_minute_second() {
        withTimeZone("Asia/Shanghai") {
            val millis = Instant.parse("2026-12-22T09:34:05Z").toEpochMilli()
            assertEquals("17:34:05", formatClockTime(millis))
        }
    }

    @Test
    fun keeps_time_only_when_crossing_midnight() {
        withTimeZone("Asia/Shanghai") {
            val millis = Instant.parse("2026-12-22T23:59:59Z").toEpochMilli()
            assertEquals("07:59:59", formatClockTime(millis))
        }
    }

    private fun withTimeZone(id: String, block: () -> Unit) {
        val previous = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(id))
        try {
            block()
        } finally {
            TimeZone.setDefault(previous)
        }
    }
}