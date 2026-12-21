package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogLevelContractTest {
    @Test fun levelsAreOrderedBySeverityEndingWithNone() {
        assertEquals(listOf("VERBOSE", "DEBUG", "INFO", "WARN", "ERROR", "NONE"), LogLevel.entries.map { it.name })
        assertEquals(6, LogLevel.entries.size)
        assertEquals(LogLevel.VERBOSE.ordinal + 1, LogLevel.DEBUG.ordinal)
        assertEquals(LogLevel.NONE, LogLevel.entries.last())
        assertTrue(LogLevel.NONE.ordinal > LogLevel.ERROR.ordinal)
    }
}
