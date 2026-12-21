package com.aiverse.core.util

import java.io.StringReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoundedLineReaderContractTest {
    private fun readAll(text: String, max: Int): List<StreamLine> {
        val reader = BoundedLineReader(StringReader(text), max)
        val out = mutableListOf<StreamLine>()
        while (true) out += reader.readLine() ?: break
        reader.close()
        return out
    }

    @Test fun readsLfSeparatedLines() {
        val lines = readAll("a\nb\nc", 64)
        assertEquals(listOf("a", "b", "c"), lines.map { it.text })
        assertTrue(lines.none { it.truncated })
    }

    @Test fun handlesCrLfCrAndLf() {
        assertEquals(listOf("a", "b", "c", "d"), readAll("a\r\nb\rc\nd", 64).map { it.text })
        assertEquals(listOf("a", "", "b"), readAll("a\r\n\r\nb", 64).map { it.text })
    }

    @Test fun trailingNewlineDoesNotCreateExtraLine() {
        assertEquals(listOf("a"), readAll("a\n", 10).map { it.text })
        assertEquals(listOf("a"), readAll("a\r\n", 10).map { it.text })
        assertEquals(listOf("", ""), readAll("\n\n", 10).map { it.text })
    }

    @Test fun emptyInputReturnsNull() {
        val r = BoundedLineReader(StringReader(""), 10)
        assertNull(r.readLine())
        r.close()
    }

    @Test fun lineWithinLimitIsNotTruncated() {
        val lines = readAll("12345\n67890", 5)
        assertEquals(listOf("12345", "67890"), lines.map { it.text })
        assertFalse(lines[0].truncated)
        assertFalse(lines[1].truncated)
    }

    @Test fun overflowTruncatesButConsumesRestOfLine() {
        val lines = readAll("abcdef\nxy\n", 3)
        assertEquals(listOf("abc", "xy"), lines.map { it.text })
        assertTrue(lines[0].truncated)
        assertFalse(lines[1].truncated)
    }

    @Test fun overflowAtNewlineStillReportsTruncated() {
        val lines = readAll("abcde\r\nnext", 4)
        assertEquals("abcd", lines[0].text)
        assertTrue(lines[0].truncated)
        assertEquals("next", lines[1].text)
    }

    @Test fun zeroLimitStillDrainsLines() {
        val lines = readAll("abc\ndef", 0)
        assertEquals(listOf("", ""), lines.map { it.text })
        assertTrue(lines.all { it.truncated })
    }

    @Test fun bufBoundaryCrossingReadsCorrectly() {
        val long = "a".repeat(9000) + "\nend"
        val lines = readAll(long, 100)
        assertEquals(100, lines[0].text.length)
        assertTrue(lines[0].truncated)
        assertEquals("end", lines[1].text)
    }

    @Test fun boundedLinesSequenceIsRepeatableAndTruncatesSilently() {
        val seq = boundedLines { StringReader("abcdef\nok") }
        val max = MAX_STREAM_LINE_CHARS
        val text = "x".repeat(max + 1) + "\ntail"
        val seq2 = boundedLines { StringReader(text) }
        assertEquals(listOf("x".repeat(max), "tail"), seq2.toList())
        assertEquals(listOf("abcdef", "ok"), seq.toList())
        assertEquals(listOf("abcdef", "ok"), seq.toList())
    }
}
