package com.aiverse.feature.agent.domain.provider

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StreamBudgetContractTest {
    @Test fun constantIsFourMillionChars() {
        assertEquals(4 * 1024 * 1024, MAX_STREAM_CHARS)
        assertEquals(4_194_304, MAX_STREAM_CHARS)
    }

    @Test fun emptyDeltaDoesNotConsumeBudget() {
        val b = StreamBudget(3)
        b.add("")
        b.add("")
        b.add("abc")
    }

    @Test fun totalEqualLimitIsAccepted() {
        val b = StreamBudget(5)
        b.add("ab")
        b.add("cde")
    }

    @Test fun exceedingByOneThrowsResponseTooLarge() {
        val b = StreamBudget(4)
        b.add("ab")
        val e = assertThrows(StreamApiException::class.java) { b.add("cde") }
        assertEquals("response_too_large", e.code)
    }

    @Test fun zeroBudgetRejectsFirstNonEmptyDelta() {
        val b = StreamBudget(0)
        b.add("")
        assertThrows(StreamApiException::class.java) { b.add("a") }
    }

    @Test fun futureDeltasKeepRejectedAfterFirstFailure() {
        val b = StreamBudget(2)
        b.add("ab")
        assertThrows(StreamApiException::class.java) { b.add("c") }
    }

    @Test fun countsByCharactersNotUtf8Bytes() {
        val b = StreamBudget(3)
        b.add("中😀")
        val c = StreamBudget(2)
        assertThrows(StreamApiException::class.java) { c.add("中😀") }
    }
}
